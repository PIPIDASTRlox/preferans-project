package ru.vsu.preferans.phase;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.PhaseType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Фаза сноса двух карт из руки разыгрывающего после прикупа. */
public class DiscardPhase implements GamePhase {
    private final int declarer;

    public DiscardPhase(int declarer) {
        this.declarer = declarer;
    }

    @Override
    public PhaseType getType() {
        return PhaseType.DISCARD;
    }

    @Override
    public void discard(Game game, int playerIndex, List<Card> cards) {
        if (playerIndex != declarer) {
            throw new IllegalArgumentException("Сносить карты может только разыгрывающий");
        }
        if (cards == null || cards.size() != 2) {
            throw new IllegalArgumentException("Нужно выбрать ровно две карты для сноса");
        }
        Set<Card> uniqueCards = new HashSet<>(cards);
        if (uniqueCards.size() != 2) {
            throw new IllegalArgumentException("Нельзя снести одну и ту же карту дважды");
        }
        for (Card card : cards) {
            if (!game.getPlayer(playerIndex).hasCard(card)) {
                throw new IllegalArgumentException("Выбранной карты нет в руке: " + card);
            }
        }
        for (Card card : cards) {
            game.getPlayer(playerIndex).removeCard(card);
        }
        game.addEvent("DISCARD", game.getPlayer(playerIndex).getName() + " снёс две карты");
        game.beginWhist(declarer);
    }
}
