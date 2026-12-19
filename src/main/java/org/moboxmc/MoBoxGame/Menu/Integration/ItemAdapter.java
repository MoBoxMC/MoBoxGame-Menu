package org.moboxmc.MoBoxGame.Menu.Integration;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.moboxmc.MoBoxGame.Menu.API.IconSpec;
import org.moboxmc.MoBoxGame.Menu.API.MenuContext;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 跨版本 ItemStack 构建和文本格式化适配器。
 */
public final class ItemAdapter {
    public ItemStack create(IconSpec icon, MenuContext context) {
        if (icon == null) {
            throw new IllegalArgumentException("图标不能为空");
        }
        MaterialAdapter.Resolved resolved = MaterialAdapter.resolve(icon.getMaterial(), icon.getData());
        ItemStack item = newItemStack(resolved.getMaterial(), icon.getAmount(), resolved.getData());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (icon.getDisplayName() != null) {
                meta.setDisplayName(VersionAdapter.color(context.format(icon.getDisplayName())));
            }
            if (!icon.getLore().isEmpty()) {
                List<String> lore = new ArrayList<String>(icon.getLore().size());
                for (String line : icon.getLore()) {
                    lore.add(VersionAdapter.color(context.format(line)));
                }
                meta.setLore(lore);
            }
            if (icon.isGlowing()) {
                applyGlow(meta);
            }
            applySkullOwner(meta, icon.getSkullOwner());
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack format(ItemStack source, MenuContext context) {
        if (source == null) {
            return null;
        }
        ItemStack item = source.clone();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        if (meta.hasDisplayName()) {
            meta.setDisplayName(VersionAdapter.color(context.format(meta.getDisplayName())));
        }
        if (meta.hasLore()) {
            List<String> sourceLore = meta.getLore();
            List<String> lore = new ArrayList<String>(sourceLore.size());
            for (String line : sourceLore) {
                lore.add(VersionAdapter.color(context.format(line)));
            }
            meta.setLore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack newItemStack(Material material, int amount, int data) {
        try {
            Constructor<ItemStack> constructor = ItemStack.class.getConstructor(
                    Material.class, int.class, short.class);
            return constructor.newInstance(material, Integer.valueOf(amount), Short.valueOf((short) data));
        } catch (Exception ignored) {
            try {
                Constructor<ItemStack> constructor = ItemStack.class.getConstructor(Material.class, int.class);
                return constructor.newInstance(material, Integer.valueOf(amount));
            } catch (Exception exception) {
                throw new IllegalStateException("无法在当前服务端构建 ItemStack", exception);
            }
        }
    }

    private void applyGlow(ItemMeta meta) {
        Enchantment enchantment = Enchantment.getByName("DURABILITY");
        if (enchantment == null) {
            enchantment = Enchantment.getByName("UNBREAKING");
        }
        if (enchantment != null) {
            meta.addEnchant(enchantment, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
    }

    private void applySkullOwner(ItemMeta meta, String owner) {
        if (owner == null || owner.trim().isEmpty() || !(meta instanceof SkullMeta)) {
            return;
        }
        SkullMeta skullMeta = (SkullMeta) meta;
        try {
            Method modern = SkullMeta.class.getMethod("setOwningPlayer", org.bukkit.OfflinePlayer.class);
            modern.invoke(skullMeta, Bukkit.getOfflinePlayer(owner));
            return;
        } catch (Exception ignored) {
            // 1.8.8 使用旧版 setOwner(String)。
        }
        try {
            Method legacy = SkullMeta.class.getMethod("setOwner", String.class);
            legacy.invoke(skullMeta, owner);
        } catch (Exception ignored) {
            // 可选头颅能力不可用时保留普通玩家头颅。
        }
    }
}
