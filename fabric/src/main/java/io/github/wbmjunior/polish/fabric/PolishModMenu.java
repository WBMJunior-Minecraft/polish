package io.github.wbmjunior.polish.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.wbmjunior.polish.client.PolishSettingsScreen;

/** Mod Menu's settings button for Polish. Mod Menu only loads this when it is installed. */
public final class PolishModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<PolishSettingsScreen> getModConfigScreenFactory() {
        return PolishSettingsScreen::new;
    }
}
