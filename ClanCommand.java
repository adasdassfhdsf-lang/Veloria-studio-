package com.veloriastudio.veloria.data;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

public class EventData {

    private String isim;
    private String tur; // ornek: "maden"
    private Location konum;
    private ItemStack odul;
    private boolean aktif;

    public EventData(String isim, String tur) {
        this.isim = isim;
        this.tur = tur;
        this.aktif = false;
    }

    public String getIsim() {
        return isim;
    }

    public void setIsim(String isim) {
        this.isim = isim;
    }

    public String getTur() {
        return tur;
    }

    public void setTur(String tur) {
        this.tur = tur;
    }

    public Location getKonum() {
        return konum;
    }

    public void setKonum(Location konum) {
        this.konum = konum;
    }

    public ItemStack getOdul() {
        return odul;
    }

    public void setOdul(ItemStack odul) {
        this.odul = odul;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
