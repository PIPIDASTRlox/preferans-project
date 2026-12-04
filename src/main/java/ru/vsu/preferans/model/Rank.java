package ru.vsu.preferans.model;

/** Достоинство карты от семёрки до туза. */
public enum Rank {
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "В"),
    QUEEN(12, "Д"),
    KING(13, "К"),
    ACE(14, "Т");

    private final int value;
    private final String shortName;

    Rank(int value, String shortName) {
        this.value = value;
        this.shortName = shortName;
    }

    /** Возвращает числовое значение достоинства. */
    public int getValue() {
        return value;
    }

    /** Возвращает короткое обозначение достоинства. */
    public String getShortName() {
        return shortName;
    }

    @Override
    public String toString() {
        return shortName;
    }
}
