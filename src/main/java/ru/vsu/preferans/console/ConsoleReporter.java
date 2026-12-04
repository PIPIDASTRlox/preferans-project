package ru.vsu.preferans.console;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.GameEvent;
import ru.vsu.preferans.model.Player;

/** Слой отображения. Получает события модели и печатает их в консоль. */
public class ConsoleReporter {
    public void printGameLog(Game game) {
        for (GameEvent event : game.getEvents()) {
            System.out.println("[" + event.getType() + "] " + event.getMessage());
        }
    }

    public void printFinalTable(Game game) {
        int[] results = game.getFinalResults();
        System.out.println();
        System.out.println("ФИНАЛЬНЫЕ РЕЗУЛЬТАТЫ");
        System.out.printf("%-16s %8s %8s %8s %10s%n", "Игрок", "Пуля", "Гора", "Висты", "Итог");
        for (int i = 0; i < game.getPlayers().size(); i++) {
            Player player = game.getPlayer(i);
            System.out.printf("%-16s %8d %8d %8d %10d%n", player.getName(),
                    player.getBullet(), player.getMountain(), sumRow(game, i), results[i]);
        }
    }

    private int sumRow(Game game, int playerIndex) {
        int total = 0;
        int[][] whists = game.getWhists();
        for (int j = 0; j < whists.length; j++) {
            total += whists[playerIndex][j];
        }
        return total;
    }
}
