package ru.vsu.preferans.phase;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.PhaseType;

import java.util.List;

/**
 * Состояние партии. Каждая фаза разрешает только свои действия.
 * Это основа паттерна State: поведение зависит от текущего объекта-фазы.
 */
public interface GamePhase {
    PhaseType getType();

    default void bid(Game game, int playerIndex, Contract contract) {
        throw new IllegalStateException("Торговля сейчас недоступна");
    }

    default void discard(Game game, int playerIndex, List<Card> cards) {
        throw new IllegalStateException("Снос сейчас недоступен");
    }

    default void chooseWhist(Game game, int playerIndex, boolean whist) {
        throw new IllegalStateException("Решение о висте сейчас недоступно");
    }

    default void playCard(Game game, int playerIndex, Card card) {
        throw new IllegalStateException("Розыгрыш карты сейчас недоступен");
    }
}
