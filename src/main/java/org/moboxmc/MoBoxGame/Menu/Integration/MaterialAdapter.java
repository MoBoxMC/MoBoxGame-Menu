package org.moboxmc.MoBoxGame.Menu.Integration;

import org.bukkit.Material;

import java.util.Locale;

/**
 * Material 与旧 data 的双向安全适配。
 */
public final class MaterialAdapter {
    private static final String[] COLORS = {
            "WHITE", "ORANGE", "MAGENTA", "LIGHT_BLUE", "YELLOW", "LIME", "PINK", "GRAY",
            "LIGHT_GRAY", "CYAN", "PURPLE", "BLUE", "BROWN", "GREEN", "RED", "BLACK"
    };

    private MaterialAdapter() {
    }

    public static Resolved resolve(String materialName, int data) {
        String name = normalize(materialName);
        int safeData = Math.max(0, data);
        if (VersionAdapter.isModern()) {
            Resolved modern = resolveModern(name, safeData);
            if (modern != null) {
                return modern;
            }
        } else {
            Resolved legacy = resolveLegacy(name, safeData);
            if (legacy != null) {
                return legacy;
            }
        }
        Material direct = Material.matchMaterial(name);
        if (direct == null) {
            direct = Material.matchMaterial(name.toLowerCase(Locale.ROOT));
        }
        if (direct == null) {
            direct = Material.STONE;
        }
        return new Resolved(direct, safeData);
    }

    private static Resolved resolveModern(String name, int data) {
        if ("STAINED_GLASS_PANE".equals(name)) {
            return modernColor("STAINED_GLASS_PANE", data);
        }
        if ("WOOL".equals(name)) {
            return modernColor("WOOL", data);
        }
        if ("CARPET".equals(name)) {
            return modernColor("CARPET", data);
        }
        if ("STAINED_CLAY".equals(name)) {
            return modernColor("TERRACOTTA", data);
        }
        if ("SKULL_ITEM".equals(name)) {
            return materialOrNull("PLAYER_HEAD");
        }
        if ("THIN_GLASS".equals(name)) {
            return materialOrNull("GLASS_PANE");
        }
        if ("GRASS".equals(name)) {
            Material shortGrass = Material.matchMaterial("SHORT_GRASS");
            if (shortGrass == null) {
                shortGrass = Material.matchMaterial("GRASS");
            }
            return shortGrass == null ? null : new Resolved(shortGrass, 0);
        }
        return null;
    }

    private static Resolved resolveLegacy(String name, int data) {
        if (name.endsWith("_STAINED_GLASS_PANE")) {
            return legacyColor(name, "_STAINED_GLASS_PANE", "STAINED_GLASS_PANE");
        }
        if (name.endsWith("_WOOL")) {
            return legacyColor(name, "_WOOL", "WOOL");
        }
        if (name.endsWith("_CARPET")) {
            return legacyColor(name, "_CARPET", "CARPET");
        }
        if (name.endsWith("_TERRACOTTA")) {
            return legacyColor(name, "_TERRACOTTA", "STAINED_CLAY");
        }
        if ("PLAYER_HEAD".equals(name)) {
            return new Resolved(Material.matchMaterial("SKULL_ITEM"), 3);
        }
        if ("GLASS_PANE".equals(name)) {
            return new Resolved(Material.matchMaterial("THIN_GLASS"), 0);
        }
        return null;
    }

    private static Resolved modernColor(String suffix, int data) {
        int index = Math.max(0, Math.min(15, data));
        return materialOrNull(COLORS[index] + "_" + suffix);
    }

    private static Resolved legacyColor(String name, String suffix, String legacyName) {
        String color = name.substring(0, name.length() - suffix.length());
        int index = indexOfColor(color);
        Material material = Material.matchMaterial(legacyName);
        return material == null ? null : new Resolved(material, index);
    }

    private static Resolved materialOrNull(String name) {
        Material material = Material.matchMaterial(name);
        return material == null ? null : new Resolved(material, 0);
    }

    private static int indexOfColor(String color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i].equals(color)) {
                return i;
            }
        }
        return 0;
    }

    private static String normalize(String materialName) {
        if (materialName == null) {
            return "";
        }
        return materialName.trim().toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
    }

    public static final class Resolved {
        private final Material material;
        private final int data;

        private Resolved(Material material, int data) {
            this.material = material == null ? Material.STONE : material;
            this.data = data;
        }

        public Material getMaterial() {
            return material;
        }

        public int getData() {
            return data;
        }
    }
}
