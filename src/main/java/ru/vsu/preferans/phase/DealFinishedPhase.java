package ru.vsu.preferans.phase;

import ru.vsu.preferans.model.PhaseType;

/** Между сдачами: можно начать следующую или партия уже завершена. */
public class DealFinishedPhase implements GamePhase {
    @Override
    public PhaseType getType() {
        return PhaseType.DEAL_FINISHED;
    }
}
