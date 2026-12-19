package org.moboxmc.MoBoxGame.Menu;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.Lib.Message.YamlMessageService;
import org.moboxmc.MoBoxGame.Menu.API.MenuApi;
import org.moboxmc.MoBoxGame.Menu.Command.MenuCommand;
import org.moboxmc.MoBoxGame.Menu.Config.MenuConfigException;
import org.moboxmc.MoBoxGame.Menu.Config.MenuConfigService;
import org.moboxmc.MoBoxGame.Menu.Config.MenuSettings;
import org.moboxmc.MoBoxGame.Menu.Config.YamlMenuLoader;
import org.moboxmc.MoBoxGame.Menu.Integration.CompatibilityProbe;
import org.moboxmc.MoBoxGame.Menu.Integration.PlaceholderAdapter;
import org.moboxmc.MoBoxGame.Menu.Listener.MenuListener;
import org.moboxmc.MoBoxGame.Menu.Service.MenuServiceImpl;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Map;
import java.util.logging.Level;

/**
 * MoBoxGame-Menu Spigot 插件入口。
 */
public final class MoBoxGameMenu extends JavaPlugin {
    private static final String CONFIG_RESOURCE = "moboxgame/menu/config.yml";
    private static final String MESSAGES_RESOURCE = "moboxgame/menu/messages.yml";
    private static final String EXAMPLE_MENU_RESOURCE = "moboxgame/menu/menus/example.yml";

    private MenuConfigService configService;
    private LibApi lib;
    private volatile MessageService messages;
    private MenuSettings settings;
    private PlaceholderAdapter placeholders;
    private MenuServiceImpl menuService;
    private YamlMenuLoader yamlMenuLoader;
    private boolean serviceRegistered;

    @Override
    public void onEnable() {
        try {
            configService = new MenuConfigService(this, getDataFolder().toPath(),
                    CONFIG_RESOURCE, MESSAGES_RESOURCE);
            settings = MenuSettings.load(configService.getConfig());
            messages = new YamlMessageService(configService.getMessages());
            lib = getServer().getServicesManager().load(LibApi.class);
            if (lib == null || !lib.isStarted()) {
                throw new IllegalStateException("MoBoxGame-Lib 共享插件未提供已启动的 LibApi");
            }
            placeholders = new PlaceholderAdapter(settings.isPlaceholderApiEnabled());
            menuService = new MenuServiceImpl(this, lib, settings, messages, placeholders);
            getServer().getServicesManager().register(MenuApi.class, menuService, this, ServicePriority.Normal);
            serviceRegistered = true;
            registerCommand();
            getServer().getPluginManager().registerEvents(new MenuListener(menuService), this);
            File menusDirectory = new File(getDataFolder(), "menus");
            ensureDirectory(menusDirectory);
            copyResourceIfMissing(EXAMPLE_MENU_RESOURCE, new File(menusDirectory, "example.yml"));
            yamlMenuLoader = new YamlMenuLoader(this, menuService, settings, menusDirectory);
            int loadedMenus = yamlMenuLoader.loadDirectory();
            runCompatibilityProbe();
            lib.getPlatform().getLogger().info("MoBoxGame-Menu 已启用，server-id="
                    + lib.getServerId() + "，静态菜单=" + loadedMenus);
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "MoBoxGame-Menu 初始化失败", e);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (yamlMenuLoader != null) {
            yamlMenuLoader.clear();
            yamlMenuLoader = null;
        }
        if (menuService != null) {
            menuService.shutdown();
            if (serviceRegistered) {
                getServer().getServicesManager().unregister(MenuApi.class, menuService);
                serviceRegistered = false;
            }
            menuService = null;
        }
        placeholders = null;
        settings = null;
        messages = null;
        lib = null;
        configService = null;
    }

    public void reloadPlugin() throws MenuConfigException {
        if (configService == null || menuService == null) {
            throw new IllegalStateException("菜单插件尚未初始化");
        }
        configService.reload();
        MenuSettings newSettings = MenuSettings.load(configService.getConfig());
        MessageService newMessages = new YamlMessageService(configService.getMessages());
        PlaceholderAdapter newPlaceholders = new PlaceholderAdapter(newSettings.isPlaceholderApiEnabled());
        menuService.reload(newSettings, newMessages, newPlaceholders);
        if (yamlMenuLoader != null) {
            yamlMenuLoader.clear();
        }
        File menusDirectory = new File(getDataFolder(), "menus");
        ensureDirectory(menusDirectory);
        copyResourceIfMissing(EXAMPLE_MENU_RESOURCE, new File(menusDirectory, "example.yml"));
        yamlMenuLoader = new YamlMenuLoader(this, menuService, newSettings, menusDirectory);
        yamlMenuLoader.loadDirectory();
        this.settings = newSettings;
        this.messages = newMessages;
        this.placeholders = newPlaceholders;
    }

    public MenuApi getMenuApi() {
        return menuService;
    }

    public MenuServiceImpl getMenuService() {
        return menuService;
    }

    public LibApi getLib() {
        return lib;
    }

    public String message(String key) {
        MessageService current = messages;
        return current == null ? key : current.getWithPrefix(key);
    }

    public String message(String key, Map<String, ?> placeholders) {
        MessageService current = messages;
        return current == null ? key : current.prefix() + current.get(key, placeholders);
    }

    public String rawMessage(String key) {
        MessageService current = messages;
        return current == null ? key : current.get(key);
    }

    private void runCompatibilityProbe() {
        try {
            if (!new CompatibilityProbe().run()) {
                lib.getPlatform().getLogger().warn("图标兼容性探针未通过，请检查材质映射");
            } else if (settings.isDebug()) {
                lib.getPlatform().getLogger().info("[DEBUG] 图标兼容性探针通过");
            }
        } catch (Exception e) {
            lib.getPlatform().getLogger().warn("图标兼容性探针失败，菜单将在可用材质范围内继续运行："
                    + e.getMessage());
        }
    }

    private void registerCommand() {
        PluginCommand command = getCommand("menu");
        if (command == null) {
            throw new IllegalStateException("plugin.yml 缺少 menu 命令");
        }
        MenuCommand executor = new MenuCommand(this);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    private void ensureDirectory(File directory) {
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IllegalStateException("无法创建目录：" + directory);
        }
    }

    private void copyResourceIfMissing(String resource, File target) {
        if (target.isFile()) {
            return;
        }
        File parent = target.getParentFile();
        ensureDirectory(parent);
        InputStream input = getResource(resource);
        if (input == null) {
            throw new IllegalStateException("JAR 缺少内置资源：" + resource);
        }
        OutputStream output = null;
        try {
            output = Files.newOutputStream(target.toPath());
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) >= 0) {
                output.write(buffer, 0, read);
            }
        } catch (Exception e) {
            throw new IllegalStateException("释放内置资源失败：" + resource, e);
        } finally {
            closeQuietly(input);
            closeQuietly(output);
        }
    }

    private void closeQuietly(java.io.Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception ignored) {
                // 资源关闭失败不覆盖原始异常。
            }
        }
    }
}
