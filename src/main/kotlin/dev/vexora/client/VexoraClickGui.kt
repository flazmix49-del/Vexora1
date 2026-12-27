package dev.vexora.client

import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.Screen
import net.minecraft.text.Text

/**
 * First-pass VEXORA screen shell. The final compact multi-panel renderer,
 * module registry, animations and settings controls are being added in follow-up commits.
 */
class VexoraClickGui : Screen(Text.literal("VEXORA")) {
    override fun render(context: DrawContext, mouseX: Int, mouseY: Int, delta: Float) {
        renderBackground(context, mouseX, mouseY, delta)

        val scale = (width / 960.0).coerceAtMost(height / 540.0).coerceIn(0.65, 1.0)
        val panelWidth = (760 * scale).toInt()
        val panelHeight = (430 * scale).toInt()
        val left = (width - panelWidth) / 2
        val top = (height - panelHeight) / 2

        context.fill(left, top, left + panelWidth, top + panelHeight, 0xE911121A.toInt())
        context.fill(left, top, left + panelWidth, top + 2, 0xFF9270FF.toInt())
        context.drawText(textRenderer, "VEXORA", left + 18, top + 16, 0xFFF2F0FF.toInt(), false)
        context.drawText(textRenderer, "MIDNIGHT  /  CLIENT INTERFACE", left + 18, top + 32, 0xFF8F8B9F.toInt(), false)

        val categories = listOf("COMBAT", "MOVEMENT", "RENDER", "PLAYER", "WORLD", "MISC")
        val gap = (10 * scale).toInt().coerceAtLeast(6)
        val innerLeft = left + (18 * scale).toInt()
        val innerTop = top + (62 * scale).toInt()
        val available = panelWidth - (36 * scale).toInt()
        val columnWidth = (available - gap * 2) / 3
        categories.forEachIndexed { index, name ->
            val col = index % 3
            val row = index / 3
            val x = innerLeft + col * (columnWidth + gap)
            val y = innerTop + row * (150 * scale).toInt()
            val h = (136 * scale).toInt()
            context.fill(x, y, x + columnWidth, y + h, 0xFF1D1D29.toInt())
            context.fill(x, y, x + 2, y + h, 0xFF8063D8.toInt())
            context.drawText(textRenderer, name, x + 10, y + 10, 0xFFCFC8E8.toInt(), false)
            context.drawText(textRenderer, "Modules will appear here", x + 10, y + 32, 0xFF777486.toInt(), false)
        }
        super.render(context, mouseX, mouseY, delta)
    }

    override fun shouldPause(): Boolean = false
}
