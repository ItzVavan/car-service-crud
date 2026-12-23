package org.example.carservice.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Глобальный обработчик исключений для Spring Web MVC (Thymeleaf) контроллеров.
 */
@ControllerAdvice(annotations = Controller.class)
public class GlobalMvcExceptionHandler {

    /**
     * Отображает дружественную страницу ошибки 404.
     *
     * @param exception исключение отсутствия записи
     * @param model модель представления
     * @return имя шаблона ошибки
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException exception, Model model) {
        model.addAttribute("statusCode", 404);
        model.addAttribute("title", "Запись не найдена");
        model.addAttribute("message", exception.getMessage());
        return "error";
    }

    /**
     * Отображает дружественную страницу ошибки 409 при конфликте ограничений БД.
     *
     * @param exception исключение целостности данных
     * @param model модель представления
     * @return имя шаблона ошибки
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleConflict(DataIntegrityViolationException exception, Model model) {
        model.addAttribute("statusCode", 409);
        model.addAttribute("title", "Конфликт целостности данных");
        model.addAttribute("message",
                "Невозможно выполнить операцию: запись используется в связанных таблицах или нарушает уникальность.");
        return "error";
    }
}
