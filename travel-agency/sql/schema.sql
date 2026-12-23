-- Сначала создайте базу travel_agency, потом откройте в ней Query Tool
-- и выполните этот файл целиком.
-- ВНИМАНИЕ: при повторном запуске таблицы создаются заново, старые данные удаляются.

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS clients;
DROP TABLE IF EXISTS managers;
DROP TABLE IF EXISTS tours;

CREATE TABLE clients (
    id        SERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone     VARCHAR(20)  NOT NULL UNIQUE,
    email     VARCHAR(100) NOT NULL
);

CREATE TABLE managers (
    id        SERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone     VARCHAR(20)  NOT NULL UNIQUE,
    position  VARCHAR(50)  NOT NULL
);

CREATE TABLE tours (
    id          SERIAL PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    country     VARCHAR(50)  NOT NULL,
    tour_type   VARCHAR(20)  NOT NULL CHECK (tour_type IN ('BEACH', 'EXCURSION', 'MOUNTAIN')),
    start_date  DATE         NOT NULL,
    days        INT          NOT NULL CHECK (days > 0),
    base_price  BIGINT       NOT NULL CHECK (base_price > 0),
    free_places INT          NOT NULL CHECK (free_places >= 0)
);

CREATE TABLE bookings (
    id               SERIAL PRIMARY KEY,
    client_id        INT    NOT NULL REFERENCES clients(id),
    tour_id          INT    NOT NULL REFERENCES tours(id),
    manager_id       INT    NOT NULL REFERENCES managers(id),
    people_count     INT    NOT NULL CHECK (people_count > 0),
    price_per_person BIGINT NOT NULL,
    discount_percent INT    NOT NULL DEFAULT 0,
    status           VARCHAR(20) NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'PAID', 'CANCELLED')),
    booking_date     DATE   NOT NULL DEFAULT CURRENT_DATE
);

-- Примерные данные (люди и телефоны вымышленные)
INSERT INTO clients (full_name, phone, email) VALUES
('Ахметова Айгерим', '+77000000001', 'aigerim@example.com'),
('Серикбаев Данияр', '+77000000002', 'daniyar@example.com'),
('Ким Виктория',     '+77000000003', 'vika@example.com'),
('Нурланов Тимур',   '+77000000004', 'timur@example.com'),
('Иванова Мария',    '+77000000005', 'maria@example.com');

INSERT INTO managers (full_name, phone, position) VALUES
('Оспанова Динара', '+77000000101', 'Старший менеджер'),
('Ли Александр',    '+77000000102', 'Менеджер');

INSERT INTO tours (title, country, tour_type, start_date, days, base_price, free_places) VALUES
('Отдых в Анталье',        'Турция',    'BEACH',     '2027-06-10', 8,  320000, 18),
('Пляжи Актау',            'Казахстан', 'BEACH',     '2027-07-05', 6,  150000, 20),
('Древний Туркестан',      'Казахстан', 'EXCURSION', '2027-04-15', 3,  70000,  23),
('Самарканд и Бухара',     'Узбекистан','EXCURSION', '2027-05-01', 5,  140000, 15),
('Чарын и Кольсай',        'Казахстан', 'MOUNTAIN',  '2027-05-20', 2,  45000,  12),
('Поход на Большое Алматинское озеро', 'Казахстан', 'MOUNTAIN', '2027-06-01', 1, 20000, 10);

INSERT INTO bookings (client_id, tour_id, manager_id, people_count, price_per_person, discount_percent, status, booking_date) VALUES
(1, 1, 1, 2, 330000, 0, 'PAID', '2026-12-10'),
(2, 3, 2, 2, 85000,  0, 'NEW',  '2026-12-15'),
(1, 5, 1, 3, 65000,  0, 'PAID', '2026-12-18');
