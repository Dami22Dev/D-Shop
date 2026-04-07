package de.dami22.dShop;

import org.bukkit.event.inventory.InventoryType;
import java.util.Map;
import org.bukkit.OfflinePlayer;
import java.util.Iterator;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.EventPriority;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.Listener;

class GuiListener implements Listener
{
    private final DShop plugin;
    
    GuiListener(final DShop p) {
        this.plugin = p;
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(final InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        final Player p = (Player)e.getWhoClicked();
        if (!Session.has(p)) {
            return;
        }
        final Session s = Session.get(p);
        if (s == null) {
            return;
        }
        e.setCancelled(true);
        if (e.getClickedInventory() == null) {
            return;
        }
        if (e.getClickedInventory() != e.getView().getTopInventory()) {
            return;
        }
        final ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) {
            return;
        }
        final int slot = e.getSlot();
        final int size = e.getInventory().getSize();
        if (slot < 0 || slot >= size) {
            return;
        }
        switch (GuiListener$1.$SwitchMap$de$dami22$dShop$Session$Type[s.type.ordinal()]) {
            case 1: {
                this.handleMain(p, slot);
                break;
            }
            case 2: {
                this.handleCat(p, slot, s, e.isRightClick());
                break;
            }
            case 3: {
                this.handleBuy(p, slot, s, size);
                break;
            }
        }
    }
    
    @EventHandler
    public void onClose(final InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player)) {
            return;
        }
        final Player p = (Player)e.getPlayer();
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, GuiListener::lambda$onClose$0, 1L);
    }
    
    private void handleMain(final Player p, final int slot) {
        for (final ShopCategory cat : this.plugin.getShops().list()) {
            if (cat.guiSlot == slot) {
                Gui.openCat(p, cat, 0, this.plugin);
            }
        }
    }
    
    private void handleCat(final Player p, final int slot, final Session s, final boolean right) {
        final ShopCategory cat = this.plugin.getShops().get(s.catId);
        if (cat == null) {
            return;
        }
        final Cfg cfg = this.plugin.getCfg();
        final int rows = cfg.rowsCategory();
        final int size = rows * 9;
        final int bottomLeft = size - 9;
        final int bottomRight = size - 1;
        final int topRight = 8;
        final boolean lastPage = s.page >= cat.totalPages(rows) - 1;
        if (slot == topRight || (slot == bottomRight && lastPage)) {
            Gui.openMain(p, this.plugin);
            return;
        }
        if (slot == bottomLeft && s.page > 0) {
            Gui.openCat(p, cat, s.page - 1, this.plugin);
            return;
        }
        if (slot == bottomRight && !lastPage) {
            Gui.openCat(p, cat, s.page + 1, this.plugin);
            return;
        }
        final int[] itemSlots = ShopCategory.itemSlots(rows);
        int i = 0;
        while (i < itemSlots.length) {
            if (itemSlots[i] == slot) {
                final int idx = s.page * itemSlots.length + i;
                if (idx >= cat.items.size()) {
                    return;
                }
                final ShopItem item = cat.items.get(idx);
                if (right && item.sellable) {
                    this.sellAll(p, item);
                    return;
                }
                if (right && !item.sellable) {
                    p.sendMessage(cfg.msgNotSellable());
                    return;
                }
                if (item.buyable) {
                    Gui.openBuy(p, item, 1, this.plugin);
                    return;
                }
                if (item.sellable) {
                    this.sellAll(p, item);
                    return;
                }
                p.sendMessage(cfg.msgNotBuyable());
                Gui.sound(p, cfg.sndNoMoney(), this.plugin);
            }
            else {
                ++i;
            }
        }
    }
    
    private void handleBuy(final Player p, final int slot, final Session s, final int size) {
        final ShopItem item = this.plugin.getShops().findItem(s.catId, s.itemId);
        if (item == null) {
            return;
        }
        final int amt = s.buyAmount;
        final int confirmSlot = size - 9 + 2;
        final int cancelSlot = size - 9 + 6;
        final int backSlot = size - 9;
        if (slot == 10) {
            Gui.refreshBuy(p, item, Math.min(amt + 32, 5000), this.plugin);
            return;
        }
        if (slot == 11) {
            Gui.refreshBuy(p, item, Math.min(amt + 16, 5000), this.plugin);
            return;
        }
        if (slot == 12) {
            Gui.refreshBuy(p, item, Math.min(amt + 1, 5000), this.plugin);
            return;
        }
        if (slot == 14) {
            Gui.refreshBuy(p, item, Math.max(amt - 1, 1), this.plugin);
            return;
        }
        if (slot == 15) {
            Gui.refreshBuy(p, item, Math.max(amt - 16, 1), this.plugin);
            return;
        }
        if (slot == 16) {
            Gui.refreshBuy(p, item, Math.max(amt - 32, 1), this.plugin);
            return;
        }
        if (slot == confirmSlot) {
            this.executeBuy(p, item, s.buyAmount, s);
            return;
        }
        if (slot == cancelSlot || slot == backSlot) {
            final ShopCategory cat = this.plugin.getShops().get(s.catId);
            if (cat != null) {
                Gui.openCat(p, cat, 0, this.plugin);
            }
        }
    }
    
    private void executeBuy(final Player p, final ShopItem item, final int amount, final Session s) {
        final Cfg cfg = this.plugin.getCfg();
        final double total = item.buyPrice * amount;
        final String sym = cfg.sym();
        final String price = sym + DShop.fmtPrice(total);
        if (!this.plugin.getEconomy().has((OfflinePlayer)p, total)) {
            p.sendMessage(cfg.msgNoMoney().replace("{price}", price));
            Gui.actionBar(p, cfg.abNoMoney().replace("{price}", price), this.plugin);
            Gui.sound(p, cfg.sndNoMoney(), this.plugin);
            Gui.refreshBuy(p, item, amount, this.plugin);
            return;
        }
        this.plugin.getEconomy().withdrawPlayer((OfflinePlayer)p, total);
        int stack;
        for (int rem = amount; rem > 0; rem -= stack) {
            stack = Math.min(rem, item.display.getType().getMaxStackSize());
            final ItemStack toGive = item.display.clone();
            toGive.setAmount(stack);
            final Map<Integer, ItemStack> leftover = p.getInventory().addItem(new ItemStack[] { toGive });
            for (final ItemStack drop : leftover.values()) {
                p.getWorld().dropItemNaturally(p.getLocation(), drop);
            }
        }
        final String name = item.displayName();
        p.sendMessage(cfg.msgBought().replace("{amount}", String.valueOf(amount)).replace("{item}", name).replace("{price}", price));
        Gui.actionBar(p, cfg.abBought().replace("{amount}", String.valueOf(amount)).replace("{item}", name).replace("{price}", price), this.plugin);
        Gui.sound(p, cfg.sndBuy(), this.plugin);
        Gui.refreshBuy(p, item, amount, this.plugin);
    }
    
    private void sellAll(final Player p, final ShopItem item) {
        final Cfg cfg = this.plugin.getCfg();
        final Material mat = item.display.getType();
        final String sym = cfg.sym();
        int count = 0;
        for (final ItemStack is : p.getInventory().getContents()) {
            if (is != null && is.getType() == mat) {
                count += is.getAmount();
            }
        }
        if (count == 0) {
            p.sendMessage(cfg.msgNoItems().replace("{item}", item.displayName()));
            Gui.sound(p, cfg.sndNoMoney(), this.plugin);
            return;
        }
        int toRemove = count;
        final ItemStack[] contents = p.getInventory().getContents();
        for (int i = 0; i < contents.length && toRemove > 0; ++i) {
            if (contents[i] != null) {
                if (contents[i].getType() == mat) {
                    final int del = Math.min(toRemove, contents[i].getAmount());
                    contents[i].setAmount(contents[i].getAmount() - del);
                    if (contents[i].getAmount() <= 0) {
                        contents[i] = null;
                    }
                    toRemove -= del;
                }
            }
        }
        p.getInventory().setContents(contents);
        p.updateInventory();
        final double total = item.sellPrice * count;
        this.plugin.getEconomy().depositPlayer((OfflinePlayer)p, total);
        final String name = item.displayName();
        final String price = sym + DShop.fmtPrice(total);
        p.sendMessage(cfg.msgSold().replace("{amount}", String.valueOf(count)).replace("{item}", name).replace("{price}", price));
        Gui.actionBar(p, cfg.abSold().replace("{amount}", String.valueOf(count)).replace("{item}", name).replace("{price}", price), this.plugin);
        Gui.sound(p, cfg.sndSell(), this.plugin);
    }
}
