package com.veloriastudio.veloria.listeners;

import com.veloriastudio.veloria.VeloriaPlugin;
import com.veloriastudio.veloria.data.ClanData;
import com.veloriastudio.veloria.util.ColorUtil;
import com.veloriastudio.veloria.util.SmallCaps;
import com.veloriastudio.veloria.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerChatTabCompleteEvent;

public class ChatListener implements Listener {

    private final VeloriaPlugin plugin;

    public ChatListener(VeloriaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(AsyncPlayerChatEvent event) {
        Player p = event.getPlayer();

        // 1) Mute kontrolu
        if (plugin.getModerationManager().isMuted(p.getUniqueId())) {
            event.setCancelled(true);
            long bitis = plugin.getModerationManager().getMuteBitis(p.getUniqueId());
            String sure = bitis < 0 ? "Kalıcı" : TimeUtil.okunabilir(bitis - System.currentTimeMillis());
            p.sendMessage(ColorUtil.renklendir(
                    "&cSusturulmuş durumdasın, mesaj gönderemezsin. &7Sebep: &f" +
                            plugin.getModerationManager().getMuteSebep(p.getUniqueId()) +
                            " &7Kalan süre: &f" + sure));
            return;
        }

        // 2) Oto-mute kufur kontrolu
        if (plugin.getAutoMuteManager().kufurIcerirMi(event.getMessage())) {
            plugin.getModerationManager().muteMs(p.getUniqueId(),
                    plugin.getAutoMuteManager().getSureMs(), "Otomatik: Küfürlü konuşma");
            event.setCancelled(true);
            p.sendMessage(ColorUtil.renklendir(plugin.getAutoMuteManager().getUyariMesaji()));
            return;
        }

        // 3) Tab ile susturulmus oyuncu etiketleme uyarisi
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.equals(p)) continue;
            if (event.getMessage().toLowerCase().contains(online.getName().toLowerCase())
                    && plugin.getModerationManager().isMuted(online.getUniqueId())) {
                p.sendMessage(ColorUtil.renklendir("&7(" + online.getName() + " &7şu anda susturulmuş durumda.)"));
            }
        }

        // 4) Renk / format belirleme
        String mesajRengi = renkBelirle(p);
        String isimRengi = "&f";

        ClanData klan = plugin.getClanManager().getOyuncununKlani(p.getUniqueId());
        String klanEtiketi = klan != null ? "&8[&d" + klan.getPrefix() + "&8] " : "";

        // Op ise mesaj icindeki & renk kodlarini kullanabilir, degilse & karakteri duz metin olarak kalir
        String mesaj = event.getMessage();
        boolean opRenkSerbest = p.isOp() || p.hasPermission("veloria.admin");
        if (!opRenkSerbest) {
            mesaj = mesaj.replace('&', '∗'); // renk kodu enjekte edilemesin diye & karakteri notrlenir
        }

        String hamFormat = klanEtiketi + isimRengi + p.getName() + "&7: " + mesajRengi + mesaj;

        String renkli = ColorUtil.renklendir(hamFormat);

        if (plugin.getChatManager().isSmallCapsAktif()) {
            renkli = SmallCaps.convert(renkli);
        }

        event.setCancelled(true);
        final String sonMesaj = renkli;
        Bukkit.getScheduler().runTask(plugin, () -> Bukkit.broadcastMessage(sonMesaj));
    }

    private String renkBelirle(Player p) {
        // Oplar icin kisisel renk varsa o kullanilir
        if (p.isOp() || p.hasPermission("veloria.admin")) {
            String kisisel = plugin.getChatManager().getKisiselRenk(p.getUniqueId());
            if (kisisel != null) return kisisel;
            return "&f";
        }
        String grup = plugin.getChatManager().getOyuncuGrubu(p.getUniqueId());
        String renk = plugin.getChatManager().getGrupRengi(grup);
        return renk != null ? renk : "&f";
    }

    @EventHandler
    public void onTabComplete(PlayerChatTabCompleteEvent event) {
        // Tab ile bir oyuncu adi tamamlanmaya calisiliyorsa ve o oyuncu susturulmussa uyar
        for (String tamamlanan : event.getTabCompletions()) {
            Player hedef = Bukkit.getPlayerExact(tamamlanan);
            if (hedef != null && plugin.getModerationManager().isMuted(hedef.getUniqueId())) {
                event.getPlayer().sendMessage(ColorUtil.renklendir(
                        "&7(" + hedef.getName() + " &7şu anda susturulmuş durumda.)"));
            }
        }
    }
}
