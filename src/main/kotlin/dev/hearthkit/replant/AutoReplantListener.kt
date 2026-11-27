package dev.hearthkit.replant

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.block.data.Ageable
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot

/**
 * Right-click a fully grown crop to harvest it in place: the drops fall on the ground
 * (minus one seed) and the crop is reset to age 0. Sneaking skips the feature.
 */
class AutoReplantListener : Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onRightClickCrop(event: PlayerInteractEvent) {
        if (event.action != Action.RIGHT_CLICK_BLOCK || event.hand != EquipmentSlot.HAND) return

        val player = event.player
        if (player.isSneaking || !player.hasPermission("hearthkit.replant")) return

        val block = event.clickedBlock ?: return
        val seed = SEEDS[block.type] ?: return
        val crop = block.blockData as? Ageable ?: return
        if (crop.age < crop.maximumAge) return

        val drops = block.getDrops(player.inventory.itemInMainHand, player).map { it.clone() }
        val seedStack = drops.firstOrNull { it.type == seed } ?: return

        // Give protection plugins (claims, regions, ...) a chance to block the harvest.
        val breakCheck = BlockBreakEvent(block, player)
        Bukkit.getPluginManager().callEvent(breakCheck)
        if (breakCheck.isCancelled) return

        event.setUseInteractedBlock(Event.Result.DENY)
        event.setUseItemInHand(Event.Result.DENY)

        seedStack.amount -= 1 // this one goes back into the ground
        val dropAt = block.location.toCenterLocation()
        drops.filter { it.amount > 0 }.forEach { block.world.dropItemNaturally(dropAt, it) }

        crop.age = 0
        block.blockData = crop

        val sound = if (block.type == Material.NETHER_WART) Sound.BLOCK_NETHER_WART_BREAK else Sound.BLOCK_CROP_BREAK
        block.world.playSound(dropAt, sound, 1f, 1f)
        player.swingMainHand()
    }

    private companion object {
        /** Crop block -> the item that replants it. */
        val SEEDS = mapOf(
            Material.WHEAT to Material.WHEAT_SEEDS,
            Material.CARROTS to Material.CARROT,
            Material.POTATOES to Material.POTATO,
            Material.BEETROOTS to Material.BEETROOT_SEEDS,
            Material.NETHER_WART to Material.NETHER_WART,
        )
    }
}
