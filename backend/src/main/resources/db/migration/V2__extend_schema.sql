-- ==========================================
-- V2: расширение схемы под функциональность приложения
-- ==========================================

-- История этапов: фиксируем, с какого этапа сделка была переведена
ALTER TABLE deal_stage_history
    ADD COLUMN from_stage_id INT REFERENCES deal_stages(id);

-- Период плана должен быть корректным
ALTER TABLE sales_plans
    ADD CONSTRAINT chk_sales_plans_period CHECK (end_date >= start_date);

-- Дополнительные виды KPI (FR-8: выручка, кол-во сделок, конверсия, средний чек)
INSERT INTO kpi_types (code, name) VALUES
('AVG_CHECK', 'Средний чек, р.'),
('NEW_DEALS', 'Количество новых сделок, шт.')
ON CONFLICT (code) DO NOTHING;

-- Индексы для типовых выборок
CREATE INDEX IF NOT EXISTS idx_deals_created ON deals(created_date);
CREATE INDEX IF NOT EXISTS idx_deal_history_deal ON deal_stage_history(deal_id);
CREATE INDEX IF NOT EXISTS idx_sales_plans_manager_period ON sales_plans(manager_id, start_date, end_date);
CREATE INDEX IF NOT EXISTS idx_kpi_results_manager ON kpi_results(manager_id, period_start);
