package org.example.carservice.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Глобальный обработчик исключений для REST-контроллеров.
 */
@RestControllerAdvice(annotations = RestController.class)
public class GlobalRestExceptionHandler {

    /**
     * Возвращает HTTP 404, если запись не найдена.
     *
     * @param exception исключение отсутствия ресурса
     * @return ответ JSON с текстом ошибки
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    /**
     * Возвращает HTTP 409 при конфликте уникальности.
     *
     * @param exception исключение дубликата
     * @return ответ JSON с текстом ошибки
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String, String>> handleDuplicate(DuplicateResourceException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", exception.getMessage()));
    }

    /**
     * Возвращает HTTP 409 при нарушении ограничений целостности PostgreSQL.
     *
     * @param exception исключение целостности данных
     * @return ответ JSON с текстом ошибки
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleIntegrity(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Операция нарушает ограничения целостности базы данных (дубликат или связанные записи)"));
    }

    /**
     * Возвращает HTTP 400 со списком ошибок валидации полей.
     *
     * @param exception исключение валидации Spring
     * @return словарь ошибок по полям
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }
}
