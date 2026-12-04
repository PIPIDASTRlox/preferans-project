package ru.vsu.preferans.phase;

import ru.vsu.preferans.model.PhaseType;

/** Финальное состояние партии. Дальнейшие игровые ходы невозможны. */
public class FinishedPhase implements GamePhase {
    @Override
    public PhaseType getType() {
        return PhaseType.FINISHED;
    }
}
