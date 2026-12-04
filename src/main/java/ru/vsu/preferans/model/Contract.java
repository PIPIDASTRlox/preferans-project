package ru.vsu.preferans.model;

import java.util.Objects;

/** Заказанная игра: уровень и козырь либо мизер/распасы. */
public final class Contract {
    private final ContractType type;
    private final int level;
    private final Suit trump;

    private Contract(ContractType type, int level, Suit trump) {
        this.type = type;
        this.level = level;
        this.trump = trump;
    }

    /** Создаёт обычную игру на 6–10 взяток. null в качестве масти означает игру без козыря. */
    /** Создаёт обычный контракт на заданное число взяток.
     * @param level заказанное количество взяток (6–10)
     * @param trump козырная масть или null для игры без козыря
     * @return новый контракт
     */
    public static Contract normal(int level, Suit trump) {
        if (level < 6 || level > 10) {
            throw new IllegalArgumentException("Уровень обычной игры должен быть от 6 до 10");
        }
        return new Contract(ContractType.NORMAL, level, trump);
    }

    /** Создаёт контракт мизер: разыгрывающий не должен взять ни одной взятки.
     * @return контракт мизер
     */
    public static Contract misere() {
        return new Contract(ContractType.MISERE, 0, null);
    }

    /** Создаёт режим распасов, в котором все избегают взяток.
     * @return контракт распасов
     */
    public static Contract raspasy() {
        return new Contract(ContractType.RASPASY, 0, null);
    }

    /** Возвращает вид контракта.
     * @return тип контракта
     */
    public ContractType getType() {
        return type;
    }

    /** Возвращает заказанное число взяток для обычной игры.
     * @return уровень
     */
    public int getLevel() {
        return level;
    }

    /** Возвращает козырную масть или null для игры без козыря.
     * @return козырь
     */
    public Suit getTrump() {
        return trump;
    }

    /** Проверяет, является ли контракт мизером.
     * @return true для мизера
     */
    public boolean isMisere() {
        return type == ContractType.MISERE;
    }

    /** Проверяет, являются ли текущие условия распасами.
     * @return true для распасов
     */
    public boolean isRaspasy() {
        return type == ContractType.RASPASY;
    }

    /** Проверяет, есть ли у контракта козырная масть.
     * @return true, если есть козырь
     */
    public boolean hasTrump() {
        return type == ContractType.NORMAL && trump != null;
    }

    /** Цена игры в сочинской системе записи. */
    /** Возвращает цену контракта в выбранной системе записи.
     * @return цена игры
     */
    public int getPrice() {
        if (type == ContractType.MISERE) {
            return 10;
        }
        if (type == ContractType.RASPASY) {
            return 1;
        }
        return (level - 5) * 2;
    }

    /**
     * Возвращает порядок заявки в торговле. Мизер расположен после 8 без козыря
     * и перед 9 пик. Распасы не являются заявкой.
     */
    /** Возвращает числовой порядок заявки в торговле.
     * @return номер заявки
     */
    public int getBidOrder() {
        if (type == ContractType.MISERE) {
            return 15;
        }
        if (type != ContractType.NORMAL) {
            throw new IllegalStateException("Распасы нельзя использовать в торговле");
        }
        int suitOrder = trump == null ? 4 : trump.ordinal();
        int order = (level - 6) * 5 + suitOrder;
        return level >= 9 ? order + 1 : order;
    }

    /** Восстанавливает контракт по номеру заявки.
     * @param order номер заявки от 0 до 25
     * @return соответствующий контракт
     */
    public static Contract fromBidOrder(int order) {
        if (order == 15) {
            return misere();
        }
        if (order < 0 || order > 25) {
            throw new IllegalArgumentException("Некорректный номер заявки: " + order);
        }
        int adjustedOrder = order > 15 ? order - 1 : order;
        int level = 6 + adjustedOrder / 5;
        int suitOrder = adjustedOrder % 5;
        Suit suit = suitOrder == 4 ? null : Suit.values()[suitOrder];
        return normal(level, suit);
    }

    /** Возвращает читаемое название контракта. */
    @Override
    public String toString() {
        if (type == ContractType.MISERE) {
            return "мизер";
        }
        if (type == ContractType.RASPASY) {
            return "распасы";
        }
        return level + " " + (trump == null ? "без козыря" : trump.getRussianName());
    }

    /** Сравнивает контракты по типу, уровню и козырю. */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Contract)) {
            return false;
        }
        Contract contract = (Contract) object;
        return level == contract.level && type == contract.type && trump == contract.trump;
    }

    /** Возвращает хеш-код контракта. */
    @Override
    public int hashCode() {
        return Objects.hash(type, level, trump);
    }
}
