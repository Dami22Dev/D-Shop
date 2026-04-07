package de.dami22.dShop;

import java.util.Collections;
import java.util.function.Predicate;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import java.util.Iterator;
import org.bukkit.configuration.ConfigurationSection;
import java.util.function.ToIntFunction;
import java.util.Comparator;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.NamespacedKey;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.file.YamlConfiguration;
import java.util.LinkedHashMap;
import org.bukkit.configuration.file.FileConfiguration;
import java.io.File;
import java.util.Map;

class ShopManager
{
    private final DShop plugin;
    private final Map<String, ShopCategory> cats;
    private File shopFile;
    private FileConfiguration shopCfg;
    
    ShopManager(final DShop plugin) {
        this.cats = new LinkedHashMap();
        this.plugin = plugin;
        this.load();
    }
    
    void load() {
        this.cats.clear();
        this.shopFile = new File(this.plugin.getDataFolder(), "shop.yml");
        if (!this.shopFile.exists()) {
            this.plugin.saveResource("shop.yml", false);
        }
        this.shopCfg = (FileConfiguration)YamlConfiguration.loadConfiguration(this.shopFile);
        final ConfigurationSection cs = this.shopCfg.getConfigurationSection("categories");
        if (cs == null) {
            return;
        }
        for (String catId : cs.getKeys(false)) {
            final ConfigurationSection cc = cs.getConfigurationSection(catId);
            if (cc == null) {
                continue;
            }
            final String name = DShop.color(cc.getString("name", catId));
            final Material iconMat = mat(cc.getString("icon", "CHEST"));
            final int slot = cc.getInt("slot", 0);
            final List<String> iconLore = DShop.colorList(cc.getStringList("icon-lore"));
            final ItemStack icon = item(iconMat, name, (List)iconLore);
            final ShopCategory cat = new ShopCategory(catId, name, icon, slot);
            final ConfigurationSection items = cc.getConfigurationSection("items");
            if (items != null) {
                final Cfg cfg = this.plugin.getCfg();
                for (String iId : items.getKeys(false)) {
                    final ConfigurationSection ic = items.getConfigurationSection(iId);
                    if (ic == null) {
                        continue;
                    }
                    final Material iMat = mat(ic.getString("material", "STONE"));
                    final String iName = DShop.color(ic.getString("name", iMat.name()));
                    final List<String> lore = DShop.colorList(ic.getStringList("lore"));
                    final double buyP = ic.getDouble("buy-price", -1.0);
                    final double sellP = ic.getDouble("sell-price", -1.0);
                    final boolean buyable = ic.getBoolean("buyable", buyP >= 0.0);
                    final boolean sellable = ic.getBoolean("sellable", sellP >= 0.0);
                    final int cfgSlot = ic.getInt("slot", cat.items.size());
                    final List<String> full = new ArrayList<String>(lore);
                    final String sym = cfg.sym();
                    if (buyable) {
                        for (String l : cfg.buyLore()) {
                            full.add(DShop.color(l.replace((CharSequence)"{price}", sym + DShop.fmtPrice(buyP))));
                        }
                    }
                    if (sellable) {
                        for (String l : cfg.sellLore()) {
                            full.add(DShop.color(l.replace((CharSequence)"{price}", sym + DShop.fmtPrice(sellP))));
                        }
                    }
                    final ItemStack iStack = item(iMat, iName, (List)full);
                    final ConfigurationSection enchSec = ic.getConfigurationSection("enchantments");
                    if (enchSec != null) {
                        final ItemMeta iMeta = iStack.getItemMeta();
                        if (iMeta != null) {
                            for (final String enchKey : enchSec.getKeys(false)) {
                                try {
                                    final Enchantment ench = Enchantment.getByKey(NamespacedKey.minecraft(enchKey.toLowerCase()));
                                    if (ench == null) {
                                        continue;
                                    }
                                    final int lvl = enchSec.getInt(enchKey, 1);
                                    iMeta.addEnchant(ench, lvl, true);
                                }
                                catch (final Exception ex) {}
                            }
                            iStack.setItemMeta(iMeta);
                        }
                    }
                    cat.items.add(new ShopItem(iId, iStack, buyP, sellP, buyable, sellable, cfgSlot, catId));
                }
                cat.items.sort(Comparator.comparingInt((ToIntFunction<? super E>)ShopManager::lambda$load$0));
            }
            this.cats.put(catId, cat);
        }
    }
    
    List<ShopCategory> list() {
        return new ArrayList<ShopCategory>(this.cats.values());
    }
    
    ShopCategory get(final String id) {
        return this.cats.get(id);
    }
    
    ShopItem findItem(final String catId, final String iId) {
        final ShopCategory c = this.get(catId);
        if (c == null) {
            return null;
        }
        return (ShopItem)c.items.stream().filter(ShopManager::lambda$findItem$1).findFirst().orElse(null);
    }
    
    static Material mat(final String s) {
        if (s == null) {
            return Material.STONE;
        }
        final Material m = Material.matchMaterial(s);
        return (m != null) ? m : Material.STONE;
    }
    
    static ItemStack item(final Material mat, final String name, final List<String> lore) {
        final ItemStack is = new ItemStack(mat);
        final ItemMeta meta = is.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (!lore.isEmpty()) {
                meta.setLore((List)lore);
            }
            is.setItemMeta(meta);
        }
        return is;
    }
    
    static ItemStack quick(final String matName, final String name, final List<String> lore) {
        return item(mat(matName), DShop.color(name), (List)lore);
    }
    
    static ItemStack quick(final String matName, final String name) {
        return quick(matName, name, (List)Collections.emptyList());
    }
}
