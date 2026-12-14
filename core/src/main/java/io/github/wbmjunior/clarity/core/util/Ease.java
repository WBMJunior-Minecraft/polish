package io.github.wbmjunior.clarity.core.util;

/** Small easing helpers. Frame-rate independent: they take the time that passed, not a step count. */
public final class Ease {
    private Ease() {}

    /**
     * Moves {@code current} toward {@code target} so that half the remaining distance is covered
     * every {@code halfLife} seconds. Snaps when within {@code snap}.
     */
    public static float approach(float current, float target, float dtSeconds, float halfLife, float snap) {
        if (!Float.isFinite(current)) return target;
        float k = (float) Math.pow(0.5, Math.max(0f, dtSeconds) / halfLife);
        float next = target + (current - target) * k;
        return Math.abs(next - target) < snap ? target : next;
    }

    /** Cubic ease-out on 0..1: fast start, gentle stop. */
    public static float outCubic(float t) {
        float c = Math.clamp(t, 0f, 1f);
        float inv = 1f - c;
        return 1f - inv * inv * inv;
    }
}
