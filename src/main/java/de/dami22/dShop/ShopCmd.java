package de.dami22.dShop;

import java.util.Collections;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.command.CommandExecutor;

class ShopCmd implements CommandExecutor, TabCompleter
{
    private final DShop plugin;
    
    ShopCmd(final DShop p) {
        this.plugin = p;
    }
    
    public boolean onCommand(final CommandSender sender, final Command cmd, final String label, final String[] args) {
        final Cfg cfg = this.plugin.getCfg();
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("dshop.reload")) {
                sender.sendMessage(cfg.msgNoPerms());
                return true;
            }
            this.plugin.reload();
            sender.sendMessage(cfg.msgReloaded());
            return true;
        }
        else {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Only players can use /shop.");
                return true;
            }
            final Player p = (Player)sender;
            if (!p.hasPermission("dshop.use")) {
                p.sendMessage(cfg.msgNoPerms());
                return true;
            }
            Gui.openMain(p, this.plugin);
            return true;
        }
    }
    
    public List<String> onTabComplete(final CommandSender s, final Command c, final String a, final String[] args) {
        if (args.length == 1 && s.hasPermission("dshop.reload")) {
            return Collections.singletonList("reload");
        }
        return Collections.emptyList();
    }
}
