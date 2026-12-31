package com.alessiodp.core.velocity.addons.internal;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.addons.internal.JsonHandler;
import com.alessiodp.core.common.utils.Color;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

public class VelocityJsonHandler extends JsonHandler {
	
	public VelocityJsonHandler(ADPPlugin plugin) {
		super(plugin);
	}
	
	@Override
	public boolean sendMessage(Object user, String jsonMessage) {
		boolean ret = false;
		Player player = (Player) user;
		try {
			player.sendMessage(GsonComponentSerializer.gson().deserialize(Color.translateAlternateColorCodes(jsonMessage)));
			ret = true;
		} catch (Exception ignored) {
		}
		return ret;
	}
}
