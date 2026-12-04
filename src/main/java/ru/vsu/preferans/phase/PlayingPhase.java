package ru.vsu.preferans.phase;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.PhaseType;

/** Фаза розыгрыша десяти взяток. */
public class PlayingPhase implements GamePhase {
    @Override
    public PhaseType getType() {
        return PhaseType.PLAYING;
    }

    @Override
    public void playCard(Game game, int playerIndex, Card card) {
        if (playerIndex != game.getCurrentPlayerIndex()) {
            throw new IllegalArgumentException("Сейчас не очередь этого игрока");
        }
        if (card == null || !game.getPlayer(playerIndex).hasCard(card)) {
            throw new IllegalArgumentException("У игрока нет выбранной карты");
        }
        if (!game.getLegalCards(playerIndex).contains(card)) {
            throw new IllegalArgumentException("Недопустимый ход: нужно соблюдать масть/козырь");
        }
        game.applyCard(playerIndex, card);
    }
}
