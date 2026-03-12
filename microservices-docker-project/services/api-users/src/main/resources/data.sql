INSERT INTO users (name, email, role, created_at, updated_at)
SELECT 'Alice Silva', 'alice@example.com', 'ADMIN', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'alice@example.com');

INSERT INTO users (name, email, role, created_at, updated_at)
SELECT 'Bob Santos', 'bob@example.com', 'CUSTOMER', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'bob@example.com');

INSERT INTO users (name, email, role, created_at, updated_at)
SELECT 'Carol Lima', 'carol@example.com', 'CUSTOMER', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'carol@example.com');
