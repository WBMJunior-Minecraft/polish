package io.github.wbmjunior.polish.compat;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

/** A sound played in the interface; 26.4 takes the registry holder, older versions the event. */
public final class UiSounds {
    private UiSounds() {}

    public static SimpleSoundInstance forUI(Holder<SoundEvent> sound, float pitch, float volume) {
        return SimpleSoundInstance.forUI(sound.value(), pitch, volume);
    }
}
