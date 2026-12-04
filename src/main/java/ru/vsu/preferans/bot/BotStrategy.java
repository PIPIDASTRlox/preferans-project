package ru.vsu.preferans.bot;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.CardComparators;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.Player;
import ru.vsu.preferans.model.Rank;
import ru.vsu.preferans.model.Suit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Простая детерминированная стратегия бота без случайных решений. */
public class BotStrategy {
    /** Выбирает заявку или null, если бот пасует. */
    public Contract chooseBid(Game game, int playerIndex) {
        Contract highest = game.getHighestBid();
        if (highest != null && game.getHighestBidder() == playerIndex) {
            return null;
        }

        Player player = game.getPlayer(playerIndex);
        Suit bestSuit = findBestSuit(player.getHand());
        int suitCount = countSuit(player.getHand(), bestSuit);
        int highCardPoints = countHighCardPoints(player.getHand(), bestSuit);

        int maximumLevel = 0;
        if (suitCount >= 3 && highCardPoints >= 3) {
            maximumLevel = 6;
        }
        if (suitCount >= 4 && highCardPoints >= 5) {
            maximumLevel = 7;
        }
        if (suitCount >= 5 && highCardPoints >= 7) {
            maximumLevel = 8;
        }

        if (maximumLevel == 0) {
            return null;
        }

        int highestOrder = highest == null ? -1 : highest.getBidOrder();
        for (int level = 6; level <= maximumLevel; level++) {
            Contract candidate = Contract.normal(level, bestSuit);
            if (candidate.getBidOrder() > highestOrder) {
                return candidate;
            }
        }
        return null;
    }

    /** Выбирает две карты для сноса. На мизере бот избавляется от старших карт. */
    public List<Card> chooseDiscard(Game game, int playerIndex) {
        List<Card> cards = new ArrayList<>(game.getPlayer(playerIndex).getHand());
        Comparator<Card> comparator = CardComparators.BY_RANK_ASCENDING;
        cards.sort(comparator);
        if (game.getContract().isMisere()) {
            Collections.reverse(cards);
        }
        return new ArrayList<>(cards.subList(0, 2));
    }

    /** Бот вистует при наличии хотя бы восьми пунктов старшинства в руке. */
    public boolean chooseWhist(Game game, int playerIndex) {
        return countHighCardPoints(game.getPlayer(playerIndex).getHand(), null) >= 8;
    }

    /** Выбирает карту из списка разрешённых ходов. */
    public Card chooseCard(Game game, int playerIndex) {
        List<Card> legalCards = new ArrayList<>(game.getLegalCards(playerIndex));
        legalCards.sort(CardComparators.BY_RANK_ASCENDING);
        if (game.getContract().isMisere() || game.getContract().isRaspasy()) {
            return legalCards.get(0);
        }
        return legalCards.get(legalCards.size() - 1);
    }

    private Suit findBestSuit(List<Card> cards) {
        Suit bestSuit = Suit.SPADES;
        int bestScore = Integer.MIN_VALUE;
        for (Suit suit : Suit.values()) {
            int score = countSuit(cards, suit) * 3 + countHighCardPoints(cards, suit);
            if (score > bestScore) {
                bestScore = score;
                bestSuit = suit;
            }
        }
        return bestSuit;
    }

    private int countSuit(List<Card> cards, Suit suit) {
        int count = 0;
        for (Card card : cards) {
            if (card.getSuit() == suit) {
                count++;
            }
        }
        return count;
    }

    private int countHighCardPoints(List<Card> cards, Suit onlySuit) {
        int points = 0;
        for (Card card : cards) {
            if (onlySuit != null && card.getSuit() != onlySuit) {
                continue;
            }
            Rank rank = card.getRank();
            if (rank == Rank.ACE) {
                points += 4;
            } else if (rank == Rank.KING) {
                points += 3;
            } else if (rank == Rank.QUEEN) {
                points += 2;
            } else if (rank == Rank.JACK) {
                points++;
            }
        }
        return points;
    }
}
