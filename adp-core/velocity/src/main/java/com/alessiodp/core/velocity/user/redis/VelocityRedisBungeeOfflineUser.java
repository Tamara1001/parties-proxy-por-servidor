package com.alessiodp.core.velocity.user.redis;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.velocity.addons.external.VelocityRedisBungeeHandler;
import com.alessiodp.core.velocity.user.VelocityOfflineUser;
import com.velocitypowered.api.proxy.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class VelocityRedisBungeeOfflineUser extends VelocityOfflineUser {
	
	public VelocityRedisBungeeOfflineUser(@NotNull ADPPlugin plugin, Player player, UUID uuid) {
		super(plugin, player, uuid);
	}
	
	@Override
	public boolean isOnline() {
		if (player == null) {
			return VelocityRedisBungeeHandler.isPlayerOnline(uuid);
		}
		return super.isOnline();
	}
	
	@Override
	public @Nullable String getName() {
		if (player == null)
			return VelocityRedisBungeeHandler.getPlayerName(uuid);
		return super.getName();
	}
}
