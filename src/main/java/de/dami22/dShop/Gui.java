package de.dami22.dShop;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.ChatMessageType;
import org.bukkit.Sound;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Iterator;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import java.util.List;
import java.util.Collections;
import org.bukkit.inventory.Inventory;

class Gui
{
    private static void border(final Inventory inv, final int rows, final DShop plugin) {
        final Cfg cfg = plugin.getCfg();
        final Material m = ShopManager.mat(cfg.borderMat());
        final ItemStack b = ShopManager.item(m, cfg.borderName(), (List)Collections.emptyList());
        final int size = rows * 9;
        for (int i = 0; i < 9; ++i) {
            inv.setItem(i, b);
        }
        for (int i = size - 9; i < size; ++i) {
            inv.setItem(i, b);
        }
        for (int row = 1; row < rows - 1; ++row) {
            inv.setItem(row * 9, b);
            inv.setItem(row * 9 + 8, b);
        }
    }
    
    static void openMain(final Player p, final DShop plugin) {
        final Cfg cfg = plugin.getCfg();
        final int rows = cfg.rowsMain();
        final int size = rows * 9;
        final Inventory inv = Bukkit.createInventory((InventoryHolder)null, size, cfg.titleMain());
        border(inv, rows, plugin);
        for (final ShopCategory cat : plugin.getShops().list()) {
            if (cat.guiSlot >= 0 && cat.guiSlot < size) {
                inv.setItem(cat.guiSlot, cat.icon);
            }
        }
        p.openInventory(inv);
        Session.setMain(p);
        sound(p, cfg.sndOpen(), plugin);
    }
    
    static void openCat(final Player p, final ShopCategory cat, final int page, final DShop plugin) {
        final Cfg cfg = plugin.getCfg();
        final int rows = cfg.rowsCategory();
        final int size = rows * 9;
        final int[] itemSlots = ShopCategory.itemSlots(rows);
        final String title = cfg.titleCat().replace("{category}", DShop.strip(cat.displayName)).replace("{page}", String.valueOf(page + 1)).replace("{pages}", String.valueOf(cat.totalPages(rows)));
        final Inventory inv = Bukkit.createInventory((InventoryHolder)null, size, title);
        border(inv, rows, plugin);
        final int start = page * itemSlots.length;
        for (int i = 0; i < itemSlots.length; ++i) {
            final int idx = start + i;
            if (idx >= cat.items.size()) {
                break;
            }
            inv.setItem(itemSlots[i], cat.items.get(idx).display);
        }
        final int bottomLeft = size - 9;
        final int bottomRight = size - 1;
        final int topRight = 8;
        final boolean hasNext = page < cat.totalPages(rows) - 1;
        final boolean hasPrev = page > 0;
        if (hasPrev) {
            inv.setItem(bottomLeft, ShopManager.quick(cfg.prevMat(), cfg.prevName(), (List)cfg.prevLore()));
        }
        if (hasNext) {
            inv.setItem(bottomRight, ShopManager.quick(cfg.nextMat(), cfg.nextName(), (List)cfg.nextLore()));
            inv.setItem(topRight, ShopManager.quick(cfg.backMat(), cfg.backName(), (List)cfg.backLore()));
        }
        else {
            inv.setItem(bottomRight, ShopManager.quick(cfg.backMat(), cfg.backName(), (List)cfg.backLore()));
        }
        p.openInventory(inv);
        Session.setCat(p, cat.id, page);
        sound(p, cfg.sndClick(), plugin);
    }
    
    static void openBuy(final Player p, final ShopItem item, final int amount, final DShop plugin) {
        final Cfg cfg = plugin.getCfg();
        final int rows = cfg.rowsBuy();
        final int size = rows * 9;
        final Inventory inv = Bukkit.createInventory((InventoryHolder)null, size, cfg.titleBuy());
        border(inv, rows, plugin);
        final int centerSlot = rows / 2 * 9 + 4;
        final ItemStack displayItem = item.display.clone();
        displayItem.setAmount(Math.max(1, Math.min(64, (int)Math.round(amount / 5000.0 * 64.0))));
        inv.setItem(centerSlot, displayItem);
        final String pc = cfg.plusColor() + "&l+";
        final String mc = cfg.minusColor() + "&l-";
        final String pm = cfg.plusMat();
        final String mm = cfg.minusMat();
        inv.setItem(10, ShopManager.quick(pm, pc + "32"));
        inv.setItem(11, ShopManager.quick(pm, pc + "16"));
        inv.setItem(12, ShopManager.quick(pm, pc));
        inv.setItem(14, ShopManager.quick(mm, mc));
        inv.setItem(15, ShopManager.quick(mm, mc + "16"));
        inv.setItem(16, ShopManager.quick(mm, mc + "32"));
        final double total = item.buyPrice * amount;
        final String sym = cfg.sym();
        final String amtName = cfg.amountName().replace("{amount}", String.valueOf(amount)).replace((CharSequence)"{total}", sym + DShop.fmtPrice(total)).replace((CharSequence)"{price}", sym + DShop.fmtPrice(item.buyPrice));
        final List<String> amtLore = new ArrayList<String>();
        for (String l : cfg.amountLore()) {
            amtLore.add(l.replace("{amount}", String.valueOf(amount)).replace((CharSequence)"{total}", sym + DShop.fmtPrice(total)).replace((CharSequence)"{price}", sym + DShop.fmtPrice(item.buyPrice)));
        }
        if (amtLore.isEmpty()) {
            amtLore.add(DShop.color("&7Gesamt: &e" + sym + DShop.fmtPrice(total)));
            amtLore.add(DShop.color("&7Pro Item: &e" + sym + DShop.fmtPrice(item.buyPrice)));
        }
        final ItemStack amtItem = ShopManager.item(ShopManager.mat(cfg.amountMat()), amtName, (List)amtLore);
        inv.setItem(size - 9 + 4, amtItem);
        final List<String> confLore = new ArrayList<String>(cfg.confirmLore());
        if (confLore.isEmpty()) {
            confLore.add(DShop.color("&7" + amount + "x " + item.displayName()));
            confLore.add(DShop.color("&7Preis: &e" + sym + DShop.fmtPrice(total)));
        }
        inv.setItem(size - 9 + 2, ShopManager.quick(cfg.confirmMat(), cfg.confirmName(), (List)confLore));
        final List<String> cancLore = new ArrayList<String>(cfg.cancelLore());
        if (cancLore.isEmpty()) {
            cancLore.add(DShop.color("&7Klicke zum Abbrechen."));
        }
        inv.setItem(size - 9 + 6, ShopManager.quick(cfg.cancelMat(), cfg.cancelName(), (List)cancLore));
        inv.setItem(size - 9, ShopManager.quick(cfg.backMat(), cfg.backName(), (List)cfg.backLore()));
        p.openInventory(inv);
        Session.setBuy(p, item.catId, item.id, amount);
        sound(p, cfg.sndClick(), plugin);
    }
    
    static void refreshBuy(final Player p, final ShopItem item, final int amount, final DShop plugin) {
        final Inventory inv = p.getOpenInventory().getTopInventory();
        final Cfg cfg = plugin.getCfg();
        final int rows = cfg.rowsBuy();
        final int size = rows * 9;
        if (inv.getSize() != size) {
            openBuy(p, item, amount, plugin);
            return;
        }
        final double total = item.buyPrice * amount;
        final String sym = cfg.sym();
        final String amtName = cfg.amountName().replace("{amount}", String.valueOf(amount)).replace((CharSequence)"{total}", sym + DShop.fmtPrice(total)).replace((CharSequence)"{price}", sym + DShop.fmtPrice(item.buyPrice));
        final List<String> amtLore = new ArrayList<String>();
        for (String l : cfg.amountLore()) {
            amtLore.add(l.replace("{amount}", String.valueOf(amount)).replace((CharSequence)"{total}", sym + DShop.fmtPrice(total)).replace((CharSequence)"{price}", sym + DShop.fmtPrice(item.buyPrice)));
        }
        if (amtLore.isEmpty()) {
            amtLore.add(DShop.color("&7Gesamt: &e" + sym + DShop.fmtPrice(total)));
            amtLore.add(DShop.color("&7Pro Item: &e" + sym + DShop.fmtPrice(item.buyPrice)));
        }
        final int stackAmt = Math.max(1, Math.min(64, (int)Math.round(amount / 5000.0 * 64.0)));
        final int centerSlot = rows / 2 * 9 + 4;
        final ItemStack curDisplay = inv.getItem(centerSlot);
        if (curDisplay != null && curDisplay.getAmount() != stackAmt) {
            final ItemStack newDisplay = curDisplay.clone();
            newDisplay.setAmount(stackAmt);
            inv.setItem(centerSlot, newDisplay);
        }
        final ItemStack newAmt = ShopManager.item(ShopManager.mat(cfg.amountMat()), amtName, (List)amtLore);
        final ItemStack curAmt = inv.getItem(size - 9 + 4);
        if (curAmt == null || curAmt.getItemMeta() == null || !amtName.equals(curAmt.getItemMeta().getDisplayName())) {
            inv.setItem(size - 9 + 4, newAmt);
        }
        final List<String> confLore = new ArrayList<String>(cfg.confirmLore());
        if (confLore.isEmpty()) {
            confLore.add(DShop.color("&7" + amount + "x " + item.displayName()));
            confLore.add(DShop.color("&7Preis: &e" + sym + DShop.fmtPrice(total)));
        }
        final ItemStack newConf = ShopManager.quick(cfg.confirmMat(), cfg.confirmName(), (List)confLore);
        final ItemStack curConf = inv.getItem(size - 9 + 2);
        final List<String> curLore = (curConf != null && curConf.getItemMeta() != null && curConf.getItemMeta().getLore() != null) ? curConf.getItemMeta().getLore() : Collections.emptyList();
        if (!confLore.equals(curLore)) {
            inv.setItem(size - 9 + 2, newConf);
        }
        Session.setBuy(p, item.catId, item.id, amount);
        sound(p, cfg.sndClick(), plugin);
    }
    
    static void sound(final Player p, final String name, final DShop plugin) {
        if (!plugin.getCfg().soundsEnabled()) {
            return;
        }
        try {
            final Sound s = Sound.valueOf(name.toUpperCase().replace(".", "_"));
            p.playSound(p.getLocation(), s, plugin.getCfg().soundVol(), plugin.getCfg().soundPitch());
        }
        catch (final IllegalArgumentException ex) {}
    }
    
    static void actionBar(final Player p, final String msg, final DShop plugin) {
        if (!plugin.getCfg().abEnabled()) {
            return;
        }
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent(DShop.color(msg)));
    }
}
