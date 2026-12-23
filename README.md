# CarService CRUD — Spring Web MVC + REST API + PostgreSQL

Итоговый проект по дисциплине «Язык программирования Java».
Веб-приложение реализует полный CRUD (**просмотр, добавление, редактирование, удаление**) и проверку вводимых значений для всех **9 связных таблиц** базы данных автосервиса и автоматизированного подбора автозапчастей (`car_service`, 3НФ, PostgreSQL).

## Технологический стек

- **Java 21**, **Spring Boot 4.2.0**
- **Spring Web MVC + Thymeleaf** (дружественный веб-интерфейс)
- **REST API** (`/api/...`) + файл тестовых запросов `requests.http`
- **Spring Data JPA (Hibernate)** + **PostgreSQL 16**
- **Jakarta Bean Validation** (проверка корректности всех вводимых полей)
- **XML-документация** (`docs/documentation.xml` + `docs/documentation.xsl`) и **Javadoc**

## Структура базы данных (9 связных таблиц)

1. `car_brands` (`/brands`) — марки автомобилей
2. `car_models` (`/models`) — модели и поколения автомобилей
3. `cars` (`/cars`) — реестр автомобилей (VIN, госномер, год, пробег)
4. `car_inspections` (`/inspections`) — журнал диагностических осмотров
5. `part_categories` (`/categories`) — категории узлов и запчастей
6. `wear_norms` (`/wear-norms`) — нормативы предельного износа и пробега
7. `parts` (`/parts`) — складской каталог автозапчастей
8. `part_compatibility` (`/compatibility`) — матрица совместимости запчастей и моделей (`M:M`)
9. `inspection_parts` (`/inspection-parts`) — дефектовочные ведомости

## Запуск в Visual Studio Code (Windows / Linux)

### Шаг 1. Подготовка PostgreSQL

Выберите один из двух способов:

**Вариант А — локальный PostgreSQL (через pgAdmin 4 или psql):**
1. Создайте базу данных `car_service` в pgAdmin 4 (или используйте вашу существующую БД с этими же 9 таблицами).
2. Если таблицы ещё не созданы — откройте Query Tool в pgAdmin 4 для базы `car_service` и выполните скрипт `database/init.sql`.
3. При необходимости обновите логин, пароль и имя БД в файле `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/car_service?currentSchema=car_service,public
   spring.datasource.username=postgres
   spring.datasource.password=ВАШ_ПАРОЛЬ
   ```

**Вариант Б — запуск PostgreSQL через Docker Compose:**
```bash
docker compose -f docker/compose.yaml up -d --wait
```
Скрипт `database/init.sql` выполнится автоматически при первом старте контейнера.

### Шаг 2. Открытие и запуск в VS Code

1. Откройте папку `car-service-crud` в **Visual Studio Code**.
2. Установите рекомендуемые расширения (VS Code предложит их автоматически из `.vscode/extensions.json`):
   - **Extension Pack for Java** (`vscjava.vscode-java-pack`)
   - **Spring Boot Extension Pack** (`vmware.vscode-boot-dev-pack`)
   - **REST Client** (`humao.rest-client`) — для запуска `requests.http`
3. Убедитесь, что установлен **JDK 21** (`java -version`).
4. Запустите приложение одним из способов:
   - В терминале VS Code (Windows PowerShell):
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - Или на Linux / Debian:
     ```bash
     ./mvnw spring-boot:run
     ```
   - Или нажмите **F5** (настроено в `.vscode/launch.json`).
5. Откройте в браузере: **http://localhost:8080**

## Документация (XML и Javadoc)

- **XML-документация проекта:** `docs/documentation.xml` (содержит описание архитектуры, всех 9 таблиц БД, пакетов, классов, методов, правил валидации и маршрутов; подключена таблица стилей `docs/documentation.xsl`).
- **Генерация HTML Javadoc:**
  ```powershell
  .\mvnw.cmd javadoc:javadoc
  ```
  Результат появится в `target/reports/apidocs/index.html`.

## Прикладной модуль подбора запчастей и расчёта сметы (`/selection`)

Помимо полного CRUD по всем 9 таблицам, в проекте реализован Java-сервис `PartSelectionService`:

- **Автоматический подбор запчастей (`GET/POST /selection`, `POST /api/selection/recommend`):** по выбранной модели автомобиля, категории узла и измеренному проценту износа система находит норматив в `wear_norms` (либо использует порог по умолчанию 75%), определяет срочность замены (`Норма`, `Плановая` от 70% порога, `Критическая` от 100% порога) и сортирует совместимые запчасти из `part_compatibility` по приоритету *наличие → OEM → минимальная цена*.
- **Расчёт дефектовочной сметы (`GET /selection?inspectionId=1`, `GET /api/selection/estimate/{id}`):** суммирует стоимость рекомендованных запчастей для критических и плановых позиций выбранного осмотра, отдельно выделяет критическую сумму и показывает количество позиций в дефиците на складе.

## Автоматическое тестирование (JUnit 5 + Mockito)

Запуск всех тестов (не требует запущенного PostgreSQL):

```powershell
.\mvnw.cmd test
```

Набор тестов сгруппирован по модулям:

| Класс теста | Что проверяет |
|---|---|
| `ValidationTests` | Валидация всех 10 DTO-форм, граничные значения (VIN 16/17/18 символов, год 1949/1950/2030/2031, износ 0%/100%/100.01%, отрицательные пробег/цена/остаток, допустимые статусы срочности) |
| `CarBrandServiceTest` | CRUD марок, обрезка пробелов, регистронезависимый запрет дубликатов, поиск, ошибка 404 |
| `CarServiceTest` | Нормализация VIN/госномера, защита от дубликатов VIN и госномера, ошибка 404 |
| `PartServiceTest` | Нормализация OEM-артикула, защита от дубликатов, ошибка 404 |
| `PartSelectionServiceTest` | Пороги срочности, fallback на стандартный норматив 75%, сортировка OEM/аналогов и наличия, расчёт сметы ремонта и подсчёт дефицита |
| `GlobalRestExceptionHandlerTest` | Преобразование исключений в корректные HTTP-статусы 404 и 409 |

## Загрузка на GitHub

```bash
git init
git add .
git commit -m "Initial commit: Spring MVC CRUD for car_service PostgreSQL database"
git branch -M main
git remote add origin https://github.com/<ВАШ_ЛОГИН>/car-service-crud.git
git push -u origin main
```
