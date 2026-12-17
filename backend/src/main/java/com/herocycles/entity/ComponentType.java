package com.herocycles.entity;

public enum ComponentType {
    FRAME("Frame", true),
    GEAR_SET("Gear Set", true),
    TYRES("Tyres", true),
    BRAKES("Brakes", true),
    HANDLEBAR("Handlebar", false),
    SEAT("Seat", false),
    ACCESSORY("Other Accessories", false);

    private final String displayName;
    private final boolean required;

    ComponentType(String displayName, boolean required) {
        this.displayName = displayName;
        this.required = required;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isRequired() {
        return required;
    }
}
