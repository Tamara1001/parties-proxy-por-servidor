package com.alessiodp.core.bungeecord.user;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.user.OfflineUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@AllArgsConstructor
public class BungeeOfflineUser implements OfflineUser {
	@Getter private final ADPPlugin plugin;
	@Nullable protected final ProxiedPlayer player;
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
	public @Nullable String getName() {
		return player != null ? player.getName() : "";
	}
}