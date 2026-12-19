package org.moboxmc.MoBoxGame.Menu.Integration;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.moboxmc.MoBoxGame.Menu.API.IconSpec;
import org.moboxmc.MoBoxGame.Menu.API.MenuContext;
import org.moboxmc.MoBoxGame.Menu.API.MenuProvider;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 启动时执行无副作用图标适配探针；失败只告警，不阻止插件启动。
 */
public final class CompatibilityProbe {
    public boolean run() {
        IconSpec stainedPane = IconSpec.builder("STAINED_GLASS_PANE")
                .data(15)
                .name("&a兼容性探针")
                .lore("&7Page {page}/{total_pages}")
                .glowing(true)
                .build();
        ItemStack pane = new ItemAdapter().create(stainedPane, new ProbeContext());
        IconSpec head = IconSpec.builder("SKULL_ITEM")
                .data(3)
                .amount(1)
                .build();
        ItemStack skull = new ItemAdapter().create(head, new ProbeContext());
        return pane != null && pane.getType() != Material.AIR
                && skull != null && skull.getType() != Material.AIR;
    }

    private static final class ProbeContext implements MenuContext {
        private int page = 1;

        @Override
        public Player getPlayer() {
            return null;
        }

        @Override
        public MenuProvider getProvider() {
            return null;
        }

        @Override
        public Map<String, Object> getState() {
            return new LinkedHashMap<String, Object>();
        }

        @Override
        public <T> T getArgument(String key, Class<T> type, T defaultValue) {
            return defaultValue;
        }

        @Override
        public String getString(String key, String defaultValue) {
            return defaultValue;
        }

        @Override
        public int getPage() {
            return page;
        }

        @Override
        public int getTotalPages() {
            return 1;
        }

        @Override
        public void setPage(int page) {
            this.page = Math.max(1, page);
        }

        @Override
        public void setPage(int page, int totalPages) {
            this.page = Math.max(1, page);
        }

        @Override
        public boolean hasParent() {
            return false;
        }

        @Override
        public String getParentMenuId() {
            return null;
        }

        @Override
        public String format(String text) {
            if (text == null) {
                return null;
            }
            return text.replace("{page}", String.valueOf(page)).replace("{total_pages}", "1");
        }

        @Override
        public List<String> format(List<String> lines) {
            List<String> result = new ArrayList<String>();
            if (lines != null) {
                for (String line : lines) {
                    result.add(format(line));
                }
            }
            return result;
        }

        @Override
        public boolean refresh() {
            return false;
        }

        @Override
        public boolean back() {
            return false;
        }

        @Override
        public void close() {
        }

        @Override
        public boolean isCurrent() {
            return false;
        }
    }
}
