package dev.vexora.client

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.minecraft.client.option.KeyBinding
import net.minecraft.client.util.InputUtil
import org.lwjgl.glfw.GLFW

object VexoraModules {
    val enabled = mutableMapOf(
        "Auto Sprint" to false,
        "Fullbright" to false
    )
    var previousGamma: Double? = null
}

class VexoraClient : ClientModInitializer {
    private lateinit var clickGuiKey: KeyBinding

    override fun onInitializeClient() {
        clickGuiKey = KeyBindingHelper.registerKeyBinding(
            KeyBinding(
                "key.vexora.click_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
            )
        )

        ClientTickEvents.END_CLIENT_TICK.register { client ->
            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen is VexoraClickGui) client.setScreen(null)
                else client.setScreen(VexoraClickGui())
            }

            val player = client.player
            if (player != null && VexoraModules.enabled["Auto Sprint"] == true) {
                if (client.options.forwardKey.isPressed() && !player.isSneaking) {
                    player.isSprinting = true
                }
            }

            val gammaOption = client.options.gamma
            if (VexoraModules.enabled["Fullbright"] == true) {
                if (VexoraModules.previousGamma == null) {
                    VexoraModules.previousGamma = gammaOption.value
                }
                gammaOption.value = 16.0
            } else {
                VexoraModules.previousGamma?.let {
                    gammaOption.value = it
                    VexoraModules.previousGamma = null
                }
            }
        }
    }
}
