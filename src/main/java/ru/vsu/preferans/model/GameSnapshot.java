package ru.vsu.preferans.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Небольшой снимок состояния для консольного слоя и тестов. */
public final class GameSnapshot {
    private final PhaseType phase;
    private final int dealNumber;
    private final int currentPlayer;
    private final Contract contract;
    private final int trickNumber;
    private final List<String> playerNames;
    private final List<Integer> handSizes;
    private final List<Integer> trickCounts;

    /** Создаёт снимок текущей фазы и кратких показателей игроков.
     * @param phase текущая фаза
     * @param dealNumber номер сдачи
     * @param currentPlayer индекс игрока, который должен ходить
     * @param contract контракт текущей сдачи
     * @param trickNumber число завершённых взяток
     * @param players участники партии
     */
    public GameSnapshot(PhaseType phase, int dealNumber, int currentPlayer, Contract contract,
                        int trickNumber, List<Player> players) {
        this.phase = phase;
        this.dealNumber = dealNumber;
        this.currentPlayer = currentPlayer;
        this.contract = contract;
        this.trickNumber = trickNumber;
        List<String> names = new ArrayList<>();
        List<Integer> sizes = new ArrayList<>();
        List<Integer> tricks = new ArrayList<>();
        for (Player player : players) {
            names.add(player.getName());
            sizes.add(player.getHand().size());
            tricks.add(player.getTricks());
        }
        this.playerNames = Collections.unmodifiableList(names);
        this.handSizes = Collections.unmodifiableList(sizes);
        this.trickCounts = Collections.unmodifiableList(tricks);
    }

    /** Возвращает фазу партии.
     * @return фаза
     */
    public PhaseType getPhase() {
        return phase;
    }

    /** Возвращает номер текущей сдачи.
     * @return номер сдачи
     */
    public int getDealNumber() {
        return dealNumber;
    }

    /** Возвращает индекс игрока, который должен действовать.
     * @return индекс игрока
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /** Возвращает текущий контракт или null до его выбора.
     * @return контракт
     */
    public Contract getContract() {
        return contract;
    }

    /** Возвращает число уже завершённых взяток в сдаче.
     * @return число взяток
     */
    public int getTrickNumber() {
        return trickNumber;
    }

    /** Возвращает имена участников в порядке индексов модели.
     * @return неизменяемый список имён
     */
    public List<String> getPlayerNames() {
        return playerNames;
    }

    /** Возвращает количество карт в руках участников.
     * @return неизменяемый список размеров рук
     */
    public List<Integer> getHandSizes() {
        return handSizes;
    }

    /** Возвращает количество взяток каждого участника.
     * @return неизменяемый список взяток
     */
    public List<Integer> getTrickCounts() {
        return trickCounts;
    }
}
