-- Pedidos de exemplo (dependem dos users e products ja inseridos)
INSERT INTO orders (user_id, status, total_amount, notes, created_at, updated_at)
SELECT 1, 'COMPLETED', 5129.80, 'Entrega expressa', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM orders WHERE user_id = 1 AND total_amount = 5129.80);

INSERT INTO orders (user_id, status, total_amount, notes, created_at, updated_at)
SELECT 2, 'PENDING', 349.90, 'Retirada na loja', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM orders WHERE user_id = 2 AND total_amount = 349.90);

INSERT INTO orders (user_id, status, total_amount, notes, created_at, updated_at)
SELECT 3, 'PROCESSING', 2199.90, 'Presente - embrulhar', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM orders WHERE user_id = 3 AND total_amount = 2199.90);
