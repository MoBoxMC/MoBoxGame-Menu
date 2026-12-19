package org.moboxmc.MoBoxGame.Menu.Config;

import org.bukkit.plugin.Plugin;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigService;
import org.moboxmc.MoBoxGame.Lib.Config.YamlConfig;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 使用本插件类加载器释放 config.yml/messages.yml 的配置服务。
 */
public final class MenuConfigService implements ConfigService {
    private final Plugin plugin;
    private final Path dataDirectory;
    private final String messagesResource;
    private final Path messagesPath;
    private YamlConfig config;
    private YamlConfig messages;

    public MenuConfigService(Plugin plugin, Path dataDirectory,
                             String configResource, String messagesResource) {
        if (plugin == null || dataDirectory == null) {
            throw new IllegalArgumentException("配置服务依赖不能为空");
        }
        this.plugin = plugin;
        this.dataDirectory = dataDirectory.toAbsolutePath().normalize();
        this.messagesResource = messagesResource;
        Path configPath = this.dataDirectory.resolve("config.yml");
        copyIfMissing(plugin, configResource, configPath);
        this.config = new YamlConfig(configPath);
        String messagesFile = this.config.getString("messages.file", "messages.yml");
        this.messagesPath = resolveInside(messagesFile);
        copyIfMissing(plugin, messagesResource, this.messagesPath);
        this.messages = new YamlConfig(this.messagesPath);
    }

    @Override
    public Path getDataDirectory() {
        return dataDirectory;
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public Config getMessages() {
        return messages;
    }

    @Override
    public void reload() {
        config.reload();
        String messagesFile = config.getString("messages.file", "messages.yml");
        Path newMessagesPath = resolveInside(messagesFile);
        if (!newMessagesPath.equals(messagesPath)) {
            copyIfMissing(plugin, messagesResource, newMessagesPath);
            messages = new YamlConfig(newMessagesPath);
        } else {
            messages.reload();
        }
    }

    private Path resolveInside(String fileName) {
        String safeName = fileName == null || fileName.trim().isEmpty()
                ? "messages.yml" : fileName.trim();
        Path resolved = dataDirectory.resolve(safeName).normalize();
        if (!resolved.startsWith(dataDirectory)) {
            throw new IllegalArgumentException("消息文件必须位于插件数据目录内：" + safeName);
        }
        return resolved;
    }

    private void copyIfMissing(Plugin source, String resource, Path target) {
        if (Files.exists(target)) {
            return;
        }
        InputStream input = source.getResource(resource);
        if (input == null) {
            throw new IllegalStateException("JAR 缺少内置资源：" + resource);
        }
        OutputStream output = null;
        try {
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            output = Files.newOutputStream(target);
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) >= 0) {
                output.write(buffer, 0, read);
            }
        } catch (Exception e) {
            throw new IllegalStateException("释放内置配置失败：" + resource, e);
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
                // 关闭失败不覆盖原始异常。
            }
        }
    }
}
