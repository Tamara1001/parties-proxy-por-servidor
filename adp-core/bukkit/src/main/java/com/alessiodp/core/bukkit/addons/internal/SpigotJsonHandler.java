package com.alessiodp.core.bukkit.addons.internal;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.addons.internal.JsonHandler;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.utils.Color;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.entity.Player;

/**
 * Spigot handler for JSON handling
 * Better this than Bukkit due to not using reflections.
 */
public class SpigotJsonHandler extends JsonHandler {
	
	public SpigotJsonHandler(ADPPlugin plugin) {
		super(plugin);
	}
	
	@Override
	public boolean sendMessage(Object user, String jsonMessage) {
		boolean ret = false;
		Player player = (Player) user;
		if (player != null) {
			try {
				player.spigot().sendMessage(ComponentSerializer.parse(Color.translateAlternateColorCodes(jsonMessage)));
				ret = true;
			} catch (Exception ex) {
				plugin.getLoggerManager().logError(Constants.DEBUG_JSON_SEND_FAILED, ex);
			}
		}
		return ret;
	}
}
