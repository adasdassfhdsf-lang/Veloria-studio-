package com.veloriastudio.veloria.gui;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.data.EventData;
import com.veloriastudio.veloria.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * /odul ayarla <etkinlik> ve /etkinlik menü <etkinlik> komutlarinin actigi
 * odul ayarlama arayuzu. Oyuncu odul olarak vermek istedigi esyayi
 * ortadaki (13.) slota koyar, envanteri kapattiginda esya otomatik kaydedilir.
 */
public class RewardGUI {

    public static final String BASLIK_ON_EKI = "§8Ödül Ayarla: §d";
    private static final int ODUL_SLOTU = 13;

    public static Inventory ac(VeloriaPlugin plugin, Player p, EventData etkinlik) {
        Inventory inv = Bukkit.createInventory(null, 27, BASLIK_ON_EKI + etkinlik.getIsim());

        ItemStack cam = camEsya();
        for (int i = 0; i < 27; i++) {
            if (i != ODUL_SLOTU) inv.setItem(i, cam);
        }

        if (etkinlik.getOdul() != null) {
            inv.setItem(ODUL_SLOTU, etkinlik.getOdul().clone());
        } else {
            ItemStack bosSlot = new ItemStack(Material.CHEST);
            ItemMeta meta = bosSlot.getItemMeta();
            meta.setDisplayName(ColorUtil.renklendir("&eÖdül eşyasını buraya koy!"));
            List<String> lore = new ArrayList<>();
            lore.add(ColorUtil.renklendir("&7Bu slota koyduğun eşya"));
            lore.add(ColorUtil.renklendir("&7etkinlik ödülü olacak."));
            meta.setLore(lore);
            bosSlot.setItemMeta(meta);
            inv.setItem(ODUL_SLOTU, bosSlot);
        }

        p.openInventory(inv);
        return inv;
    }

    public static int getOduSlotu() {
        return ODUL_SLOTU;
    }

    private static ItemStack camEsya() {
        ItemStack cam = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = cam.getItemMeta();
        meta.setDisplayName(" ");
        cam.setItemMeta(meta);
        return cam;
    }
}
