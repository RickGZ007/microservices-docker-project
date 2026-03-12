INSERT INTO products (name, description, price, stock, category, sku, created_at, updated_at)
SELECT 'Notebook Pro', 'Notebook de alto desempenho 16GB RAM', 4999.90, 50, 'Eletrônicos', 'NOTE-001', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'NOTE-001');

INSERT INTO products (name, description, price, stock, category, sku, created_at, updated_at)
SELECT 'Mouse Ergonômico', 'Mouse sem fio com design ergonômico', 129.90, 200, 'Periféricos', 'MOUS-002', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'MOUS-002');

INSERT INTO products (name, description, price, stock, category, sku, created_at, updated_at)
SELECT 'Teclado Mecânico', 'Teclado mecânico RGB switches blue', 349.90, 100, 'Periféricos', 'TECL-003', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'TECL-003');

INSERT INTO products (name, description, price, stock, category, sku, created_at, updated_at)
SELECT 'Monitor 4K', 'Monitor 27 polegadas 4K IPS', 2199.90, 30, 'Eletrônicos', 'MONI-004', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'MONI-004');

INSERT INTO products (name, description, price, stock, category, sku, created_at, updated_at)
SELECT 'Headset Gamer', 'Headset surround 7.1 com microfone', 499.90, 75, 'Áudio', 'HEAD-005', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'HEAD-005');
