-- Инициализация базы данных автосервиса и подбора автозапчастей (3НФ, 9 связных таблиц)
CREATE SCHEMA IF NOT EXISTS car_service;
SET search_path TO car_service, public;

CREATE TABLE IF NOT EXISTS car_brands (
    brand_id SERIAL PRIMARY KEY,
    brand_name VARCHAR(50) NOT NULL UNIQUE,
    country_origin VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS car_models (
    model_id SERIAL PRIMARY KEY,
    brand_id INT NOT NULL REFERENCES car_brands(brand_id) ON DELETE RESTRICT,
    model_name VARCHAR(50) NOT NULL,
    generation VARCHAR(30),
    body_type VARCHAR(30) NOT NULL DEFAULT 'Седан',
    CONSTRAINT uq_car_models_brand_name_gen UNIQUE (brand_id, model_name, generation)
);

CREATE TABLE IF NOT EXISTS cars (
    vin CHAR(17) PRIMARY KEY,
    model_id INT NOT NULL REFERENCES car_models(model_id) ON DELETE RESTRICT,
    license_plate VARCHAR(15) NOT NULL UNIQUE,
    production_year INT NOT NULL CHECK (production_year BETWEEN 1950 AND 2030),
    current_mileage INT NOT NULL DEFAULT 0 CHECK (current_mileage >= 0)
);

CREATE TABLE IF NOT EXISTS car_inspections (
    inspection_id SERIAL PRIMARY KEY,
    vin CHAR(17) NOT NULL REFERENCES cars(vin) ON DELETE CASCADE,
    inspection_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    odometer_value INT NOT NULL CHECK (odometer_value >= 0),
    inspector_fio VARCHAR(100) NOT NULL,
    general_verdict TEXT
);

CREATE TABLE IF NOT EXISTS part_categories (
    category_id SERIAL PRIMARY KEY,
    category_name VARCHAR(80) NOT NULL UNIQUE,
    system_type VARCHAR(50) NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS wear_norms (
    norm_id SERIAL PRIMARY KEY,
    category_id INT NOT NULL REFERENCES part_categories(category_id) ON DELETE CASCADE,
    model_id INT NOT NULL REFERENCES car_models(model_id) ON DELETE CASCADE,
    max_safe_wear_pct NUMERIC(5,2) NOT NULL CHECK (max_safe_wear_pct BETWEEN 0 AND 100),
    recommended_replace_km INT NOT NULL CHECK (recommended_replace_km > 0),
    CONSTRAINT uq_wear_norms_cat_model UNIQUE (category_id, model_id)
);

CREATE TABLE IF NOT EXISTS parts (
    part_id SERIAL PRIMARY KEY,
    article_oem VARCHAR(40) NOT NULL UNIQUE,
    category_id INT NOT NULL REFERENCES part_categories(category_id) ON DELETE RESTRICT,
    part_name VARCHAR(120) NOT NULL,
    manufacturer_brand VARCHAR(60) NOT NULL,
    unit_price NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0),
    stock_quantity INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0)
);

CREATE TABLE IF NOT EXISTS part_compatibility (
    compatibility_id SERIAL PRIMARY KEY,
    part_id INT NOT NULL REFERENCES parts(part_id) ON DELETE CASCADE,
    model_id INT NOT NULL REFERENCES car_models(model_id) ON DELETE CASCADE,
    is_oem BOOLEAN NOT NULL DEFAULT FALSE,
    installation_notes VARCHAR(150),
    CONSTRAINT uq_part_compatibility_part_model UNIQUE (part_id, model_id)
);

CREATE TABLE IF NOT EXISTS inspection_parts (
    record_id SERIAL PRIMARY KEY,
    inspection_id INT NOT NULL REFERENCES car_inspections(inspection_id) ON DELETE CASCADE,
    category_id INT NOT NULL REFERENCES part_categories(category_id) ON DELETE RESTRICT,
    measured_wear_pct NUMERIC(5,2) NOT NULL CHECK (measured_wear_pct BETWEEN 0 AND 100),
    recommended_part_id INT REFERENCES parts(part_id) ON DELETE SET NULL,
    replacement_urgency VARCHAR(30) NOT NULL DEFAULT 'Норма'
        CHECK (replacement_urgency IN ('Норма', 'Плановая', 'Критическая')),
    CONSTRAINT uq_inspection_parts_insp_cat UNIQUE (inspection_id, category_id)
);

-- 1. Марки (brand_id: 1=Toyota, 2=Volkswagen, 3=Lada, 4=Kia)
INSERT INTO car_brands (brand_name, country_origin) VALUES
    ('Toyota', 'Япония'),
    ('Volkswagen', 'Германия'),
    ('Lada', 'Россия'),
    ('Kia', 'Южная Корея')
ON CONFLICT (brand_name) DO NOTHING;

-- 2. Модели (model_id: 1=Camry, 2=RAV4, 3=Polo, 4=Vesta, 5=Rio)
INSERT INTO car_models (brand_id, model_name, generation, body_type) VALUES
    (1, 'Camry', 'XV70', 'Седан'),
    (1, 'RAV4', 'XA50', 'Кроссовер'),
    (2, 'Polo', 'VI', 'Лифтбек'),
    (3, 'Vesta', 'NG', 'Универсал'),
    (4, 'Rio', 'IV', 'Седан')
ON CONFLICT DO NOTHING;

-- 3. Автомобили
INSERT INTO cars (vin, model_id, license_plate, production_year, current_mileage) VALUES
    ('JTNB11HK303012345', 1, 'А123ВС159', 2020, 84500),
    ('JTMW43FV90D045678', 2, 'В555ОР159', 2022, 47300),
    ('WVWZZZ6RZHY054321', 3, 'Е456КХ159', 2021, 61200),
    ('XTAGFL110NY198765', 4, 'М789ОР159', 2023, 32400),
    ('Z94C241BBMR246810', 5, 'Т321АВ159', 2021, 95800)
ON CONFLICT (vin) DO NOTHING;

-- 5. Категории узлов (category_id: 1=Колодки, 2=Диски, 3=Стойки, 4=Свечи, 5=Фильтр воздушный)
INSERT INTO part_categories (category_name, system_type, description) VALUES
    ('Тормозные колодки передние', 'Тормозная система', 'Фрикционные накладки передней оси'),
    ('Тормозные диски передние', 'Тормозная система', 'Вентилируемые тормозные диски передней оси'),
    ('Стойки стабилизатора', 'Подвеска', 'Элементы поперечной устойчивости подвески'),
    ('Свечи зажигания', 'Двигатель', 'Иридиевые или никелевые свечи зажигания'),
    ('Фильтр воздушный', 'Двигатель', 'Элемент очистки поступающего воздуха')
ON CONFLICT (category_name) DO NOTHING;

-- 6. Нормативы износа для всех моделей
INSERT INTO wear_norms (category_id, model_id, max_safe_wear_pct, recommended_replace_km) VALUES
    (1, 1, 75.00, 40000),
    (2, 1, 80.00, 80000),
    (4, 1, 80.00, 90000),
    (1, 2, 75.00, 35000),
    (2, 2, 80.00, 75000),
    (4, 2, 80.00, 90000),
    (5, 2, 85.00, 15000),
    (1, 3, 75.00, 35000),
    (4, 3, 80.00, 60000),
    (5, 3, 85.00, 15000),
    (3, 4, 70.00, 50000),
    (1, 4, 75.00, 30000),
    (5, 4, 85.00, 15000),
    (4, 5, 80.00, 60000),
    (1, 5, 75.00, 35000),
    (5, 5, 85.00, 15000)
ON CONFLICT DO NOTHING;

-- 7. Каталог запчастей (part_id: 1..15)
INSERT INTO parts (article_oem, category_id, part_name, manufacturer_brand, unit_price, stock_quantity) VALUES
    ('04465-33480', 1, 'Колодки тормозные передние Toyota OEM', 'Toyota', 7850.00, 12),
    ('GDB3674', 1, 'Колодки тормозные передние TRW', 'TRW', 4900.00, 18),
    ('43512-33140', 2, 'Диск тормозной передний Toyota OEM', 'Toyota', 11200.00, 6),
    ('6RU698151A', 1, 'Колодки тормозные передние VAG', 'VAG', 5400.00, 9),
    ('8450032650', 3, 'Стойка стабилизатора Lada Vesta', 'Lada', 1450.00, 25),
    ('18846-10060', 4, 'Свеча зажигания иридиевая Hyundai/Kia', 'NGK', 1650.00, 32),
    ('90919-01275', 4, 'Свеча зажигания иридиевая Toyota SC16HR11', 'Denso', 1890.00, 20),
    ('IK16TT', 4, 'Свеча зажигания Iridium TT аналог', 'Denso', 1290.00, 14),
    ('04465-42200', 1, 'Колодки тормозные передние RAV4 XA50 OEM', 'Toyota', 8200.00, 10),
    ('P83166', 1, 'Колодки тормозные передние Brembo RAV4', 'Brembo', 5650.00, 7),
    ('17801-25020', 5, 'Фильтр воздушный двигателя Toyota OEM', 'Toyota', 2350.00, 15),
    ('LX4535', 5, 'Фильтр воздушный двигателя Mahle', 'Mahle', 1390.00, 22),
    ('04E905612C', 4, 'Свеча зажигания VAG 1.6 CWVA', 'Bosch', 1150.00, 16),
    ('21080-3501090', 1, 'Колодки тормозные передние Lada Vesta', 'ТД ОАТ', 1690.00, 30),
    ('58101-H0A10', 1, 'Колодки тормозные передние Kia Rio IV', 'Sangsin', 2750.00, 19)
ON CONFLICT (article_oem) DO NOTHING;

-- 8. Матрица совместимости (покрывает все 5 моделей и все 5 категорий)
INSERT INTO part_compatibility (part_id, model_id, is_oem, installation_notes) VALUES
    -- Toyota Camry XV70 (model_id = 1)
    (1, 1, TRUE, 'Оригинальный комплект для Camry XV70'),
    (2, 1, FALSE, 'Аналог TRW, требуется проверка датчика износа'),
    (3, 1, TRUE, 'Замена производится парой на передней оси'),
    (7, 1, TRUE, 'Штатная иридиевая свеча Denso для 2.0/2.5'),
    (8, 1, FALSE, 'Универсальный иридиевый аналог Denso TT'),
    (11, 1, TRUE, 'Оригинальный воздушный фильтр TNGA'),
    (12, 1, FALSE, 'Аналог Mahle для моторов A25A / M20A'),
    -- Toyota RAV4 XA50 (model_id = 2)
    (9, 2, TRUE, 'Оригинальные передние колодки RAV4 XA50'),
    (10, 2, FALSE, 'Керамический аналог Brembo для RAV4'),
    (3, 2, TRUE, 'Совместимый передний тормозной диск 305 мм'),
    (7, 2, TRUE, 'Оригинальная свеча Denso для RAV4 XA50'),
    (8, 2, FALSE, 'Иридиевый аналог Denso TT'),
    (11, 2, TRUE, 'Оригинальный воздушный фильтр RAV4 XA50'),
    (12, 2, FALSE, 'Аналог Mahle, замена каждые 15 000 км'),
    -- Volkswagen Polo VI (model_id = 3)
    (4, 3, TRUE, 'Подходит для тормозных дисков 256 мм'),
    (13, 3, TRUE, 'Момент затяжки 25 Нм'),
    -- Lada Vesta NG (model_id = 4)
    (5, 4, TRUE, 'Штатная стойка стабилизатора Vesta NG'),
    (14, 4, TRUE, 'Передние колодки для тормозной системы TRW/Lucas'),
    -- Kia Rio IV (model_id = 5)
    (6, 5, TRUE, 'Момент затяжки 25 Нм'),
    (15, 5, FALSE, 'Корейский аналог Hi-Q для Rio IV / Solaris II')
ON CONFLICT DO NOTHING;

-- 4. Осмотры
INSERT INTO car_inspections (vin, inspection_date, odometer_value, inspector_fio, general_verdict) VALUES
    ('JTNB11HK303012345', '2026-10-12 10:30:00', 84500, 'Смирнов Алексей Петрович', 'Требуется замена передних колодок'),
    ('WVWZZZ6RZHY054321', '2026-10-18 14:15:00', 61200, 'Кузнецов Дмитрий Олегович', 'Плановое ТО пройдено, критических дефектов нет'),
    ('XTAGFL110NY198765', '2026-11-02 09:00:00', 32400, 'Смирнов Алексей Петрович', 'Обнаружен стук в стойках стабилизатора'),
    ('Z94C241BBMR246810', '2026-11-15 16:45:00', 95800, 'Волкова Мария Сергеевна', 'Рекомендована плановая замена свечей зажигания');

-- 9. Дефектовка
INSERT INTO inspection_parts (inspection_id, category_id, measured_wear_pct, recommended_part_id, replacement_urgency) VALUES
    (1, 1, 88.50, 1, 'Критическая'),
    (1, 2, 55.00, 3, 'Плановая'),
    (2, 1, 35.00, 4, 'Норма'),
    (3, 3, 100.00, 5, 'Критическая'),
    (4, 4, 85.00, 6, 'Плановая')
ON CONFLICT DO NOTHING;
