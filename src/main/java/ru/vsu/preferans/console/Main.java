package ru.vsu.preferans.console;

import ru.vsu.preferans.bot.BotGameRunner;
import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.GameSettings;

/** Точка входа: запускает воспроизводимую симуляцию партии тремя ботами. */
public class Main {
    public static void main(String[] args) {
        long seed = args.length >= 1 ? Long.parseLong(args[0]) : 20261204L;
        int maxDeals = args.length >= 2 ? Integer.parseInt(args[1]) : 10;

        GameSettings settings = new GameSettings(10, maxDeals);
        Game game = new Game(seed, settings);
        game.startParty();

        new BotGameRunner().playEntireParty(game);

        ConsoleReporter reporter = new ConsoleReporter();
        reporter.printGameLog(game);
        reporter.printFinalTable(game);
    }
}
