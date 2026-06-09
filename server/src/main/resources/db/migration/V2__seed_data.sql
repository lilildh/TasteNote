INSERT INTO users (username, password_hash, nickname, avatar_url, bio)
VALUES ('demo', '$2a$10$KSuPwJ9T6TuxoOHFIaUkZujHU0AJa4RFo7YXvv72V2D3sWRxBH7BK', 'TasteNote Demo', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330', '热爱咖啡和小店探访')
ON DUPLICATE KEY UPDATE nickname = nickname;

INSERT INTO shops (name, city, district, address, average_price, rating)
VALUES ('梧桐巷咖啡', '上海', '徐汇', '衡山路 88 号', 58, 4.7);

INSERT INTO tags (name, usage_count)
VALUES ('咖啡', 1), ('brunch', 1), ('上海探店', 1)
ON DUPLICATE KEY UPDATE usage_count = usage_count;
