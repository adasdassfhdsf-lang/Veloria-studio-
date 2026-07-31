package com.veloriastudio.veloria.managers;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.data.ClanData;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ClanManager {

    private final VeloriaPlugin plugin;
    private final File file;
    private final YamlConfiguration yaml;

    // klan adi (lowercase) -> ClanData
    private final Map<String, ClanData> klanlar = new HashMap<>();
    // oyuncu uuid -> klan adi (lowercase)
    private final Map<UUID, String> oyuncuKlan = new HashMap<>();
    // bekleyen davetler: davet edilen uuid -> klan adi (lowercase)
    private final Map<UUID, String> bekleyenDavetler = new HashMap<>();

    public ClanManager(VeloriaPlugin plugin) {
        this.plugin = plugin;
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) dataFolder.mkdirs();
        this.file = new File(dataFolder, "klanlar.yml");
        this.yaml = YamlConfiguration.loadConfiguration(file);
        yukle();
    }

    private void yukle() {
        ConfigurationSection kok = yaml.getConfigurationSection("klanlar");
        if (kok == null) return;
        for (String klanAdi : kok.getKeys(false)) {
            ConfigurationSection sec = kok.getConfigurationSection(klanAdi);
            if (sec == null) continue;
            UUID kurucu = UUID.fromString(sec.getString("kurucu"));
            ClanData data = new ClanData(sec.getString("isim", klanAdi), kurucu);
            data.getUyeler().clear();
            data.getYetkililer().clear();
            for (String uyeStr : sec.getStringList("uyeler")) {
                data.getUyeler().add(UUID.fromString(uyeStr));
            }
            for (String yetStr : sec.getStringList("yetkililer")) {
                data.getYetkililer().add(UUID.fromString(yetStr));
            }
            data.setPuan(sec.getInt("puan", 0));
            klanlar.put(klanAdi.toLowerCase(), data);
            for (UUID uye : data.getUyeler()) {
                oyuncuKlan.put(uye, klanAdi.toLowerCase());
            }
        }
    }

    public void kaydet() {
        yaml.set("klanlar", null);
        for (Map.Entry<String, ClanData> entry : klanlar.entrySet()) {
            ClanData data = entry.getValue();
            String yol = "klanlar." + entry.getKey();
            yaml.set(yol + ".isim", data.getIsim());
            yaml.set(yol + ".kurucu", data.getKurucu().toString());
            List<String> uyeler = new ArrayList<>();
            data.getUyeler().forEach(u -> uyeler.add(u.toString()));
            yaml.set(yol + ".uyeler", uyeler);
            List<String> yetkililer = new ArrayList<>();
            data.getYetkililer().forEach(u -> yetkililer.add(u.toString()));
            yaml.set(yol + ".yetkililer", yetkililer);
            yaml.set(yol + ".puan", data.getPuan());
        }
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("klanlar.yml kaydedilemedi: " + e.getMessage());
        }
    }

    public boolean klanVarMi(String isim) {
        return klanlar.containsKey(isim.toLowerCase());
    }

    public boolean oyuncuKlandaMi(UUID uuid) {
        return oyuncuKlan.containsKey(uuid);
    }

    public ClanData getOyuncununKlani(UUID uuid) {
        String klanAdi = oyuncuKlan.get(uuid);
        return klanAdi == null ? null : klanlar.get(klanAdi);
    }

    public ClanData getKlan(String isim) {
        return klanlar.get(isim.toLowerCase());
    }

    public Collection<ClanData> tumKlanlar() {
        return klanlar.values();
    }

    public ClanData olustur(String isim, UUID kurucu) {
        ClanData data = new ClanData(isim, kurucu);
        klanlar.put(isim.toLowerCase(), data);
        oyuncuKlan.put(kurucu, isim.toLowerCase());
        kaydet();
        return data;
    }

    public void davetGonder(UUID davetEden, String klanAdi, UUID davetEdilen) {
        bekleyenDavetler.put(davetEdilen, klanAdi.toLowerCase());
    }

    public String bekleyenDavet(UUID uuid) {
        return bekleyenDavetler.get(uuid);
    }

    public void davetiKabulEt(UUID uuid) {
        String klanAdi = bekleyenDavetler.remove(uuid);
        if (klanAdi == null) return;
        ClanData data = klanlar.get(klanAdi);
        if (data == null) return;
        data.getUyeler().add(uuid);
        oyuncuKlan.put(uuid, klanAdi);
        kaydet();
    }

    public void davetiReddet(UUID uuid) {
        bekleyenDavetler.remove(uuid);
    }

    public void oyuncuyuAt(ClanData klan, UUID hedef) {
        klan.getUyeler().remove(hedef);
        klan.getYetkililer().remove(hedef);
        oyuncuKlan.remove(hedef);
        kaydet();
    }

    public void yetkiVer(ClanData klan, UUID hedef) {
        klan.getYetkililer().add(hedef);
        kaydet();
    }

    public void adDegistir(ClanData klan, String yeniAd) {
        String eskiAnahtar = klan.getIsim().toLowerCase();
        klanlar.remove(eskiAnahtar);
        klan.setIsim(yeniAd);
        klanlar.put(yeniAd.toLowerCase(), klan);
        kaydet();
    }

    public void puanEkle(UUID uuid, int miktar) {
        ClanData klan = getOyuncununKlani(uuid);
        if (klan != null) {
            klan.puanEkle(miktar);
            kaydet();
        }
    }

    public List<ClanData> siralama() {
        List<ClanData> list = new ArrayList<>(klanlar.values());
        list.sort((a, b) -> Integer.compare(b.getPuan(), a.getPuan()));
        return list;
    }

    public void klanaMesajGonder(ClanData klan, String mesaj) {
        for (UUID uye : klan.getUyeler()) {
            Player p = Bukkit.getPlayer(uye);
            if (p != null && p.isOnline()) {
                p.sendMessage(mesaj);
            }
        }
    }
}
