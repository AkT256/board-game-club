INSERT INTO categories (name)
SELECT 'Экономические' WHERE EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM categories WHERE lower(name) = lower('Экономические'));

INSERT INTO categories (name)
SELECT 'Карточные' WHERE EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM categories WHERE lower(name) = lower('Карточные'));

INSERT INTO categories (name)
SELECT 'Для компании' WHERE EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM categories WHERE lower(name) = lower('Для компании'));

INSERT INTO categories (name)
SELECT 'На ловкость' WHERE EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM categories WHERE lower(name) = lower('На ловкость'));

INSERT INTO categories (name)
SELECT 'Логические' WHERE EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM categories WHERE lower(name) = lower('Логические'));

INSERT INTO board_games (title, category_id, min_players, max_players, duration_minutes, description)
SELECT 'Монополия', id, 2, 8, 90, 'Покупка недвижимости, строительство и торговля.' FROM categories
WHERE lower(name) = lower('Экономические') AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM board_games WHERE lower(title) = lower('Монополия'));

INSERT INTO board_games (title, category_id, min_players, max_players, duration_minutes, description)
SELECT 'UNO', id, 2, 10, 30, 'Карточная игра, в которой нужно первым избавиться от карт.' FROM categories
WHERE lower(name) = lower('Карточные') AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM board_games WHERE lower(title) = lower('UNO'));

INSERT INTO board_games (title, category_id, min_players, max_players, duration_minutes, description)
SELECT 'Диксит', id, 3, 6, 30, 'Игра на ассоциации с иллюстрированными картами.' FROM categories
WHERE lower(name) = lower('Для компании') AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM board_games WHERE lower(title) = lower('Диксит'));

INSERT INTO board_games (title, category_id, min_players, max_players, duration_minutes, description)
SELECT 'Мафия', id, 6, 12, 60, 'Ролевая игра с обсуждением и голосованием.' FROM categories
WHERE lower(name) = lower('Для компании') AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM board_games WHERE lower(title) = lower('Мафия'));

INSERT INTO board_games (title, category_id, min_players, max_players, duration_minutes, description)
SELECT 'Дженга', id, 2, 8, 20, 'Игроки по очереди вытаскивают блоки из башни.' FROM categories
WHERE lower(name) = lower('На ловкость') AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM board_games WHERE lower(title) = lower('Дженга'));

INSERT INTO board_games (title, category_id, min_players, max_players, duration_minutes, description)
SELECT 'Шахматы', id, 2, 2, 60, 'Настольная игра для двух игроков.' FROM categories
WHERE lower(name) = lower('Логические') AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player')
AND EXISTS (SELECT 1 FROM user_accounts WHERE username = 'organizer')
AND (EXISTS (SELECT 1 FROM user_accounts WHERE username = 'admin' AND email = 'admin@example.test')
    OR EXISTS (SELECT 1 FROM user_accounts WHERE username = 'player' AND email = 'player@example.test')
    OR EXISTS (SELECT 1 FROM board_games WHERE title = 'Колонизаторы' AND description = 'Развивайте поселения, обменивайтесь ресурсами и стройте дороги.'))
AND NOT EXISTS (SELECT 1 FROM board_games WHERE lower(title) = lower('Шахматы'));

UPDATE user_accounts SET email = 'admin@clubmail.test'
WHERE username = 'admin' AND email = 'admin@example.test';

UPDATE user_accounts SET email = 'organizer@clubmail.test'
WHERE username = 'organizer' AND email = 'organizer@example.test';

UPDATE user_accounts SET email = 'player@clubmail.test'
WHERE username = 'player' AND email = 'player@example.test';
