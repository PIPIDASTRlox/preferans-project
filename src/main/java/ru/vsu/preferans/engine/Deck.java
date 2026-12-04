package ru.vsu.preferans.engine;

import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.Rank;
import ru.vsu.preferans.model.Suit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Колода из 32 карт. Перемешивание получает общий генератор партии. */
public final class Deck {
    private final List<Card> cards = new ArrayList<>();

    public Deck(Random random) {
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
        Collections.shuffle(cards, random);
    }

    public List<Card> getCards() {
        return new ArrayList<>(cards);
    }
}
