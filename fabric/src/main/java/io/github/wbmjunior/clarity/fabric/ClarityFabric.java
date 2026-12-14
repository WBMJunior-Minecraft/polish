package io.github.wbmjunior.clarity.fabric;

import io.github.wbmjunior.clarity.Clarity;
import net.fabricmc.api.ClientModInitializer;

public class ClarityFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Clarity.bootstrap();
    }
}
