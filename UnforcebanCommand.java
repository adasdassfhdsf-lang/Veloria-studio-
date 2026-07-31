package com.veloriastudio.veloria.listeners;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.data.EventData;
import com.veloriastudio.veloria.gui.RewardGUI;
import com.veloriastudio.veloria.util.ColorUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Odul ayarlama GUI'sindeki (RewardGUI) tiklama ve kapama olaylarini yonetir.
 * Isim "EventPvpListener" tarihsel olarak kaldi; icerik odul GUI yonetimidir.
 */
public class EventPvpListener implements Listener {

    private final VeloriaPlugin plugin;

    public EventPvpListener(VeloriaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        String baslik = event.getView().getTitle();
        if (baslik == null || !baslik.startsWith(RewardGUI.BASLIK_ON_EKI)) return;

        // Sadece odul slotuna esya konulmasina/alinmasina izin ver, cam esyalar sabit
        if (event.getRawSlot() != RewardGUI.getOduSlotu() && event.getClickedInventory() != null
                && event.getClickedInventory().equals(event.getView().getTopInventory())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        String baslik = event.getView().getTitle();
        if (baslik == null || !baslik.startsWith(RewardGUI.BASLIK_ON_EKI)) return;

        String etkinlikAdi = baslik.substring(RewardGUI.BASLIK_ON_EKI.length());
        EventData etkinlik = plugin.getEventManager().getEtkinlik(etkinlikAdi);
        if (etkinlik == null) return;

        ItemStack odulEsyasi = event.getInventory().getItem(RewardGUI.getOduSlotu());
        if (odulEsyasi != null && odulEsyasi.getType() != org.bukkit.Material.CHEST
                && odulEsyasi.getType() != org.bukkit.Material.AIR) {
            etkinlik.setOdul(odulEsyasi.clone());
            if (event.getPlayer() instanceof Player p) {
                p.sendMessage(ColorUtil.renklendir("&a" + etkinlik.getIsim() + " &7etkinliğinin ödülü kaydedildi!"));
            }
        }
    }
}
