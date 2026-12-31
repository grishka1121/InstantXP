package ru.instantxp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class InstantXpClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        XpColor.load();
        KeyMapping openPalette = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.instantxp.color", InputConstants.G, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPalette.consumeClick()) {
                client.gui.setScreen(new ColorScreen());
            }
        });
    }
}
