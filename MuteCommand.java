package com.veloriastudio.veloria;

import com.veloriastudio.veloria.commands.*;
import com.veloriastudio.veloria.listeners.ChatListener;
import com.veloriastudio.veloria.listeners.DeathListener;
import com.veloriastudio.veloria.listeners.EventPvpListener;
import com.veloriastudio.veloria.listeners.JoinListener;
import com.veloriastudio.veloria.managers.*;
import org.bukkit.plugin.java.JavaPlugin;

public class VeloriaPlugin extends JavaPlugin {

    private static VeloriaPlugin instance;

    private AutoMuteManager autoMuteManager;
    private ModerationManager moderationManager;
    private ClanManager clanManager;
    private EventManager eventManager;
    private ChatManager chatManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.moderationManager = new ModerationManager(this);
        this.autoMuteManager = new AutoMuteManager(this);
        this.clanManager = new ClanManager(this);
        this.eventManager = new EventManager(this);
        this.chatManager = new ChatManager(this);

        kayitKomutlar();
        kayitListener();

        getLogger().info("========================================");
        getLogger().info(" VELORIA STUDIO basariyla etkinlestirildi!");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
        if (clanManager != null) clanManager.kaydet();
        getLogger().info("VELORIA STUDIO devre disi birakildi.");
    }

    private void kayitKomutlar() {
        getCommand("otomute").setExecutor(new OtoMuteCommand(this));
        getCommand("klan").setExecutor(new ClanCommand(this));
        getCommand("etkinlik").setExecutor(new EtkinlikCommand(this));
        getCommand("odul").setExecutor(new OdulCommand(this));
        getCommand("mute").setExecutor(new MuteCommand(this));
        getCommand("unmute").setExecutor(new UnmuteCommand(this));
        getCommand("ban").setExecutor(new BanCommand(this));
        getCommand("unban").setExecutor(new UnbanCommand(this));
        getCommand("forceban").setExecutor(new ForcebanCommand(this));
        getCommand("unforceban").setExecutor(new UnforcebanCommand(this));
        getCommand("smallcaps").setExecutor(new SmallCapsCommand(this));
        getCommand("sohbet-rengi").setExecutor(new SohbetRengiCommand(this));
        getCommand("veloriagrup").setExecutor(new VeloriaGrupCommand(this));
        getCommand("duyuru").setExecutor(new DuyuruCommand(this));
        getCommand("renkkodlar").setExecutor(new RenkKodlarCommand(this));
    }

    private void kayitListener() {
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new EventPvpListener(this), this);
    }

    public String mesaj(String yol) {
        return getConfig().getString("mesajlar." + yol, "&cBir hata olustu.");
    }

    public String prefix() {
        return getConfig().getString("prefix", "&8[&dVeloria&8] &r");
    }

    public static VeloriaPlugin get() {
        return instance;
    }

    public AutoMuteManager getAutoMuteManager() {
        return autoMuteManager;
    }

    public ModerationManager getModerationManager() {
        return moderationManager;
    }

    public ClanManager getClanManager() {
        return clanManager;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public ChatManager getChatManager() {
        return chatManager;
    }
}
