package dev.hearthkit.home

import org.bukkit.configuration.file.YamlConfiguration
import java.io.File
import java.util.UUID

/**
 * Keeps every player's homes in memory and persists them to a YAML file:
 *
 * ```yaml
 * <player-uuid>:
 *   home:
 *     world: world
 *     x: 12.5
 *     ...
 * ```
 */
class HomeStorage(private val file: File) {

    private val homes = mutableMapOf<UUID, MutableMap<String, HomeLocation>>()

    fun names(owner: UUID): List<String> = homes[owner]?.keys?.sorted().orEmpty()

    fun get(owner: UUID, name: String): HomeLocation? = homes[owner]?.get(name)

    fun totalHomes(): Int = homes.values.sumOf { it.size }

    fun set(owner: UUID, name: String, home: HomeLocation) {
        homes.getOrPut(owner) { mutableMapOf() }[name] = home
        save()
    }

    fun remove(owner: UUID, name: String): Boolean {
        val playerHomes = homes[owner] ?: return false
        if (playerHomes.remove(name) == null) return false
        if (playerHomes.isEmpty()) homes.remove(owner)
        save()
        return true
    }

    fun load() {
        homes.clear()
        if (!file.exists()) return

        val yaml = YamlConfiguration.loadConfiguration(file)
        for (ownerKey in yaml.getKeys(false)) {
            val owner = runCatching { UUID.fromString(ownerKey) }.getOrNull() ?: continue
            val section = yaml.getConfigurationSection(ownerKey) ?: continue

            val playerHomes = mutableMapOf<String, HomeLocation>()
            for (name in section.getKeys(false)) {
                val home = section.getConfigurationSection(name) ?: continue
                val world = home.getString("world") ?: continue
                playerHomes[name] = HomeLocation(
                    world = world,
                    x = home.getDouble("x"),
                    y = home.getDouble("y"),
                    z = home.getDouble("z"),
                    yaw = home.getDouble("yaw").toFloat(),
                    pitch = home.getDouble("pitch").toFloat(),
                )
            }
            if (playerHomes.isNotEmpty()) homes[owner] = playerHomes
        }
    }

    fun save() {
        val yaml = YamlConfiguration()
        for ((owner, playerHomes) in homes) {
            for ((name, home) in playerHomes) {
                val path = "$owner.$name"
                yaml.set("$path.world", home.world)
                yaml.set("$path.x", home.x)
                yaml.set("$path.y", home.y)
                yaml.set("$path.z", home.z)
                yaml.set("$path.yaw", home.yaw.toDouble())
                yaml.set("$path.pitch", home.pitch.toDouble())
            }
        }
        file.parentFile?.mkdirs()
        yaml.save(file)
    }
}
