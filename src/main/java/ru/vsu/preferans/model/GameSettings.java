package ru.vsu.preferans.model;

/** Настройки партии: размер пули и ограничение длины симуляции. */
public final class GameSettings {
    private final int bulletBarrier;
    private final int maxDeals;

    /** Создаёт настройки партии с целевым размером пули и ограничением сдач.
     * @param bulletBarrier целевой размер пули
     * @param maxDeals максимальное число сдач в симуляции
     */
    public GameSettings(int bulletBarrier, int maxDeals) {
        if (bulletBarrier <= 0) {
            throw new IllegalArgumentException("Барьер пули должен быть положительным");
        }
        if (maxDeals <= 0) {
            throw new IllegalArgumentException("Число сдач должно быть положительным");
        }
        this.bulletBarrier = bulletBarrier;
        this.maxDeals = maxDeals;
    }

    /** Возвращает настройки по умолчанию: пуля 10, не более 30 сдач.
     * @return настройки по умолчанию
     */
    public static GameSettings defaults() {
        return new GameSettings(10, 30);
    }

    /** Возвращает барьер (целевой размер) пули.
     * @return размер пули
     */
    public int getBulletBarrier() {
        return bulletBarrier;
    }

    /** Возвращает максимальное число сдач для одной симуляции.
     * @return лимит сдач
     */
    public int getMaxDeals() {
        return maxDeals;
    }
}
