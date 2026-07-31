package com.veloriastudio.veloria.data;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class ClanData {

    private String isim;
    private String prefix;
    private UUID kurucu;
    private final Set<UUID> uyeler = new LinkedHashSet<>();
    private final Set<UUID> yetkililer = new LinkedHashSet<>();
    private int puan;

    public ClanData(String isim, UUID kurucu) {
        this.isim = isim;
        this.prefix = isim;
        this.kurucu = kurucu;
        this.uyeler.add(kurucu);
        this.yetkililer.add(kurucu);
        this.puan = 0;
    }

    public String getIsim() {
        return isim;
    }

    public void setIsim(String isim) {
        this.isim = isim;
        this.prefix = isim;
    }

    public String getPrefix() {
        return prefix;
    }

    public UUID getKurucu() {
        return kurucu;
    }

    public void setKurucu(UUID kurucu) {
        this.kurucu = kurucu;
    }

    public Set<UUID> getUyeler() {
        return uyeler;
    }

    public Set<UUID> getYetkililer() {
        return yetkililer;
    }

    public boolean yetkiliMi(UUID uuid) {
        return kurucu.equals(uuid) || yetkililer.contains(uuid);
    }

    public int getPuan() {
        return puan;
    }

    public void puanEkle(int miktar) {
        this.puan += miktar;
    }

    public void setPuan(int puan) {
        this.puan = puan;
    }
}
