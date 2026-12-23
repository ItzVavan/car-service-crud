package org.example.carservice.exception;

/**
 * Исключение, выбрасываемое при нарушении уникальности бизнес-ключа.
 */
public class DuplicateResourceException extends RuntimeException {

    /**
     * Создаёт исключение с описанием конфликта уникальности.
     *
     * @param message сообщение об ошибке
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}
