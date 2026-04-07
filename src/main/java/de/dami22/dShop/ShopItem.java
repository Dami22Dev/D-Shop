package de.dami22.dShop;

import org.bukkit.inventory.ItemStack;

class ShopItem
{
    final String id;
    final ItemStack display;
    final double buyPrice;
    final double sellPrice;
    final boolean buyable;
    final boolean sellable;
    final int cfgSlot;
    final String catId;
    
    ShopItem(final String id, final ItemStack display, final double buyPrice, final double sellPrice, final boolean buyable, final boolean sellable, final int cfgSlot, final String catId) {
        this.id = id;
        this.display = display;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.buyable = buyable;
        this.sellable = sellable;
        this.cfgSlot = cfgSlot;
        this.catId = catId;
    }
    
    String displayName() {
        if (this.display.getItemMeta() != null && this.display.getItemMeta().hasDisplayName()) {
            return DShop.strip(this.display.getItemMeta().getDisplayName());
        }
        return this.display.getType().name();
    }
}
