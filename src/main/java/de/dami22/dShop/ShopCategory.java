package de.dami22.dShop;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;

class ShopCategory
{
    final String id;
    final String displayName;
    final ItemStack icon;
    final int guiSlot;
    final List<ShopItem> items;
    
    ShopCategory(final String id, final String displayName, final ItemStack icon, final int guiSlot) {
        this.items = new ArrayList();
        this.id = id;
        this.displayName = displayName;
        this.icon = icon;
        this.guiSlot = guiSlot;
    }
    
    static int[] itemSlots(final int rows) {
        final List<Integer> slots = new ArrayList<Integer>();
        for (int row = 1; row < rows - 1; ++row) {
            for (int col = 1; col <= 7; ++col) {
                slots.add(row * 9 + col);
            }
        }
        final int[] arr = new int[slots.size()];
        for (int i = 0; i < slots.size(); ++i) {
            arr[i] = slots.get(i);
        }
        return arr;
    }
    
    int totalPages(final int rows) {
        final int perPage = itemSlots(rows).length;
        return Math.max(1, (int)Math.ceil(this.items.size() / (double)perPage));
    }
}
