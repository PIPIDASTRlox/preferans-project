package ru.vsu.preferans.model;

import java.util.Objects;

/** Неизменяемая игральная карта. */
public final class Card {
    private final Suit suit;
    private final Rank rank;

    /** Создаёт карту указанной масти и достоинства.
     * @param suit масть карты
     * @param rank достоинство карты
     */
    public Card(Suit suit, Rank rank) {
        this.suit = Objects.requireNonNull(suit, "Масть не может быть null");
        this.rank = Objects.requireNonNull(rank, "Достоинство не может быть null");
    }

    /** Возвращает масть карты.
     * @return масть карты
     */
    public Suit getSuit() {
        return suit;
    }

    /** Возвращает достоинство карты.
     * @return достоинство карты
     */
    public Rank getRank() {
        return rank;
    }

    /** Возвращает числовую силу достоинства.
     * @return значение от 7 до 14
     */
    public int getRankValue() {
        return rank.getValue();
    }

    @Override
    /** Возвращает короткое текстовое обозначение карты. */
    public String toString() {
        return rank.getShortName() + suit.getSymbol();
    }

    @Override
    /** Сравнивает карты по масти и достоинству. */
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Card)) {
            return false;
        }
        Card card = (Card) object;
        return suit == card.suit && rank == card.rank;
    }

    @Override
    /** Возвращает хеш-код карты. */
    public int hashCode() {
        return Objects.hash(suit, rank);
    }
}
