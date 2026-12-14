package io.github.wbmjunior.clarity.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.wbmjunior.clarity.client.ClaritySettingsScreen;

/** Mod Menu's settings button for Clarity. Mod Menu only loads this when it is installed. */
public final class ClarityModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<ClaritySettingsScreen> getModConfigScreenFactory() {
        return ClaritySettingsScreen::new;
    }
}
