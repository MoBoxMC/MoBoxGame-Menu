package org.moboxmc.MoBoxGame.Menu.Config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.moboxmc.MoBoxGame.Menu.API.IconSpec;
import org.moboxmc.MoBoxGame.Menu.API.MenuAction;
import org.moboxmc.MoBoxGame.Menu.API.MenuCanvas;
import org.moboxmc.MoBoxGame.Menu.API.MenuContext;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;
import org.moboxmc.MoBoxGame.Menu.API.Pagination;
import org.moboxmc.MoBoxGame.Menu.Integration.CommandSafety;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 由 menus/*.yml 构建的静态菜单定义。
 */
public final class YamlMenuDefinition implements MenuProvider {
    private final String id;
    private final int size;
    private final String title;
    private final String permission;
    private final IconSpec filler;
    private final List<String> layout;
    private final Map<Character, YamlItem> symbols;
    private final Map<Integer, YamlItem> staticItems;
    private final YamlPagination pagination;

    private YamlMenuDefinition(String id, int size, String title, String permission, IconSpec filler,
                               List<String> layout, Map<Character, YamlItem> symbols,
                               Map<Integer, YamlItem> staticItems, YamlPagination pagination) {
        this.id = id;
        this.size = size;
        this.title = title;
        this.permission = permission;
        this.filler = filler;
        this.layout = layout;
        this.symbols = symbols;
        this.staticItems = staticItems;
        this.pagination = pagination;
    }

    public static YamlMenuDefinition load(File file, MenuSettings settings,
                                          CommandSafety commandSafety) throws MenuConfigException {
        if (file == null || !file.isFile()) {
            throw new MenuConfigException("静态菜单文件不存在：" + file);
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        String id = yaml.getString("id", "");
        if (!id.matches("[a-z0-9][a-z0-9._-]{0,63}")) {
            throw new MenuConfigException(file.getName() + " 的 id 非法：" + id);
        }
        int size = yaml.getInt("size", settings.getDefaultSize());
        if (!MenuSettings.isValidSize(size)) {
            throw new MenuConfigException(file.getName() + " 的 size 非法：" + size);
        }
        String title = yaml.getString("title", id);
        String permission = emptyToNull(yaml.getString("permission", null));
        IconSpec filler = yaml.isConfigurationSection("filler")
                ? loadIcon(yaml.getConfigurationSection("filler"), null)
                : settings.getFiller();
        List<String> layout = new ArrayList<String>(yaml.getStringList("layout"));
        Map<Character, YamlItem> symbols = new LinkedHashMap<Character, YamlItem>();
        ConfigurationSection symbolSection = yaml.getConfigurationSection("symbols");
        if (symbolSection != null) {
            for (String key : symbolSection.getKeys(false)) {
                if (key.length() != 1) {
                    throw new MenuConfigException(file.getName() + " 的布局符号必须为单个字符：" + key);
                }
                symbols.put(Character.valueOf(key.charAt(0)),
                        loadItem(key, symbolSection.getConfigurationSection(key), -1, commandSafety, file));
            }
        }
        Map<Integer, YamlItem> staticItems = new LinkedHashMap<Integer, YamlItem>();
        ConfigurationSection itemSection = yaml.getConfigurationSection("items");
        if (itemSection != null) {
            for (String key : itemSection.getKeys(false)) {
                ConfigurationSection section = itemSection.getConfigurationSection(key);
                int slot = section == null ? -1 : section.getInt("slot", -1);
                if (slot < 0) {
                    throw new MenuConfigException(file.getName() + " 的 items." + key + " 缺少有效 slot");
                }
                if (slot >= size) {
                    throw new MenuConfigException(file.getName() + " 的 items." + key + " 槽位越界：" + slot);
                }
                staticItems.put(Integer.valueOf(slot), loadItem(key, section, slot, commandSafety, file));
            }
        }
        YamlPagination pagination = YamlPagination.load(yaml.getConfigurationSection("pagination"),
                commandSafety, file);
        if (pagination != null) {
            for (int slot : pagination.getContentSlots()) {
                if (slot < 0 || slot >= size) {
                    throw new MenuConfigException(file.getName() + " 的分页内容槽位越界：" + slot);
                }
            }
            validateSlot(file, size, pagination.getPreviousSlot(), "previous-slot");
            validateSlot(file, size, pagination.getNextSlot(), "next-slot");
        }
        return new YamlMenuDefinition(id, size, title, permission, filler, layout,
                Collections.unmodifiableMap(symbols), Collections.unmodifiableMap(staticItems), pagination);
    }

    @Override
    public String getMenuId() {
        return id;
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public String getTitle(MenuContext context) {
        return title;
    }

    @Override
    public void render(MenuContext context, MenuCanvas canvas) {
        if (filler != null) {
            canvas.fill(filler);
        }
        renderLayout(context, canvas);
        for (Map.Entry<Integer, YamlItem> entry : staticItems.entrySet()) {
            entry.getValue().render(context, canvas, entry.getKey().intValue(), entry.getKey().intValue());
        }
        if (pagination != null) {
            pagination.render(context, canvas);
        }
    }

    @Override
    public void onClick(MenuContext context, org.moboxmc.MoBoxGame.Menu.API.MenuClick click) {
        // 静态按钮通过 MenuAction 处理。
    }

    @Override
    public String getPermission() {
        return permission;
    }

    private void renderLayout(MenuContext context, MenuCanvas canvas) {
        for (int row = 0; row < layout.size() && row * 9 < size; row++) {
            String line = layout.get(row);
            if (line == null) {
                continue;
            }
            for (int column = 0; column < line.length() && column < 9; column++) {
                YamlItem item = symbols.get(Character.valueOf(line.charAt(column)));
                if (item != null) {
                    int slot = row * 9 + column;
                    if (slot < size) {
                        item.render(context, canvas, slot, slot);
                    }
                }
            }
        }
    }

    private static YamlItem loadItem(String id, ConfigurationSection section, int slot,
                                     CommandSafety commandSafety, File file) throws MenuConfigException {
        if (section == null) {
            throw new MenuConfigException(file.getName() + " 的菜单项 " + id + " 不是有效配置段");
        }
        String material = section.getString("material", "");
        if (material.trim().isEmpty()) {
            throw new MenuConfigException(file.getName() + " 的菜单项 " + id + " 缺少 material");
        }
        IconSpec icon = loadIcon(section, null);
        MenuAction action = loadAction(section.getConfigurationSection("action"), commandSafety, file, id);
        String permission = emptyToNull(section.getString("permission", null));
        int repeat = Math.max(1, Math.min(1024, section.getInt("repeat", 1)));
        return new YamlItem(icon, action, permission, repeat);
    }

    private static MenuAction loadAction(ConfigurationSection section, CommandSafety commandSafety,
                                         File file, String itemId) throws MenuConfigException {
        if (section == null) {
            return null;
        }
        String type = section.getString("type", "").trim().toLowerCase(java.util.Locale.ROOT);
        if ("close".equals(type)) {
            return MenuAction.close();
        }
        if ("back".equals(type)) {
            return MenuAction.back();
        }
        if ("run-command".equals(type)) {
            String command = section.getString("command", "");
            String normalized = commandSafety.normalize(command);
            if (normalized == null || !commandSafety.isAllowed(normalized)) {
                throw new MenuConfigException(file.getName() + " 的 " + itemId
                        + " 命令不在 actions.command-allowlist 内：" + command);
            }
            return MenuAction.runCommand(normalized);
        }
        if ("open-menu".equals(type)) {
            String menuId = section.getString("menu-id", "");
            if (!menuId.matches("[a-z0-9][a-z0-9._-]{0,63}")) {
                throw new MenuConfigException(file.getName() + " 的 " + itemId + " menu-id 非法：" + menuId);
            }
            return MenuAction.openMenu(menuId, section.getValues(false),
                    section.getBoolean("push-history", true));
        }
        throw new MenuConfigException(file.getName() + " 的 " + itemId + " 动作类型非法：" + type);
    }

    private static IconSpec loadIcon(ConfigurationSection section, String fallbackMaterial) {
        if (section == null) {
            return null;
        }
        String material = section.getString("material", fallbackMaterial);
        if (material == null || material.trim().isEmpty()) {
            return null;
        }
        List<String> lore = section.getStringList("lore");
        return IconSpec.builder(material)
                .data(section.getInt("data", 0))
                .amount(section.getInt("amount", 1))
                .name(section.getString("name", null))
                .lore(lore == null ? new ArrayList<String>() : lore)
                .glowing(section.getBoolean("glowing", false))
                .skullOwner(section.getString("skull-owner", null))
                .build();
    }

    private static void validateSlot(File file, int size, int slot, String key) throws MenuConfigException {
        if (slot >= size) {
            throw new MenuConfigException(file.getName() + " 的 " + key + " 槽位越界：" + slot);
        }
    }

    private static String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private static String replaceIndex(String text, int absoluteIndex) {
        return text == null ? null : text.replace("{index}", String.valueOf(absoluteIndex + 1));
    }

    private static final class YamlItem {
        private final IconSpec icon;
        private final MenuAction action;
        private final String permission;
        private final int repeat;

        private YamlItem(IconSpec icon, MenuAction action, String permission, int repeat) {
            this.icon = icon;
            this.action = action;
            this.permission = permission;
            this.repeat = repeat;
        }

        private void render(MenuContext context, MenuCanvas canvas, int slot, int absoluteIndex) {
            if (!hasPermission(context)) {
                return;
            }
            IconSpec resolved = iconWithIndex(absoluteIndex);
            if (action == null) {
                canvas.set(slot, resolved);
            } else {
                canvas.button(slot, resolved, action);
            }
        }

        private boolean hasPermission(MenuContext context) {
            return permission == null || context.getPlayer().hasPermission(permission);
        }

        private IconSpec iconWithIndex(int absoluteIndex) {
            return IconSpec.builder(icon.getMaterial())
                    .data(icon.getData())
                    .amount(icon.getAmount())
                    .name(replaceIndex(icon.getDisplayName(), absoluteIndex))
                    .lore(replaceIndexList(icon.getLore(), absoluteIndex))
                    .glowing(icon.isGlowing())
                    .skullOwner(icon.getSkullOwner())
                    .build();
        }

        private List<String> replaceIndexList(List<String> source, int absoluteIndex) {
            List<String> result = new ArrayList<String>(source.size());
            for (String line : source) {
                result.add(replaceIndex(line, absoluteIndex));
            }
            return result;
        }
    }

    private static final class YamlPagination {
        private final int pageSize;
        private final int[] contentSlots;
        private final int previousSlot;
        private final int nextSlot;
        private final IconSpec previousIcon;
        private final IconSpec nextIcon;
        private final List<YamlItem> items;

        private YamlPagination(int pageSize, int[] contentSlots, int previousSlot, int nextSlot,
                               IconSpec previousIcon, IconSpec nextIcon, List<YamlItem> items) {
            this.pageSize = pageSize;
            this.contentSlots = contentSlots;
            this.previousSlot = previousSlot;
            this.nextSlot = nextSlot;
            this.previousIcon = previousIcon;
            this.nextIcon = nextIcon;
            this.items = items;
        }

        private static YamlPagination load(ConfigurationSection section, CommandSafety commandSafety,
                                           File file) throws MenuConfigException {
            if (section == null) {
                return null;
            }
            List<Integer> slotValues = section.getIntegerList("content-slots");
            if (slotValues.isEmpty()) {
                throw new MenuConfigException(file.getName() + " 的 pagination.content-slots 不能为空");
            }
            int[] slots = new int[slotValues.size()];
            for (int i = 0; i < slots.length; i++) {
                slots[i] = slotValues.get(i).intValue();
            }
            int pageSize = section.getInt("page-size", slots.length);
            if (pageSize < 1 || pageSize > slots.length) {
                throw new MenuConfigException(file.getName() + " 的 pagination.page-size 必须在 1 到内容槽位数之间");
            }
            List<YamlItem> items = new ArrayList<YamlItem>();
            List<Map<?, ?>> maps = section.getMapList("items");
            for (int i = 0; i < maps.size(); i++) {
                ConfigurationSection itemSection = section.createSection("__item_" + i, maps.get(i));
                YamlItem item = loadItem("pagination-" + i, itemSection, -1, commandSafety, file);
                for (int j = 0; j < item.repeat; j++) {
                    items.add(item);
                }
            }
            IconSpec previous = loadIcon(section.getConfigurationSection("previous"), "ARROW");
            IconSpec next = loadIcon(section.getConfigurationSection("next"), "ARROW");
            return new YamlPagination(pageSize, slots, section.getInt("previous-slot", -1),
                    section.getInt("next-slot", -1), previous, next,
                    Collections.unmodifiableList(items));
        }

        private void render(final MenuContext context, MenuCanvas canvas) {
            Pagination.render(context, canvas, items, pageSize, contentSlots,
                    new Pagination.ItemRenderer<YamlItem>() {
                        @Override
                        public void render(MenuContext currentContext, MenuCanvas currentCanvas,
                                           int slot, YamlItem item, int absoluteIndex) {
                            item.render(currentContext, currentCanvas, slot, absoluteIndex);
                        }
                    }, previousSlot, previousIcon, nextSlot, nextIcon);
        }

        private int[] getContentSlots() {
            return contentSlots.clone();
        }

        private int getPreviousSlot() {
            return previousSlot;
        }

        private int getNextSlot() {
            return nextSlot;
        }
    }
}
