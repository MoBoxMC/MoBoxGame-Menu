package org.moboxmc.MoBoxGame.Menu.Config;

import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Menu.API.IconSpec;
import org.moboxmc.MoBoxGame.Menu.Integration.CommandSafety;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * MoBoxGame-Menu 全局基础行为快照。
 */
public final class MenuSettings {
    public static final int CURRENT_VERSION = 1;

    private final int configVersion;
    private final boolean debug;
    private final int defaultSize;
    private final boolean interceptPlayerInventory;
    private final int maxHistory;
    private final boolean placeholderApiEnabled;
    private final IconSpec filler;
    private final CommandSafety commandSafety;

    private MenuSettings(int configVersion, boolean debug, int defaultSize,
                         boolean interceptPlayerInventory, int maxHistory,
                         boolean placeholderApiEnabled, IconSpec filler,
                         CommandSafety commandSafety) {
        this.configVersion = configVersion;
        this.debug = debug;
        this.defaultSize = defaultSize;
        this.interceptPlayerInventory = interceptPlayerInventory;
        this.maxHistory = maxHistory;
        this.placeholderApiEnabled = placeholderApiEnabled;
        this.filler = filler;
        this.commandSafety = commandSafety;
    }

    public static MenuSettings load(Config config) throws MenuConfigException {
        if (config == null) {
            throw new MenuConfigException("菜单配置不能为空");
        }
        int version = config.getInt("config-version", -1);
        if (version != CURRENT_VERSION) {
            throw new MenuConfigException("不支持的菜单配置版本：" + version
                    + "，当前版本：" + CURRENT_VERSION);
        }
        int defaultSize = config.getInt("default-size", 27);
        if (!isValidSize(defaultSize)) {
            throw new MenuConfigException("default-size 必须是 9、18、27、36、45、54 之一");
        }
        boolean debug = config.getBoolean("debug", false);
        boolean intercept = config.getBoolean("intercept-player-inventory", true);
        int maxHistory = Math.max(1, Math.min(128, config.getInt("session.max-history", 16)));
        boolean placeholderEnabled = config.getBoolean("integration.placeholderapi-enabled", true);
        List<String> allowlist = config.getStringList("actions.command-allowlist");
        if (allowlist == null || allowlist.isEmpty()) {
            allowlist = Collections.singletonList("menu");
        }
        IconSpec filler = loadFiller(config);
        return new MenuSettings(version, debug, defaultSize, intercept, maxHistory,
                placeholderEnabled, filler, new CommandSafety(allowlist));
    }

    /**
     * 供其他插件的 YamlMenuLoader 使用的最小安全默认设置。
     */
    public static MenuSettings forYamlLoader(int defaultSize, List<String> commandAllowlist,
                                             IconSpec filler) throws MenuConfigException {
        if (!isValidSize(defaultSize)) {
            throw new MenuConfigException("YamlMenuLoader defaultSize 必须是 9、18、27、36、45、54 之一");
        }
        List<String> allowlist = commandAllowlist == null || commandAllowlist.isEmpty()
                ? Collections.singletonList("menu") : commandAllowlist;
        return new MenuSettings(CURRENT_VERSION, false, defaultSize, true, 16, true,
                filler, new CommandSafety(allowlist));
    }

    public static boolean isValidSize(int size) {
        return size == 9 || size == 18 || size == 27 || size == 36 || size == 45 || size == 54;
    }

    private static IconSpec loadFiller(Config config) {
        if (!config.getBoolean("filler.enabled", true)) {
            return null;
        }
        List<String> lore = config.getStringList("filler.lore");
        return IconSpec.builder(config.getString("filler.material", "STAINED_GLASS_PANE"))
                .data(config.getInt("filler.data", 15))
                .amount(config.getInt("filler.amount", 1))
                .name(config.getString("filler.name", " "))
                .lore(lore == null ? new ArrayList<String>() : lore)
                .glowing(config.getBoolean("filler.glowing", false))
                .build();
    }

    public int getConfigVersion() {
        return configVersion;
    }

    public boolean isDebug() {
        return debug;
    }

    public int getDefaultSize() {
        return defaultSize;
    }

    public boolean isInterceptPlayerInventory() {
        return interceptPlayerInventory;
    }

    public int getMaxHistory() {
        return maxHistory;
    }

    public boolean isPlaceholderApiEnabled() {
        return placeholderApiEnabled;
    }

    public IconSpec getFiller() {
        return filler;
    }

    public CommandSafety getCommandSafety() {
        return commandSafety;
    }
}
