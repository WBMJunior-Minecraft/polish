package io.github.wbmjunior.polish.compat;

import io.github.wbmjunior.polish.feature.DespawnBlinker;

/** What 26.x keeps on the item's render state: how many ticks a dropped item has left. */
public final class BlinkState implements DespawnBlinker.State {
    private float remaining = -1;

    @Override
    public float polish$remaining() {
        return remaining;
    }

    @Override
    public void polish$setRemaining(float ticks) {
        remaining = ticks;
    }
}
