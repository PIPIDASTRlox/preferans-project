package ru.vsu.preferans;

import org.junit.jupiter.api.Test;
import ru.vsu.preferans.bot.BotGameRunner;
import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.GameSettings;
import ru.vsu.preferans.model.PhaseType;
import ru.vsu.preferans.model.Suit;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameRulesTest {
    private Game newGame(long seed) {
        return new Game(seed, new GameSettings(10, 4));
    }

    private Game gameInPlaying(long seed, Contract contract) {
        Game game = newGame(seed);
        game.startParty();
        int declarer = game.getCurrentPlayerIndex();
        game.placeBid(declarer, contract);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        assertEquals(PhaseType.DISCARD, game.getPhaseType());
        List<Card> hand = game.getPlayer(declarer).getHand();
        game.discardCards(declarer, List.of(hand.get(0), hand.get(1)));
        assertEquals(PhaseType.WHIST, game.getPhaseType());
        game.chooseWhist(game.getCurrentPlayerIndex(), false);
        game.chooseWhist(game.getCurrentPlayerIndex(), false);
        assertEquals(PhaseType.PLAYING, game.getPhaseType());
        return game;
    }

    @Test
    void eachPlayerReceivesTenCardsAndThereAreTwoCardsInTalon() {
        Game game = newGame(1);
        game.startParty();
        for (int i = 0; i < 3; i++) {
            assertEquals(10, game.getPlayer(i).getHand().size());
        }
        assertEquals(2, game.getTalonSize());
    }

    @Test
    void startPartyCanOnlyBeCalledOnce() {
        Game game = newGame(2);
        game.startParty();
        assertThrows(IllegalStateException.class, game::startParty);
    }

    @Test
    void wrongPlayerCannotBid() {
        Game game = newGame(3);
        game.startParty();
        assertThrows(IllegalArgumentException.class,
                () -> game.placeBid((game.getCurrentPlayerIndex() + 1) % 3, null));
    }

    @Test
    void lowerOrEqualBidIsRejected() {
        Game game = newGame(4);
        game.startParty();
        int first = game.getCurrentPlayerIndex();
        Contract bid = Contract.normal(6, Suit.SPADES);
        game.placeBid(first, bid);
        assertThrows(IllegalArgumentException.class,
                () -> game.placeBid(game.getCurrentPlayerIndex(), bid));
    }

    @Test
    void threePassesStartRaspasy() {
        Game game = newGame(5);
        game.startParty();
        game.placeBid(game.getCurrentPlayerIndex(), null);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        assertEquals(PhaseType.PLAYING, game.getPhaseType());
        assertTrue(game.getContract().isRaspasy());
        assertEquals(10, game.getPlayer(0).getHand().size());
    }

    @Test
    void misereCanBeTheFirstBid() {
        Game game = newGame(6);
        game.startParty();
        game.placeBid(game.getCurrentPlayerIndex(), Contract.misere());
        assertEquals(PhaseType.BIDDING, game.getPhaseType());
    }

    @Test
    void misereCannotBeDeclaredAfterAnotherBid() {
        Game game = newGame(7);
        game.startParty();
        game.placeBid(game.getCurrentPlayerIndex(), Contract.normal(6, Suit.CLUBS));
        assertThrows(IllegalArgumentException.class,
                () -> game.placeBid(game.getCurrentPlayerIndex(), Contract.misere()));
    }

    @Test
    void discardMustContainExactlyTwoCards() {
        Game game = newGame(8);
        game.startParty();
        int declarer = game.getCurrentPlayerIndex();
        game.placeBid(declarer, Contract.normal(6, Suit.CLUBS));
        game.placeBid(game.getCurrentPlayerIndex(), null);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        assertThrows(IllegalArgumentException.class, () -> game.discardCards(declarer, List.of()));
    }

    @Test
    void duplicateDiscardCardIsRejected() {
        Game game = newGame(9);
        game.startParty();
        int declarer = game.getCurrentPlayerIndex();
        game.placeBid(declarer, Contract.normal(6, Suit.CLUBS));
        game.placeBid(game.getCurrentPlayerIndex(), null);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        Card card = game.getPlayer(declarer).getHand().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> game.discardCards(declarer, List.of(card, card)));
    }

    @Test
    void onlyDeclarerCanDiscard() {
        Game game = newGame(10);
        game.startParty();
        int declarer = game.getCurrentPlayerIndex();
        game.placeBid(declarer, Contract.normal(6, Suit.CLUBS));
        game.placeBid(game.getCurrentPlayerIndex(), null);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        assertThrows(IllegalArgumentException.class,
                () -> game.discardCards((declarer + 1) % 3, List.of()));
    }

    @Test
    void playersMustMakeWhistDecisionInTurnOrder() {
        Game game = newGame(11);
        game.startParty();
        int declarer = game.getCurrentPlayerIndex();
        game.placeBid(declarer, Contract.normal(6, Suit.SPADES));
        game.placeBid(game.getCurrentPlayerIndex(), null);
        game.placeBid(game.getCurrentPlayerIndex(), null);
        List<Card> hand = game.getPlayer(declarer).getHand();
        game.discardCards(declarer, List.of(hand.get(0), hand.get(1)));
        int defender = game.getCurrentPlayerIndex();
        assertThrows(IllegalArgumentException.class,
                () -> game.chooseWhist((defender + 1) % 3, true));
    }

    @Test
    void wrongPhaseRejectsCardPlay() {
        Game game = newGame(12);
        game.startParty();
        assertThrows(IllegalStateException.class,
                () -> game.playCard(game.getCurrentPlayerIndex(), game.getPlayer(0).getHand().get(0)));
    }

    @Test
    void playerMustFollowSuitWhenPossible() {
        Game game = gameInPlaying(13, Contract.normal(6, Suit.SPADES));
        int leader = game.getCurrentPlayerIndex();
        int follower = (leader + 1) % 3;
        Card lead = null;
        for (Card candidate : game.getPlayer(leader).getHand()) {
            boolean followerHasSuit = game.getPlayer(follower).getHand().stream()
                    .anyMatch(card -> card.getSuit() == candidate.getSuit());
            if (followerHasSuit) {
                lead = candidate;
                break;
            }
        }
        assertNotNull(lead);
        game.playCard(leader, lead);
        List<Card> legal = game.getLegalCards(follower);
        assertFalse(legal.isEmpty());
        for (Card card : legal) {
            assertEquals(lead.getSuit(), card.getSuit());
        }
    }

    @Test
    void playerMustPlayTrumpWhenVoidInLeadSuit() {
        Game game = null;
        int leader = -1;
        int follower = -1;
        Card lead = null;
        for (int seed = 0; seed < 100 && lead == null; seed++) {
            Game candidateGame = gameInPlaying(seed, Contract.normal(6, Suit.SPADES));
            int candidateLeader = candidateGame.getCurrentPlayerIndex();
            int candidateFollower = (candidateLeader + 1) % 3;
            for (Card candidate : candidateGame.getPlayer(candidateLeader).getHand()) {
                boolean followerHasLeadSuit = candidateGame.getPlayer(candidateFollower).getHand().stream()
                        .anyMatch(card -> card.getSuit() == candidate.getSuit());
                boolean followerHasTrump = candidateGame.getPlayer(candidateFollower).getHand().stream()
                        .anyMatch(card -> card.getSuit() == Suit.SPADES);
                if (candidate.getSuit() != Suit.SPADES && !followerHasLeadSuit && followerHasTrump) {
                    game = candidateGame;
                    leader = candidateLeader;
                    follower = candidateFollower;
                    lead = candidate;
                    break;
                }
            }
        }
        assertNotNull(game, "Не найден расклад для проверки обязательного козыря");
        game.playCard(leader, lead);
        for (Card legal : game.getLegalCards(follower)) {
            assertEquals(Suit.SPADES, legal.getSuit());
        }
    }

    @Test
    void playerMayDiscardAnySuitWhenVoidAndHasNoTrump() {
        Game game = null;
        int leader = -1;
        int follower = -1;
        Card lead = null;
        for (int seed = 0; seed < 100 && lead == null; seed++) {
            Game candidateGame = gameInPlaying(seed, Contract.normal(6, null));
            int candidateLeader = candidateGame.getCurrentPlayerIndex();
            int candidateFollower = (candidateLeader + 1) % 3;
            for (Card candidate : candidateGame.getPlayer(candidateLeader).getHand()) {
                boolean hasLeadSuit = candidateGame.getPlayer(candidateFollower).getHand().stream()
                        .anyMatch(card -> card.getSuit() == candidate.getSuit());
                if (!hasLeadSuit) {
                    game = candidateGame;
                    leader = candidateLeader;
                    follower = candidateFollower;
                    lead = candidate;
                    break;
                }
            }
        }
        assertNotNull(game, "Не найден расклад для проверки свободного сноса");
        game.playCard(leader, lead);
        assertEquals(game.getPlayer(follower).getHand().size(), game.getLegalCards(follower).size());
    }

    @Test
    void cardNotInHandIsRejected() {
        Game game = gameInPlaying(14, Contract.normal(6, Suit.CLUBS));
        int player = game.getCurrentPlayerIndex();
        Card cardFromAnotherPlayer = game.getPlayer((player + 1) % 3).getHand().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> game.playCard(player, cardFromAnotherPlayer));
    }

    @Test
    void fullDealContainsTenCompletedTricks() {
        Game game = new Game(12345L, new GameSettings(10, 1));
        game.startParty();
        new BotGameRunner().playEntireParty(game);
        long tricks = game.getEvents().stream().filter(event -> event.getType().equals("TRICK")).count();
        assertEquals(10L, tricks);
        assertTrue(game.isFinished());
    }

    @Test
    void sameSeedProducesSameEventsAndFinalResults() {
        Game first = new Game(555L, new GameSettings(10, 3));
        Game second = new Game(555L, new GameSettings(10, 3));
        first.startParty();
        second.startParty();
        new BotGameRunner().playEntireParty(first);
        new BotGameRunner().playEntireParty(second);
        List<String> firstMessages = first.getEvents().stream().map(event -> event.getType() + event.getMessage()).toList();
        List<String> secondMessages = second.getEvents().stream().map(event -> event.getType() + event.getMessage()).toList();
        assertEquals(firstMessages, secondMessages);
        assertArrayEquals(first.getFinalResults(), second.getFinalResults());
    }

    @Test
    void finalResultsSumToZeroAfterFullParty() {
        Game game = new Game(9876L, new GameSettings(10, 3));
        game.startParty();
        new BotGameRunner().playEntireParty(game);
        int[] results = game.getFinalResults();
        assertEquals(0, results[0] + results[1] + results[2]);
    }
}
