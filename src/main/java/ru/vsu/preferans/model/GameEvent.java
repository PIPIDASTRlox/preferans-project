package ru.vsu.preferans.model;

import java.util.Objects;

/** Событие модели. Оно описывает произошедшее, но ничего не печатает. */
public final class GameEvent {
    private final String type;
    private final String message;

    /** Создаёт событие с машинным типом и текстом для журнала.
     * @param type короткий код события
     * @param message описание произошедшего
     */
    public GameEvent(String type, String message) {
        this.type = Objects.requireNonNull(type);
        this.message = Objects.requireNonNull(message);
    }

    /** Возвращает код события.
     * @return код события
     */
    public String getType() {
        return type;
    }

    /** Возвращает сообщение события.
     * @return текст события
     */
    public String getMessage() {
        return message;
    }

    @Override
    /** Возвращает текст события. */
    public String toString() {
        return message;
    }
}
