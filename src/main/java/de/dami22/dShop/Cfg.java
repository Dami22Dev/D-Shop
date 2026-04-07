package de.dami22.dShop;

import java.util.List;
import org.bukkit.configuration.file.FileConfiguration;

class Cfg
{
    private final FileConfiguration c;
    
    Cfg(final DShop p) {
        this.c = p.getConfig();
    }
    
    String prefix() {
        return DShop.color(this.c.getString("prefix", "&8[&bdShop&8] "));
    }
    
    String titleMain() {
        return DShop.color(this.c.getString("gui.title-main", "&8SHOP"));
    }
    
    String titleCat() {
        return DShop.color(this.c.getString("gui.title-category", "&8{category}"));
    }
    
    String titleBuy() {
        return DShop.color(this.c.getString("gui.title-buy", "&8BUYING ITEM"));
    }
    
    int rowsMain() {
        return clamp(this.c.getInt("gui.rows-main", 3), 1, 6);
    }
    
    int rowsCategory() {
        return clamp(this.c.getInt("gui.rows-category", 6), 2, 6);
    }
    
    int rowsBuy() {
        return clamp(this.c.getInt("gui.rows-buy", 3), 3, 6);
    }
    
    String borderMat() {
        return this.c.getString("gui.border-material", "GRAY_STAINED_GLASS_PANE");
    }
    
    String borderName() {
        return DShop.color(this.c.getString("gui.border-name", "&r"));
    }
    
    String backMat() {
        return this.c.getString("gui.back.material", "BARRIER");
    }
    
    String backName() {
        return DShop.color(this.c.getString("gui.back.name", "&cBACK"));
    }
    
    List<String> backLore() {
        return DShop.colorList(this.c.getStringList("gui.back.lore"));
    }
    
    String prevMat() {
        return this.c.getString("gui.prev-page.material", "ARROW");
    }
    
    String prevName() {
        return DShop.color(this.c.getString("gui.prev-page.name", "&ePrevious Page"));
    }
    
    List<String> prevLore() {
        return DShop.colorList(this.c.getStringList("gui.prev-page.lore"));
    }
    
    String nextMat() {
        return this.c.getString("gui.next-page.material", "ARROW");
    }
    
    String nextName() {
        return DShop.color(this.c.getString("gui.next-page.name", "&eNext Page"));
    }
    
    List<String> nextLore() {
        return DShop.colorList(this.c.getStringList("gui.next-page.lore"));
    }
    
    String confirmMat() {
        return this.c.getString("gui.confirm.material", "LIME_STAINED_GLASS_PANE");
    }
    
    String confirmName() {
        return DShop.color(this.c.getString("gui.confirm.name", "&aKAUFEN"));
    }
    
    List<String> confirmLore() {
        return DShop.colorList(this.c.getStringList("gui.confirm.lore"));
    }
    
    String cancelMat() {
        return this.c.getString("gui.cancel.material", "RED_STAINED_GLASS_PANE");
    }
    
    String cancelName() {
        return DShop.color(this.c.getString("gui.cancel.name", "&cAbbrechen"));
    }
    
    List<String> cancelLore() {
        return DShop.colorList(this.c.getStringList("gui.cancel.lore"));
    }
    
    String plusMat() {
        return this.c.getString("gui.plus.material", "LIME_STAINED_GLASS_PANE");
    }
    
    String minusMat() {
        return this.c.getString("gui.minus.material", "RED_STAINED_GLASS_PANE");
    }
    
    String plusColor() {
        return this.c.getString("gui.plus.color", "&#00FF7F");
    }
    
    String minusColor() {
        return this.c.getString("gui.minus.color", "&#FF4444");
    }
    
    String amountMat() {
        return this.c.getString("gui.amount-display.material", "PAPER");
    }
    
    String amountName() {
        return DShop.color(this.c.getString("gui.amount-display.name", "&#00E0FF&lAnzahl: &f{amount}"));
    }
    
    List<String> amountLore() {
        return DShop.colorList(this.c.getStringList("gui.amount-display.lore"));
    }
    
    List<String> buyLore() {
        return this.c.getStringList("gui.item-lore.buy");
    }
    
    List<String> sellLore() {
        return this.c.getStringList("gui.item-lore.sell");
    }
    
    private String msg(final String key, final String def) {
        return DShop.color(this.prefix() + this.c.getString("messages." + key, def));
    }
    
    String msgBought() {
        return this.msg("bought", "&aDu hast &e{amount}x {item} &af\u00fcr &e{price} &agekauft.");
    }
    
    String msgSold() {
        return this.msg("sold", "&aDu hast &e{amount}x {item} &af\u00fcr &e{price} &averkauft.");
    }
    
    String msgNoMoney() {
        return this.msg("no-money", "&cDu hast keine &e{price}");
    }
    
    String msgNoItems() {
        return this.msg("no-items", "&cDu hast kein(e) {item} zum Verkaufen.");
    }
    
    String msgNotBuyable() {
        return this.msg("not-buyable", "&cDieses Item kann nicht gekauft werden.");
    }
    
    String msgNotSellable() {
        return this.msg("not-sellable", "&cDieses Item kann nicht verkauft werden.");
    }
    
    String msgNoPerms() {
        return this.msg("no-permission", "&cDu hast keine Berechtigung.");
    }
    
    String msgReloaded() {
        return this.msg("reloaded", "&aDer Shop wurde neu geladen.");
    }
    
    boolean abEnabled() {
        return this.c.getBoolean("actionbar.enabled", true);
    }
    
    String abBought() {
        return DShop.color(this.c.getString("actionbar.bought", "&aGekauft &e+{amount}x {item} &af\u00fcr &e{price}"));
    }
    
    String abSold() {
        return DShop.color(this.c.getString("actionbar.sold", "&aVerkauft &e{amount}x {item} &af\u00fcr &e{price}"));
    }
    
    String abNoMoney() {
        return DShop.color(this.c.getString("actionbar.no-money", "&cKein Geld! Ben\u00f6tigt: &e{price}"));
    }
    
    boolean soundsEnabled() {
        return this.c.getBoolean("sounds.enabled", true);
    }
    
    float soundVol() {
        return (float)this.c.getDouble("sounds.volume", 1.0);
    }
    
    float soundPitch() {
        return (float)this.c.getDouble("sounds.pitch", 1.0);
    }
    
    String sndOpen() {
        return this.c.getString("sounds.open", "BLOCK_CHEST_OPEN");
    }
    
    String sndBuy() {
        return this.c.getString("sounds.buy", "ENTITY_EXPERIENCE_ORB_PICKUP");
    }
    
    String sndSell() {
        return this.c.getString("sounds.sell", "ENTITY_EXPERIENCE_ORB_PICKUP");
    }
    
    String sndNoMoney() {
        return this.c.getString("sounds.no-money", "ENTITY_VILLAGER_NO");
    }
    
    String sndClick() {
        return this.c.getString("sounds.click", "UI_BUTTON_CLICK");
    }
    
    String sym() {
        return this.c.getString("economy.currency-symbol", "$");
    }
    
    private static int clamp(final int v, final int lo, final int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
