package com.veloriastudio.veloria.listeners;

import com.veloriastudio.veloria.VeloriaPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathListener implements Listener {

    private final VeloriaPlugin plugin;

    public DeathListener(VeloriaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player olen = event.getEntity();
        Player katil = olen.getKiller();

        // Klan puan sistemi: bir klan uyesi birini oldururse 1 puan kazanir
        if (katil != null && plugin.getClanManager().oyuncuKlandaMi(katil.getUniqueId())) {
            plugin.getClanManager().puanEkle(katil.getUniqueId(), 1);
        }

        // Etkinlik elenme kontrolu
        if (plugin.getEventManager().etkinlikAktifMi()
                && plugin.getEventManager().oyuncuEtkinliktemi(olen.getUniqueId())) {
            plugin.getEventManager().oyuncuElendi(olen);
        }
    }
}
