package com.alessiodp.parties.velocity.listeners;

import com.alessiodp.parties.api.events.velocity.unique.VelocityPartiesPartyFollowEvent;
import com.alessiodp.parties.api.interfaces.PartyPlayer;
import com.alessiodp.parties.common.configuration.data.ConfigMain;
import com.alessiodp.parties.common.parties.objects.PartyImpl;
import com.alessiodp.parties.common.players.objects.PartyPlayerImpl;
import com.alessiodp.core.velocity.user.VelocityUser;
import com.alessiodp.parties.velocity.VelocityPartiesPlugin;
import com.alessiodp.parties.velocity.bootstrap.VelocityPartiesBootstrap;
import com.alessiodp.parties.velocity.configuration.data.VelocityConfigMain;
import com.alessiodp.parties.velocity.configuration.data.VelocityMessages;
import com.alessiodp.parties.velocity.events.VelocityEventManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * «Seguir a quien lidera» de Parties 3.2.18 en el proxy (modificado el 30 y 31/12/2026).
 * Original: Parties, de AlessioDP, https://github.com/AlessioDP/Parties. Licencia de este archivo: AGPL-3.0, como el original.
 * El original mira sólo el servidor de destino y se lleva a todo el grupo, esté donde esté: sacaría
 * a alguien de otro juego en plena pelea. Acá se mueve sólo a quien tiene parties.user.follow en el
 * servidor donde está.
 * Además deja pasar /party y /p al servidor donde no se tiene parties.user.help. Con hasPermission del comando no alcanza:
 * Velocity sólo deja pasar el comando sin argumentos, y con argumentos responde «Incorrect argument for command».
 */
public class VelocityFollowListener {

    private static final String PERMISO = "parties.user.follow";
    private static final String PERMISO_COMANDO = "parties.user.help";

    private final VelocityPartiesPlugin plugin;

    public VelocityFollowListener(VelocityPartiesPlugin plugin) {
        this.plugin = plugin;
    }

    @Subscribe
    public void onConnected(ServerConnectedEvent event) {
        if (!VelocityConfigMain.ADDITIONAL_FOLLOW_ENABLE) return;
        plugin.getScheduler().scheduleAsyncLater(() -> seguir(event), ConfigMain.ADDITIONAL_FOLLOW_DELAY, TimeUnit.MILLISECONDS);
    }

    @Subscribe
    public void onCommand(CommandExecuteEvent event) {
        if (!(event.getCommandSource() instanceof Player) || !event.getResult().isAllowed()) return;
        String nombre = event.getCommand().trim().split(" ", 2)[0];
        boolean esDelGrupo = es(nombre, ConfigMain.COMMANDS_MAIN_PARTY_COMMAND, ConfigMain.COMMANDS_MAIN_PARTY_ALIASES)
                || es(nombre, ConfigMain.COMMANDS_MAIN_P_COMMAND, ConfigMain.COMMANDS_MAIN_P_ALIASES);
        if (esDelGrupo && !event.getCommandSource().hasPermission(PERMISO_COMANDO)) event.setResult(CommandExecuteEvent.CommandResult.forwardToServer());
    }

    private static boolean es(String nombre, String comando, List<String> alias) {
        return nombre.equalsIgnoreCase(comando) || alias.stream().anyMatch(nombre::equalsIgnoreCase);
    }

    private void seguir(ServerConnectedEvent event) {
        RegisteredServer server = event.getServer();
        if (!allowedServer(server.getServerInfo().getName())) return;
        PartyPlayerImpl lider = plugin.getPlayerManager().getPlayer(event.getPlayer().getUniqueId());
        PartyImpl party = plugin.getPartyManager().getParty(lider.getPartyId());
        if (party == null || !party.isFollowEnabled() || party.getLeader() == null
                || !party.getLeader().equals(lider.getPlayerUUID())) return;

        VelocityPartiesPartyFollowEvent aviso = ((VelocityEventManager) plugin.getEventManager()).preparePartyFollowEvent(party, server);
        plugin.getEventManager().callEvent(aviso);
        if (!aviso.isCancelled()) sendMembers(party, lider, server);
    }

    private void sendMembers(PartyImpl party, PartyPlayerImpl lider, RegisteredServer server) {
        String destino = server.getServerInfo().getName();
        for (PartyPlayer miembro : party.getOnlineMembers(true)) {
            VelocityUser user = (VelocityUser) plugin.getPlayer(miembro.getPlayerUUID());
            if (user == null || user.getUUID().equals(lider.getPlayerUUID())
                    || destino.equals(user.getServerName()) || !user.hasPermission(PERMISO)) continue;
            Player player = ((VelocityPartiesBootstrap) plugin.getBootstrap()).getServer().getPlayer(user.getUUID()).orElse(null);
            if (player == null) continue;

            user.sendMessage(plugin.getMessageUtils().convertPlaceholders(
                    VelocityMessages.OTHER_FOLLOW_SERVER.replace("%server%", destino), lider, party), true);
            player.createConnectionRequest(server).connect();

            if (VelocityConfigMain.ADDITIONAL_FOLLOW_PERFORMCMD_ENABLE) {
                plugin.getScheduler().scheduleAsyncLater(() -> {
                    for (String comando : VelocityConfigMain.ADDITIONAL_FOLLOW_PERFORMCMD_COMMANDS) {
                        user.chat(plugin.getMessageUtils().convertPlaceholders(comando, (PartyPlayerImpl) miembro, party));
                    }
                }, VelocityConfigMain.ADDITIONAL_FOLLOW_PERFORMCMD_DELAY, TimeUnit.MILLISECONDS);
            }
        }
    }

    private boolean allowedServer(String nombre) {
        if (VelocityConfigMain.ADDITIONAL_FOLLOW_BLOCKEDSERVERS.contains(nombre)) return false;
        for (String regex : VelocityConfigMain.ADDITIONAL_FOLLOW_BLOCKEDSERVERS) {
            try {
                if (nombre.matches(regex)) return false;
            } catch (Exception e) {
                plugin.getLoggerManager().logError("Wrong regex pattern for allowed servers of follow-server feature", e);
            }
        }
        return true;
    }
}
