package ru.vsu.preferans.score;

import ru.vsu.preferans.model.Contract;
import ru.vsu.preferans.model.Player;

import java.util.List;

/** Правила записи пули, горы и вистов для выбранной упрощённой сочинской системы. */
public final class ScoreCalculator {
    private ScoreCalculator() {
    }

    /** Записывает результат одной сдачи. whists[i][j] — сколько игрок i должен игроку j. */
    public static void scoreDeal(List<Player> players, int declarer, Contract contract,
                                 boolean[] whistPlayers, int[][] whists) {
        if (contract.isRaspasy()) {
            scoreRaspasy(players);
            return;
        }

        Player mainPlayer = players.get(declarer);
        int declarerTricks = mainPlayer.getTricks();
        int price = contract.getPrice();

        if (contract.isMisere()) {
            if (declarerTricks == 0) {
                mainPlayer.addToBullet(10);
            } else {
                mainPlayer.addToMountain(10 * declarerTricks);
            }
        } else if (declarerTricks >= contract.getLevel()) {
            mainPlayer.addToBullet(price);
        } else {
            mainPlayer.addToMountain((contract.getLevel() - declarerTricks) * price);
        }

        int whisterCount = 0;
        for (int i = 0; i < whistPlayers.length; i++) {
            if (whistPlayers[i]) {
                whisterCount++;
            }
        }

        for (int i = 0; i < whistPlayers.length; i++) {
            if (!whistPlayers[i]) {
                continue;
            }
            Player whister = players.get(i);
            int taken = whister.getTricks();
            whists[i][declarer] += taken * price;

            // При висте защитник отвечает за часть обязательных взяток.
            int totalRequired = contract.isMisere() ? 0 : Math.max(0, 10 - contract.getLevel());
            int requiredForOne = whisterCount == 0 ? 0
                    : (totalRequired + whisterCount - 1) / whisterCount;
            if (taken < requiredForOne) {
                whister.addToMountain((requiredForOne - taken) * price);
            }
        }
    }

    private static void scoreRaspasy(List<Player> players) {
        for (Player player : players) {
            if (player.getTricks() == 0) {
                player.addToBullet(1);
            } else {
                player.addToMountain(player.getTricks());
            }
        }
    }

    /**
     * Переводит пульку и гору в условные итоговые висты.
     * Сначала выравнивается общий пул пули/горы, затем добавляется взаимная запись вистов.
     * Сумма результатов трёх игроков всегда равна нулю.
     */
    public static int[] calculateFinalResults(List<Player> players, int[][] whists) {
        int count = players.size();
        int[] raw = new int[count];
        int sum = 0;
        for (int i = 0; i < count; i++) {
            raw[i] = (players.get(i).getBullet() - players.get(i).getMountain()) * 10;
            sum += raw[i];
        }

        int average = sum / count;
        int remainder = sum - average * count;
        int[] result = new int[count];
        for (int i = 0; i < count; i++) {
            result[i] = raw[i] - average;
            if (remainder > 0 && i < remainder) {
                result[i]--;
            } else if (remainder < 0 && i < -remainder) {
                result[i]++;
            }

            for (int j = 0; j < count; j++) {
                result[i] += whists[i][j] - whists[j][i];
            }
        }
        return result;
    }
}
