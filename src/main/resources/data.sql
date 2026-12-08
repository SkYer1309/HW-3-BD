-- Таблица пользователей
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    username VARCHAR(255),
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL
);

-- Таблица продуктов
CREATE TABLE IF NOT EXISTS products (
    id UUID PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL
);

-- Таблица транзакций
CREATE TABLE IF NOT EXISTS transactions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    product_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    amount BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Пользователи (MERGE = вставит только если нет)
MERGE INTO users (id, username, first_name, last_name) KEY(id) VALUES
('cd515076-5d8a-44be-930e-8d4fcb79f42d', 'quintin.deckow', 'Rolf', 'Bogisich'),
('2b65c4a6-29cc-4357-a834-cc44c6ecad9f', 'test.user1', 'Rolf', 'Reynolds'),
('c344c4ca-a29c-4ef0-9e95-db77825de11a', 'test.user2', 'Eliz', 'Rolfson'),
('f37b8a88-3cd5-4976-9f74-2b2f1f105da6', 'sheron.berge', 'Ernest', 'Sporer'),
('e61cc8e6-f3e2-4d8c-9a58-a379f9205a4e', 'antione.nolan', 'Luz', 'King');

-- Продукты
MERGE INTO products (id, type, name) KEY(id) VALUES
('11111111-1111-1111-1111-111111111111', 'DEBIT', 'Дебетовая карта'),
('22222222-2222-2222-2222-222222222222', 'SAVING', 'Накопительный счет'),
('33333333-3333-3333-3333-333333333333', 'INVEST', 'Инвестиционный счет'),
('44444444-4444-4444-4444-444444444444', 'CREDIT', 'Кредит');

-- Транзакции (только если пользователь ещё не имеет транзакций)
INSERT INTO transactions (id, user_id, product_id, type, amount)
SELECT RANDOM_UUID(), 'cd515076-5d8a-44be-930e-8d4fcb79f42d', '11111111-1111-1111-1111-111111111111', 'DEPOSIT', 50000
WHERE NOT EXISTS (SELECT 1 FROM transactions WHERE user_id = 'cd515076-5d8a-44be-930e-8d4fcb79f42d');

INSERT INTO transactions (id, user_id, product_id, type, amount)
SELECT RANDOM_UUID(), 'cd515076-5d8a-44be-930e-8d4fcb79f42d', '22222222-2222-2222-2222-222222222222', 'DEPOSIT', 15000
WHERE NOT EXISTS (SELECT 1 FROM transactions WHERE user_id = 'cd515076-5d8a-44be-930e-8d4fcb79f42d' AND product_id = '22222222-2222-2222-2222-222222222222');

INSERT INTO transactions (id, user_id, product_id, type, amount)
SELECT RANDOM_UUID(), 'cd515076-5d8a-44be-930e-8d4fcb79f42d', '11111111-1111-1111-1111-111111111111', 'WITHDRAW', 5000
WHERE NOT EXISTS (SELECT 1 FROM transactions WHERE user_id = 'cd515076-5d8a-44be-930e-8d4fcb79f42d' AND type = 'WITHDRAW');