package ru.vsu.preferans.bot;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.PhaseType;

import java.util.List;

/** Управляет партией от лица трёх ботов. Сам не выводит данные в консоль. */
public class BotGameRunner {
    private final BotStrategy strategy = new BotStrategy();

    /** Выполняет все действия ботов до завершения партии. */
    public void playEntireParty(Game game) {
        while (!game.isFinished()) {
            PhaseType phase = game.getPhaseType();
            int currentPlayer = game.getCurrentPlayerIndex();

            if (phase == PhaseType.BIDDING) {
                Contract bid = strategy.chooseBid(game, currentPlayer);
                game.placeBid(currentPlayer, bid);
            } else if (phase == PhaseType.DISCARD) {
                List<Card> discard = strategy.chooseDiscard(game, currentPlayer);
                game.discardCards(currentPlayer, discard);
            } else if (phase == PhaseType.WHIST) {
                boolean whist = strategy.chooseWhist(game, currentPlayer);
                game.chooseWhist(currentPlayer, whist);
            } else if (phase == PhaseType.PLAYING) {
                Card card = strategy.chooseCard(game, currentPlayer);
                game.playCard(currentPlayer, card);
            } else if (phase == PhaseType.DEAL_FINISHED) {
                game.startNextDeal();
            } else {
                throw new IllegalStateException("Неизвестная фаза: " + phase);
            }
        }
    }
}
