package dev.hearthkit.home

import dev.hearthkit.Messages
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.TabExecutor
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin

/** Handles /sethome, /home, /delhome and /homes. */
class HomeCommands(
    private val plugin: Plugin,
    private val storage: HomeStorage,
) : TabExecutor {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        val player = sender as? Player
        if (player == null) {
            sender.sendMessage(Messages.error("Only players can use this command."))
            return true
        }

        when (command.name.lowercase()) {
            "sethome" -> setHome(player, args.firstOrNull())
            "home" -> teleportHome(player, args.firstOrNull())
            "delhome" -> deleteHome(player, args.firstOrNull())
            "homes" -> listHomes(player)
            else -> return false
        }
        return true
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>,
    ): List<String> {
        val player = sender as? Player ?: return emptyList()
        val name = command.name.lowercase()
        if (args.size != 1 || (name != "home" && name != "delhome")) return emptyList()

        val typed = args[0].lowercase()
        return storage.names(player.uniqueId).filter { it.startsWith(typed) }
    }

    private fun setHome(player: Player, rawName: String?) {
        val name = HomeRules.normalize(rawName) ?: return invalidName(player)

        val existing = storage.names(player.uniqueId).toSet()
        val limit = homeLimit(player)
        if (!HomeRules.canCreate(existing, name, limit)) {
            player.sendMessage(
                Messages.error("You already have <limit> homes. Remove one with /delhome first.", "limit" to "$limit"),
            )
            return
        }

        val replaced = name in existing
        storage.set(player.uniqueId, name, HomeLocation.of(player.location))
        val verb = if (replaced) "updated" else "set"
        player.sendMessage(Messages.info("Home <white><name></white> $verb.", "name" to name))
    }

    private fun teleportHome(player: Player, rawName: String?) {
        val name = HomeRules.normalize(rawName) ?: return invalidName(player)

        val home = storage.get(player.uniqueId, name)
        if (home == null) {
            val names = storage.names(player.uniqueId)
            if (names.isEmpty()) {
                player.sendMessage(Messages.error("You don't have any homes yet. Use /sethome first."))
            } else {
                player.sendMessage(
                    Messages.error(
                        "No home called <name>. Your homes: <list>",
                        "name" to name,
                        "list" to names.joinToString(", "),
                    ),
                )
            }
            return
        }

        val location = home.toLocation()
        if (location == null) {
            player.sendMessage(Messages.error("The world <world> is not loaded right now.", "world" to home.world))
            return
        }

        player.teleport(location)
        player.sendMessage(Messages.info("Welcome home to <white><name></white>.", "name" to name))
    }

    private fun deleteHome(player: Player, rawName: String?) {
        if (rawName == null) {
            player.sendMessage(Messages.error("Usage: /delhome \\<name>"))
            return
        }
        val name = HomeRules.normalize(rawName) ?: return invalidName(player)

        if (storage.remove(player.uniqueId, name)) {
            player.sendMessage(Messages.info("Home <white><name></white> deleted.", "name" to name))
        } else {
            player.sendMessage(Messages.error("No home called <name>.", "name" to name))
        }
    }

    private fun listHomes(player: Player) {
        val names = storage.names(player.uniqueId)
        if (names.isEmpty()) {
            player.sendMessage(Messages.info("You don't have any homes yet. Use /sethome to create one."))
            return
        }
        player.sendMessage(
            Messages.info(
                "Your homes (<count>/<limit>): <white><list></white>",
                "count" to "${names.size}",
                "limit" to limitLabel(player),
                "list" to names.joinToString(", "),
            ),
        )
    }

    private fun invalidName(player: Player) {
        player.sendMessage(
            Messages.error("Home names can use a-z, 0-9, _ and - (up to ${HomeRules.MAX_NAME_LENGTH} characters)."),
        )
    }

    private fun homeLimit(player: Player): Int =
        if (player.hasPermission(UNLIMITED_PERMISSION)) Int.MAX_VALUE
        else plugin.config.getInt("homes.max-per-player", 3).coerceAtLeast(1)

    private fun limitLabel(player: Player): String =
        homeLimit(player).let { if (it == Int.MAX_VALUE) "∞" else "$it" }

    private companion object {
        const val UNLIMITED_PERMISSION = "hearthkit.home.unlimited"
    }
}
