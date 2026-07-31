package com.veloriastudio.veloria.managers;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.util.ColorUtil;
import com.veloriastudio.veloria.util.TimeUtil;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ModerationManager {

    private final VeloriaPlugin plugin;

    private final File muteFile;
    private final YamlConfiguration muteYaml;
    private final File banFile;
    private final YamlConfiguration banYaml;
    private final File forcebanFile;
    private final YamlConfiguration forcebanYaml;

    // uuid -> bitis zamani (epoch millis, -1 = kalici)
    private final Map<UUID, Long> muteBitis = new HashMap<>();
    private final Map<UUID, String> muteSebep = new HashMap<>();

    private final Map<UUID, Long> banBitis = new HashMap<>();
    private final Map<UUID, String> banSebep = new HashMap<>();

    // isim(lowercase) -> sebep
    private final Map<String, String> forcebanListesi = new HashMap<>();

    public ModerationManager(VeloriaPlugin plugin) {
        this.plugin = plugin;
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) dataFolder.mkdirs();

        this.muteFile = new File(dataFolder, "mutes.yml");
        this.muteYaml = YamlConfiguration.loadConfiguration(muteFile);
        this.banFile = new File(dataFolder, "bans.yml");
        this.banYaml = YamlConfiguration.loadConfiguration(banFile);
        this.forcebanFile = new File(dataFolder, "forcebans.yml");
        this.forcebanYaml = YamlConfiguration.loadConfiguration(forcebanFile);

        yukle();
    }

    private void yukle() {
        for (String key : muteYaml.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                muteBitis.put(uuid, muteYaml.getLong(key + ".bitis"));
                muteSebep.put(uuid, muteYaml.getString(key + ".sebep", "Belirtilmedi"));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (String key : banYaml.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                banBitis.put(uuid, banYaml.getLong(key + ".bitis"));
                banSebep.put(uuid, banYaml.getString(key + ".sebep", "Belirtilmedi"));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (String key : forcebanYaml.getKeys(false)) {
            forcebanListesi.put(key.toLowerCase(), forcebanYaml.getString(key));
        }
    }

    private void kaydetMute() {
        try {
            for (String key : muteYaml.getKeys(false)) muteYaml.set(key, null);
            for (Map.Entry<UUID, Long> e : muteBitis.entrySet()) {
                muteYaml.set(e.getKey() + ".bitis", e.getValue());
                muteYaml.set(e.getKey() + ".sebep", muteSebep.get(e.getKey()));
            }
            muteYaml.save(muteFile);
        } catch (IOException e) {
            plugin.getLogger().warning("mutes.yml kaydedilemedi: " + e.getMessage());
        }
    }

    private void kaydetBan() {
        try {
            for (String key : banYaml.getKeys(false)) banYaml.set(key, null);
            for (Map.Entry<UUID, Long> e : banBitis.entrySet()) {
                banYaml.set(e.getKey() + ".bitis", e.getValue());
                banYaml.set(e.getKey() + ".sebep", banSebep.get(e.getKey()));
            }
            banYaml.save(banFile);
        } catch (IOException e) {
            plugin.getLogger().warning("bans.yml kaydedilemedi: " + e.getMessage());
        }
    }

    private void kaydetForceban() {
        try {
            for (String key : forcebanYaml.getKeys(false)) forcebanYaml.set(key, null);
            for (Map.Entry<String, String> e : forcebanListesi.entrySet()) {
                forcebanYaml.set(e.getKey(), e.getValue());
            }
            forcebanYaml.save(forcebanFile);
        } catch (IOException e) {
            plugin.getLogger().warning("forcebans.yml kaydedilemedi: " + e.getMessage());
        }
    }

    // ================= MUTE =================

    public void mute(UUID uuid, String sureStr, String sebep) {
        long ms = TimeUtil.parse(sureStr);
        long bitis = ms < 0 ? -1 : System.currentTimeMillis() + ms;
        muteBitis.put(uuid, bitis);
        muteSebep.put(uuid, sebep == null || sebep.isBlank() ? "Belirtilmedi" : sebep);
        kaydetMute();
    }

    public void muteMs(UUID uuid, long ms, String sebep) {
        long bitis = ms < 0 ? -1 : System.currentTimeMillis() + ms;
        muteBitis.put(uuid, bitis);
        muteSebep.put(uuid, sebep == null || sebep.isBlank() ? "Belirtilmedi" : sebep);
        kaydetMute();
    }

    public void unmute(UUID uuid) {
        muteBitis.remove(uuid);
        muteSebep.remove(uuid);
        kaydetMute();
    }

    public boolean isMuted(UUID uuid) {
        Long bitis = muteBitis.get(uuid);
        if (bitis == null) return false;
        if (bitis == -1) return true;
        if (bitis < System.currentTimeMillis()) {
            unmute(uuid);
            return false;
        }
        return true;
    }

    public String getMuteSebep(UUID uuid) {
        return muteSebep.getOrDefault(uuid, "Belirtilmedi");
    }

    public long getMuteBitis(UUID uuid) {
        return muteBitis.getOrDefault(uuid, 0L);
    }

    // ================= BAN =================

    public void ban(UUID uuid, String sureStr, String sebep) {
        long ms = TimeUtil.parse(sureStr);
        long bitis = ms < 0 ? -1 : System.currentTimeMillis() + ms;
        banBitis.put(uuid, bitis);
        banSebep.put(uuid, sebep == null || sebep.isBlank() ? "Belirtilmedi" : sebep);
        kaydetBan();
    }

    public void unban(UUID uuid) {
        banBitis.remove(uuid);
        banSebep.remove(uuid);
        kaydetBan();
    }

    public boolean isBanned(UUID uuid) {
        Long bitis = banBitis.get(uuid);
        if (bitis == null) return false;
        if (bitis == -1) return true;
        if (bitis < System.currentTimeMillis()) {
            unban(uuid);
            return false;
        }
        return true;
    }

    public String getBanSebep(UUID uuid) {
        return banSebep.getOrDefault(uuid, "Belirtilmedi");
    }

    public long getBanBitis(UUID uuid) {
        return banBitis.getOrDefault(uuid, 0L);
    }

    // ================= FORCEBAN =================

    public void forceban(String oyuncuAdi, String sebep) {
        forcebanListesi.put(oyuncuAdi.toLowerCase(), sebep == null || sebep.isBlank() ? "Belirtilmedi" : sebep);
        kaydetForceban();
    }

    public void unforceban(String oyuncuAdi) {
        forcebanListesi.remove(oyuncuAdi.toLowerCase());
        kaydetForceban();
    }

    public boolean isForcebanned(String oyuncuAdi) {
        return forcebanListesi.containsKey(oyuncuAdi.toLowerCase());
    }

    public String getForcebanSebep(String oyuncuAdi) {
        return forcebanListesi.getOrDefault(oyuncuAdi.toLowerCase(), "Belirtilmedi");
    }

    public String banEkraniMesaji(String sebep, long bitis) {
        String sure = bitis < 0 ? "Kalıcı" : TimeUtil.okunabilir(bitis - System.currentTimeMillis());
        return ColorUtil.renklendir(
                "&8&m----------------------------\n" +
                        "&c&lVELORIA STUDIO\n" +
                        "&7Bu sunucudan &cbanlandın&7.\n" +
                        "&7Sebep: &f" + sebep + "\n" +
                        "&7Süre: &f" + sure + "\n" +
                        "&8&m----------------------------");
    }

    public String forcebanEkraniMesaji(String sebep) {
        return ColorUtil.renklendir(
                "&8&m----------------------------\n" +
                        "&4&lVELORIA STUDIO\n" +
                        "&7Bu sunucu &4bulunmuyor&7.\n" +
                        "&8&m----------------------------");
    }
}
