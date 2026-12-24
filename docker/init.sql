CREATE TABLE IF NOT EXISTS public.suppliers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    country VARCHAR(50) NOT NULL,
    inn VARCHAR(20) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS public.purchase_orders (
    id SERIAL PRIMARY KEY,
    supplier_id INT NOT NULL REFERENCES public.suppliers(id) ON DELETE RESTRICT,
    status VARCHAR(20) NOT NULL CHECK (status IN ('NEW', 'APPROVED', 'COMPLETED', 'CANCELLED')),
    total_amount NUMERIC(12, 2) NOT NULL CHECK (total_amount >= 0),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS public.payments (
    id SERIAL PRIMARY KEY,
    account_id INT NOT NULL,
    order_id INT REFERENCES public.purchase_orders(id) ON DELETE SET NULL,
    amount NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('SUCCESS', 'PENDING', 'FAILED')),
    payment_date TIMESTAMP NOT NULL
);

INSERT INTO public.suppliers (id, name, country, inn) VALUES
    (1, 'ООО "ТехноСнаб"', 'Россия', '7701000001'),
    (2, 'ООО "Вектор"', 'Беларусь', '1902000002'),
    (3, 'ООО "Вектор"', 'Россия', '7703000003'),
    (4, 'ЗАО "БелЛогистик"', 'Беларусь', '1904000004'),
    (5, 'ООО "Альфа-Трейд"', 'Казахстан', '0505000005'),
    (6, 'ИП Смирнов А.В.', 'Россия', '7706000006')
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('public.suppliers', 'id'), 6);

INSERT INTO public.purchase_orders (id, supplier_id, status, total_amount, created_at) VALUES
    (101, 1, 'COMPLETED', 320000.00, '2026-12-01 10:15:00'),
    (102, 1, 'APPROVED',  250000.00, '2026-12-10 14:30:00'),
    (103, 1, 'CANCELLED', 180000.00, '2026-12-15 09:00:00'),
    (104, 2, 'COMPLETED', 450000.00, '2026-12-05 11:20:00'),
    (105, 2, 'NEW',       120000.00, '2026-12-20 16:45:00'),
    (106, 2, 'CANCELLED',  90000.00, '2026-12-21 12:10:00'),
    (107, 3, 'APPROVED',  600000.00, '2026-12-18 17:00:00'),
    (108, 3, 'CANCELLED',  75000.00, '2026-12-02 08:50:00'),
    (109, 1, 'NEW',       110000.00, '2026-12-23 11:00:00')
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('public.purchase_orders', 'id'), 109);

INSERT INTO public.payments (id, account_id, order_id, amount, status, payment_date) VALUES
    (1, 5001, 101, 150000.00, 'SUCCESS', '2026-12-02 12:00:00'),
    (2, 5001, 101, 170000.00, 'SUCCESS', '2026-12-03 15:30:00'),
    (3, 5001, 102, 170000.00, 'SUCCESS', '2026-12-11 09:10:00'),
    (4, 5002, 104, 300000.00, 'SUCCESS', '2026-12-06 10:00:00'),
    (5, 5002, 104, 150000.00, 'SUCCESS', '2026-12-07 14:20:00'),
    (6, 5002, 105, 120000.00, 'FAILED',  '2026-12-20 17:05:00'),
    (7, 5003, 107, 600000.00, 'SUCCESS', '2026-12-19 11:45:00'),
    (8, 5003, NULL, 50000.00, 'PENDING', '2026-12-22 18:00:00')
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('public.payments', 'id'), 8);
