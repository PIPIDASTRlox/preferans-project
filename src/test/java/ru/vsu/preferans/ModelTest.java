package ru.vsu.preferans;

import org.junit.jupiter.api.Test;
import ru.vsu.preferans.model.Card;
import ru.vsu.preferans.model.CardComparators;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.Rank;
import ru.vsu.preferans.model.Suit;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    @Test
    void cardStoresSuitAndRank() {
        Card card = new Card(Suit.HEARTS, Rank.ACE);
        assertEquals(Suit.HEARTS, card.getSuit());
        assertEquals(Rank.ACE, card.getRank());
        assertEquals(14, card.getRankValue());
    }

    @Test
    void equalCardsAreEqual() {
        assertEquals(new Card(Suit.CLUBS, Rank.TEN), new Card(Suit.CLUBS, Rank.TEN));
    }

    @Test
    void differentSuitsMakeDifferentCards() {
        assertNotEquals(new Card(Suit.CLUBS, Rank.TEN), new Card(Suit.SPADES, Rank.TEN));
    }

    @Test
    void cardTextContainsRankAndSuitSymbol() {
        assertEquals("Т♥", new Card(Suit.HEARTS, Rank.ACE).toString());
    }

    @Test
    void normalContractPricesAreCorrect() {
        assertEquals(2, Contract.normal(6, Suit.SPADES).getPrice());
        assertEquals(4, Contract.normal(7, Suit.SPADES).getPrice());
        assertEquals(6, Contract.normal(8, Suit.SPADES).getPrice());
        assertEquals(8, Contract.normal(9, Suit.SPADES).getPrice());
        assertEquals(10, Contract.normal(10, null).getPrice());
    }

    @Test
    void misereCostsTen() {
        assertEquals(10, Contract.misere().getPrice());
        assertTrue(Contract.misere().isMisere());
    }

    @Test
    void raspasyHaveNoTrumpAndUnitPrice() {
        Contract contract = Contract.raspasy();
        assertTrue(contract.isRaspasy());
        assertFalse(contract.hasTrump());
        assertEquals(1, contract.getPrice());
    }

    @Test
    void misereIsBetweenEightNoTrumpAndNineSpades() {
        assertTrue(Contract.normal(8, null).getBidOrder() < Contract.misere().getBidOrder());
        assertTrue(Contract.misere().getBidOrder() < Contract.normal(9, Suit.SPADES).getBidOrder());
    }

    @Test
    void bidOrderCanBeConvertedBackToContract() {
        for (int order = 0; order <= 25; order++) {
            Contract contract = Contract.fromBidOrder(order);
            assertEquals(order, contract.getBidOrder());
        }
    }

    @Test
    void trumpBeatsLeadSuit() {
        Card heartAce = new Card(Suit.HEARTS, Rank.ACE);
        Card spadeSeven = new Card(Suit.SPADES, Rank.SEVEN);
        assertTrue(CardComparators.forTrick(Suit.HEARTS, Suit.SPADES)
                .compare(spadeSeven, heartAce) > 0);
    }

    @Test
    void higherCardOfLeadSuitWins() {
        Card ten = new Card(Suit.DIAMONDS, Rank.TEN);
        Card ace = new Card(Suit.DIAMONDS, Rank.ACE);
        assertTrue(CardComparators.forTrick(Suit.DIAMONDS, Suit.HEARTS)
                .compare(ace, ten) > 0);
    }

    @Test
    void offSuitCardDoesNotBeatLeadSuitWithoutTrump() {
        Card leadSeven = new Card(Suit.CLUBS, Rank.SEVEN);
        Card offSuitAce = new Card(Suit.HEARTS, Rank.ACE);
        assertTrue(CardComparators.forTrick(Suit.CLUBS, null)
                .compare(leadSeven, offSuitAce) > 0);
    }
}
