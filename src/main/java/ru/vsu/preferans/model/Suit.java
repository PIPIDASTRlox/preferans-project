package ru.vsu.preferans.model;

/** Масть карты. Порядок значений используется только для удобной сортировки. */
public enum Suit {
    SPADES("пики", "♠"),
    CLUBS("трефы", "♣"),
    DIAMONDS("бубны", "♦"),
    HEARTS("черви", "♥");

    private final String russianName;
    private final String symbol;

    Suit(String russianName, String symbol) {
        this.russianName = russianName;
        this.symbol = symbol;
    }

    /** Возвращает русское название масти. */
    public String getRussianName() {
        return russianName;
    }

    /** Возвращает символьное обозначение масти. */
    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return russianName;
    }
}
