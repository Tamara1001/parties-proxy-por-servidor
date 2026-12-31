package com.alessiodp.core.velocity.user;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.user.OfflineUser;
import com.velocitypowered.api.proxy.Player;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@AllArgsConstructor
public class VelocityOfflineUser implements OfflineUser {
	@Getter protected final ADPPlugin plugin;
	@Nullable protected final Player player;
	@NotNull protected final UUID uuid;
	
	@Override
	public UUID getUUID() {
		return uuid;
	}
	
	@Override
	public boolean isOperator() {
		return false;
	}
	
	@Override
	public boolean isOnline() {
		return player != null;
	}
	
	@Override
	public boolean isBanned() {
		return false;
	}
	
	@Override
	public String getName() {
		return player != null ? player.getUsername() : "";
	}
}