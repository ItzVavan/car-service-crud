package org.example.carservice.exception;

/**
 * Исключение, выбрасываемое при обращении к несуществующей записи в базе данных.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Создаёт исключение с описанием отсутствующего ресурса.
     *
     * @param message сообщение об ошибке
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
