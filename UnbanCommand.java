package com.veloriastudio.veloria.managers;

import com.veloriastudio.veloria.VeloriaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * LuckPerms kurulu olmadigi icin dahili basit bir grup sistemi kullanilir.
 * /veloriagrup <oyuncu> <grup> ile oyuncular gruplara atanir.
 * /sohbet-rengi ayarla <grup> <renkkodu> ile o gruptaki oyuncularin sohbet rengi belirlenir.
 * Yetkili (op) oyuncular kendi mesajlarinda dogrudan & kodu kullanabilir,
 * ya da /sohbet-rengi kendi <renkkodu> ile kendilerine ozel sabit renk atayabilir.
 */
public class ChatManager {

    private final VeloriaPlugin plugin;
    private final File file;
    private final YamlConfiguration yaml;

    private final Map<String, String> grupRenkleri = new HashMap<>(); // grup -> &kod
    private final Map<UUID, String> oyuncuGrubu = new HashMap<>();    // uuid -> grup
    private final Map<UUID, String> kisiselRenk = new HashMap<>();    // uuid -> &kod (oplar icin)

    private boolean smallCapsAktif;

    public ChatManager(VeloriaPlugin plugin) {
        this.plugin = plugin;
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) dataFolder.mkdirs();
        this.file = new File(dataFolder, "sohbet.yml");
        this.yaml = YamlConfiguration.loadConfiguration(file);
        this.smallCapsAktif = plugin.getConfig().getBoolean("small-caps.aktif", true);
        yukle();
    }

    private void yukle() {
        if (yaml.isConfigurationSection("grup-renkleri")) {
            for (String grup : yaml.getConfigurationSection("grup-renkleri").getKeys(false)) {
                grupRenkleri.put(grup.toLowerCase(), yaml.getString("grup-renkleri." + grup));
            }
        }
        if (yaml.isConfigurationSection("oyuncu-gruplari")) {
            for (String uuidStr : yaml.getConfigurationSection("oyuncu-gruplari").getKeys(false)) {
                try {
                    oyuncuGrubu.put(UUID.fromString(uuidStr), yaml.getString("oyuncu-gruplari." + uuidStr));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (yaml.isConfigurationSection("kisisel-renkler")) {
            for (String uuidStr : yaml.getConfigurationSection("kisisel-renkler").getKeys(false)) {
                try {
                    kisiselRenk.put(UUID.fromString(uuidStr), yaml.getString("kisisel-renkler." + uuidStr));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    private void kaydet() {
        yaml.set("grup-renkleri", null);
        grupRenkleri.forEach((k, v) -> yaml.set("grup-renkleri." + k, v));
        yaml.set("oyuncu-gruplari", null);
        oyuncuGrubu.forEach((k, v) -> yaml.set("oyuncu-gruplari." + k, v));
        yaml.set("kisisel-renkler", null);
        kisiselRenk.forEach((k, v) -> yaml.set("kisisel-renkler." + k, v));
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("sohbet.yml kaydedilemedi: " + e.getMessage());
        }
    }

    public void grupRengiAyarla(String grup, String renkKodu) {
        grupRenkleri.put(grup.toLowerCase(), renkKodu);
        kaydet();
    }

    public void oyuncuyuGrubaAta(UUID uuid, String grup) {
        oyuncuGrubu.put(uuid, grup.toLowerCase());
        kaydet();
    }

    public void kisiselRenkAyarla(UUID uuid, String renkKodu) {
        kisiselRenk.put(uuid, renkKodu);
        kaydet();
    }

    public String getOyuncuGrubu(UUID uuid) {
        return oyuncuGrubu.getOrDefault(uuid,
                plugin.getConfig().getString("sohbet.varsayilan-grup", "default"));
    }

    public String getGrupRengi(String grup) {
        return grupRenkleri.get(grup.toLowerCase());
    }

    public String getKisiselRenk(UUID uuid) {
        return kisiselRenk.get(uuid);
    }

    public boolean isSmallCapsAktif() {
        return smallCapsAktif;
    }

    public void setSmallCapsAktif(boolean aktif) {
        this.smallCapsAktif = aktif;
        plugin.getConfig().set("small-caps.aktif", aktif);
        plugin.saveConfig();
    }
}
