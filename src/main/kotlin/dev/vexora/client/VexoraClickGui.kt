package dev.vexora.client

import net.minecraft.client.gui.Click
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.text.Text

class VexoraClickGui : Screen(Text.literal(" ")) {
    private enum class Tab { MODULES, CONFIGS, THEME }
    private var tab = Tab.MODULES
    private var accentIndex = 0
    private val accents = intArrayOf(0xFF9B7BFF.toInt(), 0xFF70C7FF.toInt(), 0xFF71D6B0.toInt(), 0xFFFF9C80.toInt())
    private val bg = 0xF20B0C12.toInt()
    private val panel = 0xFF151722.toInt()
    private val card = 0xFF1B1E2B.toInt()
    private val cardHover = 0xFF25293A.toInt()
    private val white = 0xFFF0F1FA.toInt()
    private val muted = 0xFF85899D.toInt()
    private var left = 0
    private var top = 0
    private var panelWidth = 0
    private var panelHeight = 0
    private var mouseXNow = 0
    private var mouseYNow = 0

    private data class ModuleCard(val name: String, val description: String, val status: String)
    private val modules = listOf(
        ModuleCard("Auto Sprint", "Automatically sprint while moving forward.", "PLAYER"),
        ModuleCard("Fullbright", "Raises gamma while enabled. Restores your setting when disabled.", "RENDER")
    )

    private fun accent() = accents[accentIndex]

    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        mouseXNow = mouseX
        mouseYNow = mouseY
        renderBackground(context, mouseX, mouseY, delta)

        panelWidth = minOf(760, width - 36)
        panelHeight = minOf(430, height - 36)
        left = (width - panelWidth) / 2
        top = (height - panelHeight) / 2

        context.fill(left, top, left + panelWidth, top + panelHeight, bg)
        context.fill(left, top, left + panelWidth, top + 2, accent())
        context.fill(left + 18, top + 18, left + 36, top + 36, accent())
        context.drawText(textRenderer, "V", left + 23, top + 23, 0xFF0B0C12.toInt(), true)
        context.drawText(textRenderer, "MIDNIGHT", left + 45, top + 18, white, true)
        context.drawText(textRenderer, "CLIENT MODIFICATION", left + 45, top + 31, muted, false)
        context.drawText(textRenderer, "1.21.11", left + panelWidth - 68, top + 24, muted, false)
        context.fill(left + 18, top + 54, left + panelWidth - 18, top + 55, 0xFF303342.toInt())

        val tabs = listOf("MODULES", "CONFIGS", "THEME")
        var tx = left + 20
        tabs.forEachIndexed { index, label ->
            val selected = index == tab.ordinal
            val tw = textRenderer.getWidth(label)
            if (selected) {
                context.fill(tx - 8, top + 65, tx + tw + 8, top + 91, 0xFF222536.toInt())
                context.fill(tx - 8, top + 89, tx + tw + 8, top + 91, accent())
            }
            context.drawText(textRenderer, label, tx, top + 74, if (selected) white else muted, selected)
            tx += tw + 34
        }

        when (tab) {
            Tab.MODULES -> drawModules(context)
            Tab.CONFIGS -> drawConfigs(context)
            Tab.THEME -> drawThemes(context)
        }
        context.drawText(textRenderer, "RIGHT SHIFT  ·  CLOSE", left + panelWidth - 142, top + panelHeight - 22, muted, false)
        super.render(context, mouseX, mouseY, delta)
    }

    private fun drawModules(context: DrawContext) {
        context.drawText(textRenderer, "YOUR MODULES", left + 22, top + 111, white, true)
        context.drawText(textRenderer, "Only implemented features are listed here.", left + 22, top + 126, muted, false)

        val gap = 12
        val cardWidth = (panelWidth - 56 - gap) / 2
        modules.forEachIndexed { index, module ->
            val x = left + 22 + index * (cardWidth + gap)
            val y = top + 153
            val enabled = VexoraModules.enabled[module.name] == true
            val hovered = mouseXNow in x..(x + cardWidth) && mouseYNow in y..(y + 112)
            context.fill(x, y, x + cardWidth, y + 112, if (hovered) cardHover else card)
            context.fill(x, y, x + 2, y + 112, if (enabled) accent() else 0xFF343747.toInt())
            context.drawText(textRenderer, module.status, x + 14, y + 13, accent(), true)
            context.drawText(textRenderer, module.name, x + 14, y + 34, white, true)
            context.drawText(textRenderer, module.description, x + 14, y + 52, muted, false)

            val sx = x + cardWidth - 48
            val sy = y + 13
            context.fill(sx, sy, sx + 34, sy + 18, if (enabled) accent() else 0xFF373B4B.toInt())
            context.fill(sx + if (enabled) 19 else 2, sy + 2, sx + if (enabled) 32 else 15, sy + 16, 0xFFFFFFFF.toInt())
            context.drawText(textRenderer, if (enabled) "ON" else "OFF", x + 14, y + 86, if (enabled) accent() else muted, true)
        }

        context.fill(left + 22, top + 283, left + panelWidth - 22, top + 284, 0xFF303342.toInt())
        context.drawText(textRenderer, "MORE MODULES", left + 22, top + 301, white, true)
        context.drawText(textRenderer, "Additional features will appear here when implemented.", left + 22, top + 319, muted, false)
    }

    private fun drawConfigs(context: DrawContext) {
        context.drawText(textRenderer, "CONFIGURATION", left + 22, top + 115, white, true)
        context.drawText(textRenderer, "Quick local profile controls", left + 22, top + 132, muted, false)
        drawActionCard(context, left + 22, top + 163, "DEFAULT", "Reset module switches to OFF", "RESET")
    }

    private fun drawThemes(context: DrawContext) {
        context.drawText(textRenderer, "ACCENT COLOR", left + 22, top + 115, white, true)
        context.drawText(textRenderer, "Choose the highlight color for the interface.", left + 22, top + 132, muted, false)
        val names = listOf("VIOLET", "ICE", "MINT", "CORAL")
        names.forEachIndexed { index, name ->
            val x = left + 22 + index * 116
            val y = top + 164
            context.fill(x, y, x + 100, y + 66, card)
            context.fill(x + 12, y + 12, x + 34, y + 34, accents[index])
            context.drawText(textRenderer, name, x + 12, y + 45, if (accentIndex == index) white else muted, true)
            if (accentIndex == index) context.fill(x, y + 63, x + 100, y + 66, accents[index])
        }
    }

    private fun drawActionCard(context: DrawContext, x: Int, y: Int, title: String, description: String, action: String) {
        context.fill(x, y, left + panelWidth - 22, y + 70, card)
        context.drawText(textRenderer, title, x + 14, y + 14, white, true)
        context.drawText(textRenderer, description, x + 14, y + 34, muted, false)
        context.drawText(textRenderer, action, left + panelWidth - 70, y + 27, accent(), true)
    }

    override fun mouseClicked(click: Click, doubled: Boolean): Boolean {
        val x = click.x().toInt()
        val y = click.y().toInt()
        if (click.button() != 0) return super.mouseClicked(click, doubled)

        val tabY = top + 65..top + 92
        if (y in tabY) {
            var tx = left + 20
            val tabs = listOf("MODULES", "CONFIGS", "THEME")
            tabs.forEachIndexed { index, label ->
                val tw = textRenderer.getWidth(label)
                if (x in (tx - 8)..(tx + tw + 8)) {
                    tab = Tab.values()[index]
                    return true
                }
                tx += tw + 34
            }
        }

        if (tab == Tab.MODULES) {
            val gap = 12
            val cardWidth = (panelWidth - 56 - gap) / 2
            modules.forEachIndexed { index, module ->
                val cx = left + 22 + index * (cardWidth + gap)
                val cy = top + 153
                if (x in cx..(cx + cardWidth) && y in cy..(cy + 112)) {
                    VexoraModules.enabled[module.name] = !(VexoraModules.enabled[module.name] ?: false)
                    return true
                }
            }
        } else if (tab == Tab.CONFIGS && x in (left + 22)..(left + panelWidth - 22) && y in (top + 163)..(top + 233)) {
            VexoraModules.enabled.keys.forEach { VexoraModules.enabled[it] = false }
            return true
        } else if (tab == Tab.THEME) {
            for (index in 0..3) {
                val cx = left + 22 + index * 116
                if (x in cx..(cx + 100) && y in (top + 164)..(top + 230)) {
                    accentIndex = index
                    return true
                }
            }
        }
        return super.mouseClicked(click, doubled)
    }

    override fun shouldPause(): Boolean = false
}
