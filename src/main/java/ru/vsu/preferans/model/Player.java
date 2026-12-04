package ru.vsu.preferans.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Игрок и его личная часть пульки. */
public class Player {
    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private int tricks;
    private int bullet;
    private int mountain;

    /** Создаёт игрока с непустым именем. */
    public Player(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("У игрока должно быть имя");
        }
        this.name = name;
    }

    /** Возвращает имя игрока. */
    public String getName() {
        return name;
    }

    /** Возвращает неизменяемое представление карт на руке. */
    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    /** Возвращает количество взяток игрока в текущей сдаче. */
    public int getTricks() {
        return tricks;
    }

    /** Возвращает количество очков в пуле игрока. */
    public int getBullet() {
        return bullet;
    }

    /** Возвращает количество очков в горе игрока. */
    public int getMountain() {
        return mountain;
    }

    /** Добавляет карту в руку игрока. */
    public void addCard(Card card) {
        hand.add(Objects.requireNonNull(card));
    }

    /** Проверяет, есть ли указанная карта в руке. */
    public boolean hasCard(Card card) {
        return hand.contains(card);
    }

    /** Удаляет карту; если её нет в руке, выбрасывает исключение. */
    public void removeCard(Card card) {
        if (!hand.remove(card)) {
            throw new IllegalArgumentException("У игрока нет карты " + card);
        }
    }

    /** Очищает руку и обнуляет число взяток перед новой сдачей. */
    public void clearHand() {
        hand.clear();
        tricks = 0;
    }

    /** Увеличивает число взяток на единицу. */
    public void addTrick() {
        tricks++;
    }

    /** Добавляет очки в пулю. */
    public void addToBullet(int points) {
        bullet += points;
    }

    /** Добавляет штрафные очки в гору. */
    public void addToMountain(int points) {
        mountain += points;
    }

    @Override
    /** Возвращает имя игрока. */
    public String toString() {
        return name;
    }
}
