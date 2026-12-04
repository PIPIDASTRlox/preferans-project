package ru.vsu.preferans.phase;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.PhaseType;

/** Фаза торговли: игроки повышают заявку или говорят «пас». */
public class BiddingPhase implements GamePhase {
    private final boolean[] passed = new boolean[3];
    private Contract highestBid;
    private int highestBidder = -1;
    private int passCount;

    @Override
    public PhaseType getType() {
        return PhaseType.BIDDING;
    }

    public Contract getHighestBid() {
        return highestBid;
    }

    public int getHighestBidder() {
        return highestBidder;
    }

    public boolean hasPassed(int playerIndex) {
        return passed[playerIndex];
    }

    @Override
    public void bid(Game game, int playerIndex, Contract bid) {
        if (playerIndex != game.getCurrentPlayerIndex()) {
            throw new IllegalArgumentException("Сейчас не очередь этого игрока");
        }
        if (passed[playerIndex]) {
            throw new IllegalArgumentException("Игрок уже спасовал и не может вернуться в торговлю");
        }

        if (bid == null) {
            passed[playerIndex] = true;
            passCount++;
            game.addEvent("BID_PASS", game.getPlayer(playerIndex).getName() + " — пас");
            finishOrAdvance(game);
            return;
        }

        if (bid.isRaspasy()) {
            throw new IllegalArgumentException("Распасы возникают только после трёх пасов");
        }
        if (bid.isMisere() && highestBid != null) {
            throw new IllegalArgumentException("Мизер можно заказать только первой заявкой торговли");
        }
        if (highestBid != null && bid.getBidOrder() <= highestBid.getBidOrder()) {
            throw new IllegalArgumentException("Новая заявка должна быть старше предыдущей");
        }

        highestBid = bid;
        highestBidder = playerIndex;
        game.addEvent("BID", game.getPlayer(playerIndex).getName() + " заказывает " + bid);
        finishOrAdvance(game);
    }

    private void finishOrAdvance(Game game) {
        if (highestBidder == -1 && passCount == 3) {
            game.beginRaspasy();
            return;
        }
        if (highestBidder >= 0 && passCount == 2) {
            game.beginDiscard(highestBidder, highestBid);
            return;
        }

        int next = game.getCurrentPlayerIndex();
        for (int step = 1; step <= 3; step++) {
            int candidate = (next + step) % 3;
            if (!passed[candidate]) {
                game.setCurrentPlayerIndex(candidate);
                return;
            }
        }
        throw new IllegalStateException("Не удалось определить следующего участника торговли");
    }
}
