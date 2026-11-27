package dev.hearthkit

import dev.hearthkit.death.DeathLocationListener
import dev.hearthkit.home.HomeCommands
import dev.hearthkit.home.HomeStorage
import dev.hearthkit.replant.AutoReplantListener
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

class HearthKit : JavaPlugin() {

    private lateinit var homes: HomeStorage

    override fun onEnable() {
        saveDefaultConfig()

        homes = HomeStorage(File(dataFolder, "homes.yml")).also { it.load() }
        registerHomeCommands()

        if (config.getBoolean("auto-replant.enabled", true)) {
            server.pluginManager.registerEvents(AutoReplantListener(), this)
        }
        if (config.getBoolean("death-location.enabled", true)) {
            server.pluginManager.registerEvents(DeathLocationListener(), this)
        }

        logger.info("HearthKit enabled — ${homes.totalHomes()} homes loaded.")
    }

    override fun onDisable() {
        if (::homes.isInitialized) homes.save()
    }

    private fun registerHomeCommands() {
        val executor = HomeCommands(this, homes)
        for (name in listOf("sethome", "home", "delhome", "homes")) {
            val command = getCommand(name) ?: error("Command /$name is missing from plugin.yml")
            command.setExecutor(executor)
            command.tabCompleter = executor
        }
    }
}
