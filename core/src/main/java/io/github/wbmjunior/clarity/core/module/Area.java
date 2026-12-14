package io.github.wbmjunior.clarity.core.module;

/** The groups shown in the settings screen, in this order. */
public enum Area {
    FIXES("fixes", "Fixes"),
    INFO("info", "Information"),
    ANIM("anim", "Animations"),
    COMFORT("comfort", "Comfort");

    private final String key;
    private final String title;

    Area(String key, String title) {
        this.key = key;
        this.title = title;
    }

    public String key() { return key; }

    public String title() { return title; }

    public static Area ofKey(String key) {
        for (Area a : values()) if (a.key.equals(key)) return a;
        throw new IllegalArgumentException("Unknown area " + key);
    }
}
