package com.alessiodp.core.bungeecord.user.redis;

import com.alessiodp.core.bungeecord.addons.external.BungeeRedisBungeeHandler;
import com.alessiodp.core.bungeecord.user.BungeeOfflineUser;
import com.alessiodp.core.common.ADPPlugin;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class BungeeRedisBungeeOfflineUser extends BungeeOfflineUser {
	
	public BungeeRedisBungeeOfflineUser(@NotNull ADPPlugin plugin, ProxiedPlayer player, UUID uuid) {
		super(plugin, player, uuid);
	}
	
	@Override
	public boolean isOnline() {
		if (player == null) {
			return BungeeRedisBungeeHandler.isPlayerOnline(uuid);
		}
		return super.isOnline();
	}
	
	@Override
	public @Nullable String getName() {
		if (player == null)
			return BungeeRedisBungeeHandler.getPlayerName(uuid);
		return super.getName();
	}
}
