package com.alessiodp.core.velocity.commands.utils;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.commands.utils.ADPMainCommand;
import com.alessiodp.core.velocity.user.VelocityUser;
import com.velocitypowered.api.command.SimpleCommand;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Comando de Parties 3.2.18 en el proxy (modificado el 30/12/2026).
 * Original: Parties, de AlessioDP, https://github.com/AlessioDP/Parties. El archivo original es de ADP-Core (MIT, ver adp-core/LICENSE); la versión modificada se entrega bajo AGPL-3.0.
 * El original se declara disponible para todo el mundo en todos los servidores, así que tapaba el
 * /party propio de cada servidor. Con el permiso, donde no se tiene Velocity deja
 * pasar el comando al servidor.
 */
public class VelocityCommandImpl implements SimpleCommand {

    private static final String PERMISO = "parties.user.help";

    private final ADPPlugin plugin;
    private ADPMainCommand mainCommand;

    public VelocityCommandImpl(ADPPlugin plugin, ADPMainCommand mainCommand) {
        this.plugin = plugin;
        this.mainCommand = mainCommand;
    }

    @Override
    public void execute(Invocation invocation) {
        mainCommand.onCommand(new VelocityUser(plugin, invocation.source()), invocation.alias(), invocation.arguments());
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        return mainCommand.onTabComplete(new VelocityUser(plugin, invocation.source()), invocation.arguments());
    }

    @Override
    public CompletableFuture<List<String>> suggestAsync(Invocation invocation) {
        return CompletableFuture.completedFuture(suggest(invocation));
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission(PERMISO);
    }

    public void setMainCommand(ADPMainCommand mainCommand) {
        this.mainCommand = mainCommand;
    }

    public ADPMainCommand getMainCommand() {
        return mainCommand;
    }
}
