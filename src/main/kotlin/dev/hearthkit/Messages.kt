package dev.hearthkit

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver

/**
 * Small wrapper around MiniMessage so every message shares the same prefix and colours.
 * Values passed as placeholders are inserted unparsed, so player input can't inject tags.
 */
object Messages {
    private val miniMessage = MiniMessage.miniMessage()
    private const val PREFIX = "<dark_aqua>[HearthKit]</dark_aqua> "

    fun info(template: String, vararg values: Pair<String, String>): Component =
        render("$PREFIX<gray>$template", values)

    fun error(template: String, vararg values: Pair<String, String>): Component =
        render("$PREFIX<red>$template", values)

    private fun render(template: String, values: Array<out Pair<String, String>>): Component {
        val resolvers = values.map { (key, value) -> Placeholder.unparsed(key, value) }
        return miniMessage.deserialize(template, TagResolver.resolver(resolvers))
    }
}
