package com.veloriastudio.veloria.listeners;

import com.veloriastudio.veloria.VeloriaPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

public class JoinListener implements Listener {

    private final VeloriaPlugin plugin;

    public JoinListener(VeloriaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        // Forceban: isim bazli, IP degismesine (VPN) bakmaksizin engeller
        if (plugin.getModerationManager().isForcebanned(event.getName())) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    plugin.getModerationManager().forcebanEkraniMesaji(
                            plugin.getModerationManager().getForcebanSebep(event.getName())));
            return;
        }

        // Normal ban kontrolu
        if (plugin.getModerationManager().isBanned(event.getUniqueId())) {
            long bitis = plugin.getModerationManager().getBanBitis(event.getUniqueId());
            String sebep = plugin.getModerationManager().getBanSebep(event.getUniqueId());
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                    plugin.getModerationManager().banEkraniMesaji(sebep, bitis));
        }
    }
}
