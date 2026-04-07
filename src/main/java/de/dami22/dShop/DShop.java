package de.dami22.dShop;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.List;
import java.util.regex.Matcher;
import org.bukkit.ChatColor;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.Listener;
import org.bukkit.command.TabCompleter;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.Plugin;
import java.util.regex.Pattern;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.java.JavaPlugin;

public class DShop extends JavaPlugin
{
    private static DShop instance;
    private Cfg cfg;
    private ShopManager shopManager;
    private Economy economy;
    static final Pattern HEX;
    
    public void onEnable() {
        (DShop.instance = this).saveDefaultConfig();
        this.cfg = new Cfg(this);
        this.shopManager = new ShopManager(this);
        if (!this.setupEconomy()) {
            this.getLogger().severe("Vault / Economy not found! Disabling dShop.");
            this.getServer().getPluginManager().disablePlugin((Plugin)this);
            return;
        }
        final PluginCommand cmd = this.getCommand("shop");
        if (cmd != null) {
            final ShopCmd ex = new ShopCmd(this);
            cmd.setExecutor((CommandExecutor)ex);
            cmd.setTabCompleter((TabCompleter)ex);
        }
        this.getServer().getPluginManager().registerEvents((Listener)new GuiListener(this), (Plugin)this);
        this.getLogger().info("dShop enabled!");
    }
    
    public void onDisable() {
        this.getLogger().info("dShop disabled.");
    }
    
    private boolean setupEconomy() {
        if (this.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        final RegisteredServiceProvider<Economy> rsp = (RegisteredServiceProvider<Economy>)this.getServer().getServicesManager().getRegistration((Class)Economy.class);
        if (rsp == null) {
            return false;
        }
        this.economy = (Economy)rsp.getProvider();
        return this.economy != null;
    }
    
    public static DShop get() {
        return DShop.instance;
    }
    
    public Cfg getCfg() {
        return this.cfg;
    }
    
    public ShopManager getShops() {
        return this.shopManager;
    }
    
    public Economy getEconomy() {
        return this.economy;
    }
    
    public void reload() {
        this.reloadConfig();
        this.cfg = new Cfg(this);
        this.shopManager = new ShopManager(this);
    }
    
    public static String color(final String text) {
        if (text == null) {
            return "";
        }
        final Matcher m = DShop.HEX.matcher(text);
        final StringBuffer sb = new StringBuffer();
        while (m.find()) {
            final StringBuilder repl = new StringBuilder("§x");
            for (final char c : m.group(1).toCharArray()) {
                repl.append('§').append(c);
            }
            m.appendReplacement(sb, repl.toString());
        }
        m.appendTail(sb);
        return ChatColor.translateAlternateColorCodes('&', sb.toString());
    }
    
    public static List<String> colorList(final List<String> list) {
        return list.stream().map((Function<? super Object, ?>)DShop::color).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
    }
    
    public static String strip(final String text) {
        return ChatColor.stripColor(color(text));
    }
    
    public static String fmtPrice(final double price) {
        if (price == Math.floor(price) && !Double.isInfinite(price)) {
            return String.valueOf((long)price);
        }
        return String.format("%.2f", price);
    }
    
    static {
        DShop.HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");
    }
}
