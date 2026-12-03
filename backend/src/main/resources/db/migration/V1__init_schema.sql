-- ==========================================
-- СПРАВОЧНЫЕ ТАБЛИЦЫ (Нормативно-справочные данные)
-- ==========================================

-- Роли пользователей
CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Подразделения
CREATE TABLE departments (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Этапы сделок (Воронка продаж)
CREATE TABLE deal_stages (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    order_index INT NOT NULL,
    is_final BOOLEAN NOT NULL DEFAULT FALSE,
    is_success BOOLEAN NOT NULL DEFAULT FALSE
);

-- Виды показателей для планов
CREATE TABLE kpi_types (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
);

-- Пользователи системы
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(100),
    role_id INT NOT NULL REFERENCES roles(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Менеджеры по продажам
CREATE TABLE managers (
    id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES users(id),
    department_id INT REFERENCES departments(id),
    position VARCHAR(100),
    hire_date DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Клиенты
CREATE TABLE clients (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    unp VARCHAR(20) UNIQUE,
    contact_info VARCHAR(255),
    manager_id INT REFERENCES managers(id)
);

-- ==========================================
-- ОПЕРАТИВНЫЕ ТАБЛИЦЫ
-- ==========================================

-- Сделки
CREATE TABLE deals (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    client_id INT NOT NULL REFERENCES clients(id),
    manager_id INT NOT NULL REFERENCES managers(id),
    stage_id INT NOT NULL REFERENCES deal_stages(id),
    amount NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    created_date DATE NOT NULL,
    closed_date DATE
);

-- История изменения этапов сделок
CREATE TABLE deal_stage_history (
    id SERIAL PRIMARY KEY,
    deal_id INT NOT NULL REFERENCES deals(id),
    stage_id INT NOT NULL REFERENCES deal_stages(id),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    changed_by_user_id INT REFERENCES users(id),
    comment VARCHAR(500)
);

-- Планы продаж
CREATE TABLE sales_plans (
    id SERIAL PRIMARY KEY,
    manager_id INT NOT NULL REFERENCES managers(id),
    kpi_type_id INT NOT NULL REFERENCES kpi_types(id),
    plan_value NUMERIC(14,2) NOT NULL CHECK (plan_value > 0),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL
);

-- Результаты расчёта показателей (KPI)
CREATE TABLE kpi_results (
    id SERIAL PRIMARY KEY,
    manager_id INT NOT NULL REFERENCES managers(id),
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    revenue NUMERIC(14,2) DEFAULT 0,
    won_count INT DEFAULT 0,
    avg_check NUMERIC(14,2) DEFAULT 0,
    conversion NUMERIC(5,2) DEFAULT 0,
    plan_value NUMERIC(14,2),
    plan_percent NUMERIC(5,2),
    deviation NUMERIC(14,2),
    calculated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    calculated_by_user_id INT REFERENCES users(id)
);

-- ==========================================
-- ИНДЕКСЫ ДЛЯ УСКОРЕНИЯ (Требование PERF-1)
-- ==========================================
CREATE INDEX idx_deals_manager_closed ON deals(manager_id, closed_date);
CREATE INDEX idx_deals_stage ON deals(stage_id);

-- ==========================================
-- НАЧАЛЬНОЕ НАПОЛНЕНИЕ СПРАВОЧНИКОВ (Таблица 3.3)
-- ==========================================

INSERT INTO roles (name) VALUES 
('ADMIN'), 
('HEAD'), 
('MANAGER');

INSERT INTO departments (name) VALUES 
('Отдел корпоративных продаж'), 
('Отдел розничных продаж');

INSERT INTO deal_stages (name, order_index, is_final, is_success) VALUES 
('Квалификация', 1, FALSE, FALSE),
('Коммерческое предложение', 2, FALSE, FALSE),
('Переговоры', 3, FALSE, FALSE),
('Успешно закрыта', 4, TRUE, TRUE),
('Проиграна', 5, TRUE, FALSE);

INSERT INTO kpi_types (code, name) VALUES 
('REVENUE', 'Выручка, р.'),
('WON_COUNT', 'Количество успешных сделок, шт.'),
('CONVERSION', 'Конверсия, %');