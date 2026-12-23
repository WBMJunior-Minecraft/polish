package io.github.wbmjunior.polish.compat;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;

/** A sound played in the interface; 26.4 takes the registry holder, 1.21.1 the event. */
public final class UiSounds {
    private UiSounds() {}

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch, float volume) {
        return SimpleSoundInstance.forUI(sound, pitch, volume);
    }
}
