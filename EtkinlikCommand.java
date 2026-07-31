package com.veloriastudio.veloria.managers;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.data.EventData;
import com.veloriastudio.veloria.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.*;

public class EventManager {

    private final VeloriaPlugin plugin;
    private final Map<String, EventData> etkinlikler = new HashMap<>();

    // aktif etkinlikteki oyuncular (canli)
    private final Set<UUID> aktifOyuncular = new HashSet<>();
    private EventData aktifEtkinlik = null;

    public EventManager(VeloriaPlugin plugin) {
        this.plugin = plugin;
    }

    public EventData olustur(String isim, String tur) {
        EventData data = new EventData(isim, tur);
        etkinlikler.put(isim.toLowerCase(), data);
        return data;
    }

    public EventData getEtkinlik(String isim) {
        return etkinlikler.get(isim.toLowerCase());
    }

    public Collection<EventData> tumEtkinlikler() {
        return etkinlikler.values();
    }

    public boolean etkinlikAktifMi() {
        return aktifEtkinlik != null;
    }

    public EventData getAktifEtkinlik() {
        return aktifEtkinlik;
    }

    /**
     * Etkinligi baslatir: tum online oyunculari (spectator olmayan) toplar,
     * ayni kiti verir ve son kalan oyuncu kazanana kadar devam eder.
     */
    public boolean baslat(EventData etkinlik) {
        if (aktifEtkinlik != null) return false;
        if (etkinlik.getKonum() == null) return false;

        aktifEtkinlik = etkinlik;
        etkinlik.setAktif(true);
        aktifOyuncular.clear();

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getGameMode() == GameMode.SPECTATOR) continue;
            aktifOyuncular.add(p.getUniqueId());
            hazirla(p, etkinlik.getKonum());
        }

        Bukkit.broadcastMessage(ColorUtil.renklendir(
                "&8&m----------------------------\n" +
                        "&d&lVELORIA STUDIO &7» &d" + etkinlik.getIsim() + " &7etkinliği başladı!\n" +
                        "&7Katılımcı sayısı: &f" + aktifOyuncular.size() + "\n" +
                        "&8&m----------------------------"));
        return true;
    }

    private void hazirla(Player p, Location konum) {
        p.teleport(konum);
        PlayerInventory inv = p.getInventory();
        inv.clear();

        var cfg = plugin.getConfig();
        String zirhTip = cfg.getString("etkinlik.varsayilan-kit.zirh", "IRON");
        String silahTip = cfg.getString("etkinlik.varsayilan-kit.silah", "IRON_SWORD");
        String baltaTip = cfg.getString("etkinlik.varsayilan-kit.balta", "IRON_AXE");
        boolean kalkan = cfg.getBoolean("etkinlik.varsayilan-kit.kalkan", true);

        try {
            inv.setHelmet(new ItemStack(org.bukkit.Material.valueOf(zirhTip + "_HELMET")));
            inv.setChestplate(new ItemStack(org.bukkit.Material.valueOf(zirhTip + "_CHESTPLATE")));
            inv.setLeggings(new ItemStack(org.bukkit.Material.valueOf(zirhTip + "_LEGGINGS")));
            inv.setBoots(new ItemStack(org.bukkit.Material.valueOf(zirhTip + "_BOOTS")));
            inv.addItem(new ItemStack(org.bukkit.Material.valueOf(silahTip)));
            inv.addItem(new ItemStack(org.bukkit.Material.valueOf(baltaTip)));
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Etkinlik kiti icin gecersiz materyal: " + ex.getMessage());
        }
        if (kalkan) {
            inv.setItemInOffHand(new ItemStack(org.bukkit.Material.SHIELD));
        }

        p.setHealth(p.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue());
        p.setFoodLevel(20);
        p.setGameMode(GameMode.SURVIVAL);
    }

    /**
     * Bir oyuncu elendiginde cagrilir (olum). Son kalan oyuncu varsa etkinligi bitirir.
     */
    public void oyuncuElendi(Player p) {
        if (aktifEtkinlik == null) return;
        aktifOyuncular.remove(p.getUniqueId());
        p.sendMessage(ColorUtil.renklendir("&c&lElendin! &7" + aktifEtkinlik.getIsim() + " etkinliğinden çıkarıldın."));

        if (aktifOyuncular.size() == 1) {
            UUID kazananUuid = aktifOyuncular.iterator().next();
            Player kazanan = Bukkit.getPlayer(kazananUuid);
            bitir(kazanan);
        } else if (aktifOyuncular.isEmpty()) {
            bitir(null);
        }
    }

    private void bitir(Player kazanan) {
        if (aktifEtkinlik == null) return;
        EventData etkinlik = aktifEtkinlik;
        etkinlik.setAktif(false);

        if (kazanan != null) {
            Bukkit.broadcastMessage(ColorUtil.renklendir(
                    "&8&m----------------------------\n" +
                            "&d&lVELORIA STUDIO &7» &e" + kazanan.getName() + " &7, &d" + etkinlik.getIsim() +
                            " &7etkinliğini kazandı!\n" +
                            "&8&m----------------------------"));
            if (etkinlik.getOdul() != null) {
                kazanan.getInventory().addItem(etkinlik.getOdul().clone());
                kazanan.sendMessage(ColorUtil.renklendir("&aÖdülün envanterine eklendi!"));
            }
        } else {
            Bukkit.broadcastMessage(ColorUtil.renklendir("&7" + etkinlik.getIsim() + " etkinliği kazanan olmadan bitti."));
        }

        aktifOyuncular.clear();
        aktifEtkinlik = null;
    }

    public boolean oyuncuEtkinliktemi(UUID uuid) {
        return aktifOyuncular.contains(uuid);
    }
}
