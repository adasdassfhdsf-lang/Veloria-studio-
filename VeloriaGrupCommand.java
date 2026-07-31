package com.veloriastudio.veloria.managers;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

public class AutoMuteManager {

    private final VeloriaPlugin plugin;
    private List<String> kufurListesi = new ArrayList<>();
    private long suanSureMs;
    private boolean aktif;

    public AutoMuteManager(VeloriaPlugin plugin) {
        this.plugin = plugin;
        yukle();
    }

    public void yukle() {
        var cfg = plugin.getConfig();
        this.aktif = cfg.getBoolean("oto-mute.aktif", true);
        this.kufurListesi = cfg.getStringList("oto-mute.kufur-listesi");
        int dakika = cfg.getInt("oto-mute.sure-dakika", 10);
        this.suanSureMs = dakika * 60_000L;
    }

    public boolean isAktif() {
        return aktif;
    }

    public long getSureMs() {
        return suanSureMs;
    }

    /**
     * /otomute degistir <sure> ile suresini gunceller. Ornek: 10dk, 1s, 2g
     */
    public void sureDegistir(String sureStr) {
        long ms = TimeUtil.parse(sureStr);
        if (ms < 0) ms = 10 * 60_000L;
        this.suanSureMs = ms;
        int dakika = (int) (ms / 60_000L);
        plugin.getConfig().set("oto-mute.sure-dakika", dakika);
        plugin.saveConfig();
    }

    /**
     * Mesaj icerisinde kufur var mi kontrol eder (kelime bazli, buyuk/kucuk harf duyarsiz).
     */
    public boolean kufurIcerirMi(String mesaj) {
        if (!aktif || mesaj == null) return false;
        String normalize = mesaj.toLowerCase()
                .replace("0", "o")
                .replace("1", "i")
                .replace("3", "e")
                .replace("4", "a")
                .replace("*", "")
                .replace(".", "")
                .replace("-", "")
                .replace("_", "");
        for (String kufur : kufurListesi) {
            if (kufur == null || kufur.isBlank()) continue;
            if (normalize.contains(kufur.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    public String getUyariMesaji() {
        return plugin.getConfig().getString("oto-mute.uyari-mesaji",
                "&cKüfürlü konuşma tespit edildi, otomatik olarak susturuldun.");
    }
}
