package dev.echovisuals.feature;

public enum Category {
    HUD("HUD"),
    VISUALS("Visuals");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
