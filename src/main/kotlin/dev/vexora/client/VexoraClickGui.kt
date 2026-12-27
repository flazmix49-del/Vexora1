package dev.vexora.client

import net.minecraft.client.gui.Click
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.text.Text

class VexoraClickGui : Screen(Text.literal("VEXORA")) {
    private data class Module(val name: String, val description: String, var enabled: Boolean = false, var expanded: Boolean = false)
    private data class Category(val name: String, val modules: List<Module>)

    private val categories = listOf(
        Category("COMBAT", listOf(Module("Target HUD", "Target information"), Module("Hit Color", "Hit feedback"), Module("Crosshair", "Crosshair options"))),
        Category("MOVEMENT", listOf(Module("Sprint Status", "Sprint indicator"), Module("Motion HUD", "Movement information"), Module("Keystrokes", "Key display"))),
        Category("RENDER", listOf(Module("Entity Highlight", "Visual entity highlighting"), Module("Fullbright", "Brightness option"), Module("World Time", "Time display"), Module("Particles", "Particle options"))),
        Category("PLAYER", listOf(Module("Coordinates", "Position display"), Module("FPS", "Frame-rate display"), Module("Armor HUD", "Armor status"))),
        Category("WORLD", listOf(Module("Block Info", "Block information"), Module("Direction", "Direction display"), Module("Weather HUD", "Weather information"))),
        Category("MISC", listOf(Module("Notifications", "Client notifications"), Module("Session Info", "Session statistics"), Module("Interface", "Interface options")))
    )

    private var selectedTab = "MODULES"
    private val accent = 0xFF9270FF.toInt()
    private val background = 0xF5101018.toInt()
    private val panel = 0xFF191923.toInt()
    private val rowColor = 0xFF242431.toInt()
    private val textColor = 0xFFEAE7F5.toInt()
    private val muted = 0xFF858294.toInt()
    private var px = 0
    private var py = 0
    private var pw = 0
    private var ph = 0

    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context, mouseX, mouseY, delta)
        pw = minOf(850, width - 24)
        ph = minOf(470, height - 24)
        px = (width - pw) / 2
        py = (height - ph) / 2

        context.fill(px, py, px + pw, py + ph, background)
        context.fill(px, py, px + pw, py + 2, accent)
        context.drawText(textRenderer, "VEXORA", px + 18, py + 13, textColor, false)
        context.drawText(textRenderer, "MIDNIGHT  /  CLIENT INTERFACE", px + 18, py + 29, muted, false)
        context.drawText(textRenderer, "1.21.11  •  FABRIC", px + pw - 112, py + 20, muted, false)
        context.fill(px + 14, py + 48, px + pw - 14, py + 49, 0xFF343340.toInt())

        val tabs = listOf("MODULES", "CONFIGS", "THEMES")
        var tx = px + 18
        tabs.forEach { tab ->
            val selected = selectedTab == tab
            context.drawText(textRenderer, tab, tx, py + 59, if (selected) accent else muted, false)
            if (selected) context.fill(tx, py + 73, tx + textRenderer.getWidth(tab), py + 75, accent)
            tx += textRenderer.getWidth(tab) + 28
        }

        if (selectedTab == "MODULES") drawModules(context)
        else {
            val label = if (selectedTab == "CONFIGS") "CONFIGURATION PROFILES" else "MIDNIGHT THEME"
            context.drawText(textRenderer, label, px + 20, py + 104, textColor, false)
            context.drawText(textRenderer, if (selectedTab == "CONFIGS") "Default profile" else "Violet accent  /  Dark panels", px + 20, py + 124, muted, false)
        }
        super.render(context, mouseX, mouseY, delta)
    }

    private fun drawModules(context: DrawContext) {
        val gap = 9
        val contentX = px + 15
        val contentY = py + 88
        val columnWidth = (pw - 30 - gap * 2) / 3

        categories.forEachIndexed { index, category ->
            val col = index % 3
            val row = index / 3
            val x = contentX + col * (columnWidth + gap)
            val y = contentY + row * 178
            context.fill(x, y, x + columnWidth, y + 168, panel)
            context.fill(x, y, x + 2, y + 168, accent)
            context.drawText(textRenderer, category.name, x + 11, y + 10, textColor, false)

            var my = y + 29
            category.modules.forEach { module ->
                context.fill(x + 8, my, x + columnWidth - 8, my + 22, rowColor)
                context.drawText(textRenderer, module.name, x + 14, my + 7, if (module.enabled) textColor else muted, false)
                val sx = x + columnWidth - 29
                val sy = my + 6
                context.fill(sx, sy, sx + 16, sy + 10, if (module.enabled) accent else 0xFF4A4956.toInt())
                context.fill(sx + if (module.enabled) 9 else 1, sy + 1, sx + if (module.enabled) 15 else 7, sy + 9, 0xFFFFFFFF.toInt())
                if (module.expanded) context.drawText(textRenderer, module.description, x + 14, my + 27, muted, false)
                my += if (module.expanded) 43 else 25
            }
        }
    }

    override fun mouseClicked(click: Click, doubled: Boolean): Boolean {
        val x = click.x().toInt()
        val y = click.y().toInt()
        val button = click.button()

        if (y in (py + 52)..(py + 82)) {
            var tx = px + 18
            for (tab in listOf("MODULES", "CONFIGS", "THEMES")) {
                val tw = textRenderer.getWidth(tab)
                if (x in tx..(tx + tw)) {
                    selectedTab = tab
                    return true
                }
                tx += tw + 28
            }
        }

        if (selectedTab == "MODULES") {
            val gap = 9
            val contentX = px + 15
            val contentY = py + 88
            val columnWidth = (pw - 30 - gap * 2) / 3
            categories.forEachIndexed { index, category ->
                val col = index % 3
                val row = index / 3
                val cx = contentX + col * (columnWidth + gap)
                val cy = contentY + row * 178
                var my = cy + 29
                category.modules.forEach { module ->
                    if (x in (cx + 8)..(cx + columnWidth - 8) && y in my..(my + 22)) {
                        if (button == 0) module.enabled = !module.enabled
                        else if (button == 1) module.expanded = !module.expanded
                        return true
                    }
                    my += if (module.expanded) 43 else 25
                }
            }
        }
        return super.mouseClicked(click, doubled)
    }

    override fun shouldPause(): Boolean = false
}
