package ru.vsu.preferans.phase;

import ru.vsu.preferans.engine.Game;
import ru.vsu.preferans.model.PhaseType;

/** Два защитника решают, будут ли они вистовать. */
public class WhistPhase implements GamePhase {
    private final int declarer;
    private int decisionsMade;

    public WhistPhase(int declarer) {
        this.declarer = declarer;
    }

    @Override
    public PhaseType getType() {
        return PhaseType.WHIST;
    }

    @Override
    public void chooseWhist(Game game, int playerIndex, boolean whist) {
        if (playerIndex != game.getCurrentPlayerIndex()) {
            throw new IllegalArgumentException("Сейчас не очередь этого защитника");
        }
        if (playerIndex == declarer) {
            throw new IllegalArgumentException("Разыгрывающий не принимает решение о висте");
        }

        game.setWhistPlayer(playerIndex, whist);
        String answer = whist ? "вист" : "пас";
        game.addEvent("WHIST", game.getPlayer(playerIndex).getName() + " объявляет " + answer);
        decisionsMade++;

        if (decisionsMade == 2) {
            game.beginPlaying(declarer);
        } else {
            game.setCurrentPlayerIndex((playerIndex + 1) % 3);
        }
    }
}
