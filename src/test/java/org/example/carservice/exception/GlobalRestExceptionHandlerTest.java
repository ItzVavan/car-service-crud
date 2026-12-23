package org.example.carservice.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты глобального обработчика ошибок REST API.
 */
@DisplayName("Глобальный обработчик ошибок REST (GlobalRestExceptionHandler)")
class GlobalRestExceptionHandlerTest {

    private final GlobalRestExceptionHandler handler = new GlobalRestExceptionHandler();

    @Test
    @DisplayName("ResourceNotFoundException преобразуется в HTTP 404")
    void mapsNotFoundTo404() {
        ResponseEntity<Map<String, String>> response = handler.handleNotFound(
                new ResourceNotFoundException("Запись не найдена"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Запись не найдена", response.getBody().get("error"));
    }

    @Test
    @DisplayName("DuplicateResourceException преобразуется в HTTP 409")
    void mapsDuplicateTo409() {
        ResponseEntity<Map<String, String>> response = handler.handleDuplicate(
                new DuplicateResourceException("Дубликат записи"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Дубликат записи", response.getBody().get("error"));
    }

    @Test
    @DisplayName("DataIntegrityViolationException преобразуется в HTTP 409")
    void mapsIntegrityViolationTo409() {
        ResponseEntity<Map<String, String>> response = handler.handleIntegrity(
                new DataIntegrityViolationException("FK constraint"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody().get("error"));
    }
}
