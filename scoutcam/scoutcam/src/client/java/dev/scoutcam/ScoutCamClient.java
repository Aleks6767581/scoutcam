package dev.scoutcam;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScoutCamClient implements ClientModInitializer {
    public static final String MOD_ID = "scoutcam";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    private static KeyMapping freecamKey;
    private static KeyMapping espKey;
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        freecamKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.scoutcam.freecam", InputConstants.Type.KEYSYM, InputConstants.KEY_F6, CATEGORY));
        espKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.scoutcam.esp", InputConstants.Type.KEYSYM, InputConstants.KEY_F7, CATEGORY));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.scoutcam.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RIGHT_SHIFT, CATEGORY));

        EspRenderer.init();

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        while (freecamKey.consumeClick()) {
            Freecam.toggle();
        }
        while (espKey.consumeClick()) {
            Config c = Config.INSTANCE;
            c.espEnabled = !c.espEnabled;
            if (!c.espEnabled) EspScanner.clear();
            Config.save();
            if (mc.gui != null) {
                mc.gui.setOverlayMessage(Component.translatable(c.espEnabled ? "scoutcam.esp.on" : "scoutcam.esp.off"), false);
            }
        }
        while (menuKey.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new ConfigScreen());
        }

        // Leave freecam cleanly if the world goes away.
        if (Freecam.isActive() && (mc.level == null || mc.player == null)) {
            Freecam.disable();
        }

        Freecam.tick(mc);
        EspScanner.tick(mc);
    }
}
