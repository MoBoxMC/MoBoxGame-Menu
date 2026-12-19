package org.moboxmc.MoBoxGame.Menu.API;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 跨版本安全图标描述。
 */
public final class IconSpec {
    private final String material;
    private final int data;
    private final int amount;
    private final String displayName;
    private final List<String> lore;
    private final boolean glowing;
    private final String skullOwner;

    private IconSpec(Builder builder) {
        this.material = builder.material;
        this.data = builder.data;
        this.amount = builder.amount;
        this.displayName = builder.displayName;
        this.lore = Collections.unmodifiableList(new ArrayList<String>(builder.lore));
        this.glowing = builder.glowing;
        this.skullOwner = builder.skullOwner;
    }

    public static Builder builder(String material) {
        return new Builder(material);
    }

    public static IconSpec of(String material) {
        return builder(material).build();
    }

    public static IconSpec of(String material, int data) {
        return builder(material).data(data).build();
    }

    public String getMaterial() {
        return material;
    }

    public int getData() {
        return data;
    }

    public int getAmount() {
        return amount;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getLore() {
        return lore;
    }

    public boolean isGlowing() {
        return glowing;
    }

    public String getSkullOwner() {
        return skullOwner;
    }

    public static final class Builder {
        private final String material;
        private int data;
        private int amount = 1;
        private String displayName;
        private List<String> lore = new ArrayList<String>();
        private boolean glowing;
        private String skullOwner;

        private Builder(String material) {
            if (material == null || material.trim().isEmpty()) {
                throw new IllegalArgumentException("图标材质不能为空");
            }
            this.material = material.trim();
        }

        public Builder data(int data) {
            this.data = Math.max(0, data);
            return this;
        }

        public Builder amount(int amount) {
            if (amount < 1 || amount > 64) {
                throw new IllegalArgumentException("图标数量必须在 1 到 64 之间");
            }
            this.amount = amount;
            return this;
        }

        public Builder name(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public Builder lore(List<String> lore) {
            this.lore = lore == null ? new ArrayList<String>() : new ArrayList<String>(lore);
            return this;
        }

        public Builder lore(String... lines) {
            List<String> values = new ArrayList<String>();
            if (lines != null) {
                for (String line : lines) {
                    values.add(line);
                }
            }
            this.lore = values;
            return this;
        }

        public Builder glowing(boolean glowing) {
            this.glowing = glowing;
            return this;
        }

        public Builder skullOwner(String skullOwner) {
            this.skullOwner = skullOwner;
            return this;
        }

        public IconSpec build() {
            return new IconSpec(this);
        }
    }
}
