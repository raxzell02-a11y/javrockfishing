package id.my.javrock.fish;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class ItemFactory {

    public final NamespacedKey rodTierKey;
    public final NamespacedKey fishIdKey;
    public final NamespacedKey baitKey;
    public final NamespacedKey upgradeCrystalKey;
    public final NamespacedKey fishNpcKey;

    private final ConfigManager configManager;

    public ItemFactory(JavaPlugin plugin, ConfigManager configManager) {
        this.configManager = configManager;
        this.rodTierKey = new NamespacedKey(plugin, "javrock_rod_tier");
        this.fishIdKey = new NamespacedKey(plugin, "javrock_fish_id");
        this.baitKey = new NamespacedKey(plugin, "javrock_bait");
        this.upgradeCrystalKey = new NamespacedKey(plugin, "javrock_upgrade_crystal");
        this.fishNpcKey = new NamespacedKey(plugin, "javrock_fish_npc");
    }

    public ItemStack createRod(FishModels.RodTier rod) {
        ItemStack item = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtil.gradientSmallCaps(rod.name(), rod.gradientStart(), rod.gradientEnd()));
            List<Component> lore = new ArrayList<>();
            for (String line : rod.lore()) {
                lore.add(TextUtil.parse("<gray>" + TextUtil.toSmallCaps(line)));
            }
            lore.add(Component.empty());
            lore.add(TextUtil.parse("<yellow>" + TextUtil.toSmallCaps("tier pancingan: " + rod.tier() + " / 4")));
            meta.lore(lore);

            meta.setUnbreakable(true);
            meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ENCHANTS);

            if (rod.luckLevel() > 0) {
                meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, rod.luckLevel(), true);
            }
            if (rod.lureLevel() > 0) {
                meta.addEnchant(Enchantment.LURE, rod.lureLevel(), true);
            }

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(rodTierKey, PersistentDataType.INTEGER, rod.tier());
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createUpgradeCrystal(int amount) {
        Material mat = configManager.getUpgradeItemMaterial();
        ItemStack item = new ItemStack(mat, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtil.gradientSmallCaps(
                    configManager.getUpgradeItemName(),
                    configManager.getUpgradeItemGradStart(),
                    configManager.getUpgradeItemGradEnd()
            ));
            List<Component> lore = new ArrayList<>();
            for (String line : configManager.getUpgradeItemLore()) {
                if (line.contains("─")) {
                    lore.add(TextUtil.parse("<dark_gray>" + line));
                } else {
                    lore.add(TextUtil.parse("<gray>" + TextUtil.toSmallCaps(line)));
                }
            }
            meta.lore(lore);
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(upgradeCrystalKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createRareFish(FishModels.RareFish fish, int amount) {
        ItemStack item = new ItemStack(fish.material(), amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtil.gradientSmallCaps(fish.name(), fish.gradientStart(), fish.gradientEnd()));
            List<Component> lore = new ArrayList<>();
            lore.add(TextUtil.parse("<gray>" + TextUtil.toSmallCaps("level ikan: ")
                    + "<gradient:" + fish.gradientStart() + ":" + fish.gradientEnd() + ">"
                    + TextUtil.toSmallCaps(fish.tier()) + "</gradient>"));
            lore.add(TextUtil.parse("<gray>" + TextUtil.toSmallCaps("harga jual: ") + "<green>$" + String.format("%.2f", fish.price())));
            lore.add(Component.empty());
            lore.add(TextUtil.parse("<aqua>" + TextUtil.toSmallCaps("gunakan /sellfish untuk menjual")));
            meta.lore(lore);

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(fishIdKey, PersistentDataType.STRING, fish.id());
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack createBait(int amount) {
        ItemStack item = new ItemStack(Material.PRISMARINE_CRYSTALS, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtil.gradientSmallCaps("ᴜᴍᴘᴀɴ ᴍᴀɴᴄɪɴɢ ᴊᴀᴠʀᴏᴄᴋ", "#00F260", "#0575E6"));
            List<Component> lore = new ArrayList<>();
            lore.add(TextUtil.parse("<gray>" + TextUtil.toSmallCaps("wajib dimiliki saat memancing")));
            lore.add(TextUtil.parse("<gray>" + TextUtil.toSmallCaps("terpakai 1 setiap lemparan")));
            meta.lore(lore);

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(baitKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public int getRodTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        Integer tier = item.getItemMeta().getPersistentDataContainer().get(rodTierKey, PersistentDataType.INTEGER);
        return tier != null ? tier : 0;
    }

    public boolean isJavrockRod(ItemStack item) {
        return getRodTier(item) > 0;
    }

    public boolean isUpgradeCrystal(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte val = item.getItemMeta().getPersistentDataContainer().get(upgradeCrystalKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }

    public String getFishId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(fishIdKey, PersistentDataType.STRING);
    }

    public boolean isBait(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Byte val = item.getItemMeta().getPersistentDataContainer().get(baitKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }
}
