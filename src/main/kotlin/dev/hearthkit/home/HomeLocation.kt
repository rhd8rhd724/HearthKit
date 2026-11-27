package dev.hearthkit.home

import org.bukkit.Bukkit
import org.bukkit.Location

/**
 * A saved home. The world is stored by name rather than as a live [org.bukkit.World],
 * so homes in worlds that are not loaded yet survive a restart instead of failing to load.
 */
data class HomeLocation(
    val world: String,
    val x: Double,
    val y: Double,
    val z: Double,
    val yaw: Float,
    val pitch: Float,
) {
    fun toLocation(): Location? =
        Bukkit.getWorld(world)?.let { Location(it, x, y, z, yaw, pitch) }

    companion object {
        fun of(location: Location): HomeLocation = HomeLocation(
            world = requireNotNull(location.world) { "Location has no world" }.name,
            x = location.x,
            y = location.y,
            z = location.z,
            yaw = location.yaw,
            pitch = location.pitch,
        )
    }
}
