package ru.vsu.preferans.model;

/** Карта, сыгранная конкретным игроком в текущей взятке. */
public final class PlayedCard {
    private final int playerIndex;
    private final Card card;

    /** Создаёт запись о карте, сыгранной участником с указанным индексом.
     * @param playerIndex индекс игрока
     * @param card сыгранная карта
     */
    public PlayedCard(int playerIndex, Card card) {
        this.playerIndex = playerIndex;
        this.card = card;
    }

    /** Возвращает индекс игрока, сыгравшего карту. @return индекс игрока */
    public int getPlayerIndex() {
        return playerIndex;
    }

    /** Возвращает сыгранную карту. @return карта */
    public Card getCard() {
        return card;
    }
}
