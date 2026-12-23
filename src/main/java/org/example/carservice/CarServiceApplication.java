package org.example.carservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа Spring Boot приложения для управления базой данных автосервиса
 * и автоматизированного подбора автозапчастей (PostgreSQL, 9 связных таблиц).
 */
@SpringBootApplication
public class CarServiceApplication {

    /**
     * Запускает встроенный веб-сервер и инициализирует контекст Spring.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(CarServiceApplication.class, args);
    }
}
