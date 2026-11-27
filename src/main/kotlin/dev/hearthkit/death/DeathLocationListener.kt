package dev.hearthkit.death

import dev.hearthkit.Messages
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerRespawnEvent

/**
 * Tells players where they died once they respawn (the death screen hides chat),
 * with a click-to-copy button for the coordinates.
 */
class DeathLocationListener : Listener {

    @EventHandler
    fun onRespawn(event: PlayerRespawnEvent) {
        val player = event.player
        if (!player.hasPermission("hearthkit.deathlocation")) return

        val death = player.lastDeathLocation ?: return
        val coords = "${death.blockX} ${death.blockY} ${death.blockZ}"
        val world = death.world?.name ?: "unknown world"

        // coords only contains digits, spaces and '-', so it is safe to inline into the click tag.
        player.sendMessage(
            Messages.info(
                "You died at <white><coords></white> in <white><world></white>. " +
                    "<click:copy_to_clipboard:'$coords'><hover:show_text:'Click to copy'><aqua>[copy]</aqua></hover></click>",
                "coords" to coords,
                "world" to world,
            ),
        )
    }
}
