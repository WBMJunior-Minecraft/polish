package io.github.wbmjunior.polish.fabric;

import io.github.wbmjunior.polish.Polish;
import net.fabricmc.api.ClientModInitializer;

public class PolishFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Polish.bootstrap();
    }
}
