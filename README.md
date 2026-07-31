package com.veloriastudio.veloria.commands;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class UnbanCommand implements CommandExecutor {

    private final VeloriaPlugin plugin;

    public UnbanCommand(VeloriaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("veloria.mod")) {
            sender.sendMessage(ColorUtil.renklendir(plugin.mesaj("yetkisiz")));
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(ColorUtil.renklendir("&cKullanim: &7/unban <oyuncu>"));
            return true;
        }
        OfflinePlayer hedef = Bukkit.getOfflinePlayer(args[0]);
        if (!plugin.getModerationManager().isBanned(hedef.getUniqueId())) {
            sender.sendMessage(ColorUtil.renklendir("&cBu oyuncu zaten banlı değil."));
            return true;
        }
        plugin.getModerationManager().unban(hedef.getUniqueId());
        sender.sendMessage(ColorUtil.renklendir("&a" + hedef.getName() + " &7artık banlı değil."));
        return true;
    }
}
