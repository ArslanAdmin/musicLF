package org.example.model;

public enum Genre {
    ROCK("Рок"),
    POP("Поп"),
    JAZZ("Джаз"),
    CLASSICAL("Классика"),
    ELECTRONIC("Электроника"),
    HIP_HOP("Хип-хоп");

    private final String displayName;

    Genre(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}