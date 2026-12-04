package ru.vsu.preferans.model;

import java.util.Comparator;

/** Компараторы карт для сортировки руки и определения победителя взятки. */
public final class CardComparators {
    private CardComparators() {
    }

    /** Компаратор от младшей карты к старшей. */
    public static final Comparator<Card> BY_RANK_ASCENDING =
            Comparator.comparingInt(Card::getRankValue);

    /** Компаратор сортировки сначала по масти, затем по достоинству. */
    public static final Comparator<Card> BY_SUIT_THEN_RANK =
            Comparator.comparing(Card::getSuit).thenComparing(BY_RANK_ASCENDING);

    /**
     * Компаратор силы карт в одной взятке. Козырь старше масти захода,
     * карта масти захода старше любой посторонней карты.
     * @param leadSuit масть первого хода
     * @param trump козырная масть или null
     * @return компаратор силы карт в этой взятке
     */
    public static Comparator<Card> forTrick(Suit leadSuit, Suit trump) {
        return (first, second) -> {
            int firstPriority = priority(first, leadSuit, trump);
            int secondPriority = priority(second, leadSuit, trump);
            if (firstPriority != secondPriority) {
                return Integer.compare(firstPriority, secondPriority);
            }
            return Integer.compare(first.getRankValue(), second.getRankValue());
        };
    }

    private static int priority(Card card, Suit leadSuit, Suit trump) {
        if (trump != null && card.getSuit() == trump) {
            return 2;
        }
        if (card.getSuit() == leadSuit) {
            return 1;
        }
        return 0;
    }
}
