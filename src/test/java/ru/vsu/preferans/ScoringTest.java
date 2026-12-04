package ru.vsu.preferans;

import org.junit.jupiter.api.Test;
import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.Player;
import ru.vsu.preferans.model.Suit;
import ru.vsu.preferans.score.ScoreCalculator;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScoringTest {
    private List<Player> players() {
        return List.of(new Player("A"), new Player("B"), new Player("C"));
    }

    @Test
    void successfulSixAddsTwoToBullet() {
        List<Player> players = players();
        players.get(0).addTrick();
        players.get(0).addTrick();
        players.get(0).addTrick();
        players.get(0).addTrick();
        players.get(0).addTrick();
        players.get(0).addTrick();
        ScoreCalculator.scoreDeal(players, 0, Contract.normal(6, Suit.CLUBS),
                new boolean[3], new int[3][3]);
        assertEquals(2, players.get(0).getBullet());
    }

    @Test
    void failedEightAddsPriceTimesMissingTricksToMountain() {
        List<Player> players = players();
        for (int i = 0; i < 6; i++) {
            players.get(0).addTrick();
        }
        ScoreCalculator.scoreDeal(players, 0, Contract.normal(8, Suit.HEARTS),
                new boolean[3], new int[3][3]);
        assertEquals(12, players.get(0).getMountain());
    }

    @Test
    void successfulMisereAddsTenToBullet() {
        List<Player> players = players();
        ScoreCalculator.scoreDeal(players, 1, Contract.misere(), new boolean[3], new int[3][3]);
        assertEquals(10, players.get(1).getBullet());
    }

    @Test
    void failedMisereAddsTenForEachTakenTrick() {
        List<Player> players = players();
        players.get(1).addTrick();
        players.get(1).addTrick();
        ScoreCalculator.scoreDeal(players, 1, Contract.misere(), new boolean[3], new int[3][3]);
        assertEquals(20, players.get(1).getMountain());
    }

    @Test
    void raspasyPutTakenTricksIntoMountain() {
        List<Player> players = players();
        players.get(0).addTrick();
        players.get(0).addTrick();
        players.get(2).addTrick();
        ScoreCalculator.scoreDeal(players, -1, Contract.raspasy(), new boolean[3], new int[3][3]);
        assertEquals(2, players.get(0).getMountain());
        assertEquals(1, players.get(2).getMountain());
    }

    @Test
    void playerWithZeroTricksOnRaspasyAddsOneToBullet() {
        List<Player> players = players();
        ScoreCalculator.scoreDeal(players, -1, Contract.raspasy(), new boolean[3], new int[3][3]);
        assertEquals(1, players.get(0).getBullet());
        assertEquals(1, players.get(1).getBullet());
        assertEquals(1, players.get(2).getBullet());
    }

    @Test
    void whisterReceivesVistsForTricksTaken() {
        List<Player> players = players();
        players.get(0).addTrick();
        players.get(0).addTrick();
        players.get(1).addTrick();
        players.get(1).addTrick();
        players.get(1).addTrick();
        players.get(2).addTrick();
        players.get(2).addTrick();
        players.get(2).addTrick();
        players.get(2).addTrick();
        players.get(2).addTrick();
        boolean[] whisters = {false, true, false};
        int[][] whists = new int[3][3];
        ScoreCalculator.scoreDeal(players, 0, Contract.normal(6, Suit.SPADES), whisters, whists);
        assertEquals(6, whists[1][0]);
    }

    @Test
    void finalScoresAlwaysSumToZero() {
        List<Player> players = players();
        players.get(0).addToBullet(6);
        players.get(1).addToMountain(3);
        players.get(2).addToBullet(2);
        int[][] whists = {{0, 7, 0}, {2, 0, 5}, {4, 1, 0}};
        int[] results = ScoreCalculator.calculateFinalResults(players, whists);
        assertEquals(0, results[0] + results[1] + results[2]);
    }

    @Test
    void equalScoresProduceZeroWhenThereAreNoWhists() {
        List<Player> players = players();
        int[] results = ScoreCalculator.calculateFinalResults(players, new int[3][3]);
        assertArrayEquals(new int[]{0, 0, 0}, results);
    }
}
