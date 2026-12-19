package org.moboxmc.MoBoxGame.Menu.Config;

import org.bukkit.plugin.Plugin;
import org.moboxmc.MoBoxGame.Menu.API.IconSpec;
import org.moboxmc.MoBoxGame.Menu.API.MenuApi;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;

/**
 * 插件自有 menus/*.yml 静态菜单加载器。
 */
public final class YamlMenuLoader {
    private final Plugin owner;
    private final MenuApi api;
    private final MenuSettings settings;
    private final File directory;
    private final List<String> loadedIds;

    /**
     * 使用 27 格、仅允许 /menu 的安全默认值加载业务插件自有菜单。
     */
    public YamlMenuLoader(Plugin owner, MenuApi api, File directory) throws MenuConfigException {
        this(owner, api, MenuSettings.forYamlLoader(27, Collections.singletonList("menu"), null), directory);
    }

    /**
     * 允许业务插件指定默认大小、命令白名单和填充物。
     */
    public YamlMenuLoader(Plugin owner, MenuApi api, File directory, int defaultSize,
                          List<String> commandAllowlist, IconSpec filler) throws MenuConfigException {
        this(owner, api, MenuSettings.forYamlLoader(defaultSize, commandAllowlist, filler), directory);
    }

    public YamlMenuLoader(Plugin owner, MenuApi api, MenuSettings settings, File directory) {
        if (owner == null || api == null || settings == null || directory == null) {
            throw new IllegalArgumentException("静态菜单加载器依赖不能为空");
        }
        this.owner = owner;
        this.api = api;
        this.settings = settings;
        this.directory = directory;
        this.loadedIds = new ArrayList<String>();
    }

    public int loadDirectory() {
        List<YamlMenuDefinition> definitions = readDefinitions();
        int loaded = 0;
        for (YamlMenuDefinition definition : definitions) {
            if (api.register(owner, definition)) {
                loadedIds.add(definition.getMenuId());
                loaded++;
            }
        }
        return loaded;
    }

    public int reloadAll() {
        List<YamlMenuDefinition> definitions = readDefinitions();
        List<String> oldIds = new ArrayList<String>(loadedIds);
        for (String id : oldIds) {
            api.unregister(owner, id);
        }
        loadedIds.clear();
        int loaded = 0;
        for (YamlMenuDefinition definition : definitions) {
            if (api.register(owner, definition)) {
                loadedIds.add(definition.getMenuId());
                loaded++;
            }
        }
        return loaded;
    }

    public void clear() {
        List<String> oldIds = new ArrayList<String>(loadedIds);
        for (String id : oldIds) {
            api.unregister(owner, id);
        }
        loadedIds.clear();
    }

    public List<String> getLoadedIds() {
        return Collections.unmodifiableList(new ArrayList<String>(loadedIds));
    }

    private List<YamlMenuDefinition> readDefinitions() {
        File[] files = directory.listFiles();
        if (files == null) {
            return Collections.emptyList();
        }
        List<File> yamlFiles = new ArrayList<File>();
        for (File file : files) {
            if (file.isFile() && file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".yml")) {
                yamlFiles.add(file);
            }
        }
        Collections.sort(yamlFiles, new java.util.Comparator<File>() {
            @Override
            public int compare(File left, File right) {
                return left.getName().compareToIgnoreCase(right.getName());
            }
        });
        List<YamlMenuDefinition> definitions = new ArrayList<YamlMenuDefinition>();
        Set<String> ids = new HashSet<String>();
        for (File file : yamlFiles) {
            try {
                YamlMenuDefinition definition = YamlMenuDefinition.load(
                        file, settings, settings.getCommandSafety());
                if (!ids.add(definition.getMenuId())) {
                    owner.getLogger().warning("静态菜单 ID 重复，已跳过：" + definition.getMenuId());
                    continue;
                }
                definitions.add(definition);
            } catch (MenuConfigException e) {
                owner.getLogger().log(Level.WARNING, "加载静态菜单失败：" + file.getName(), e);
            }
        }
        return definitions;
    }
}
