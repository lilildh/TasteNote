UPDATE users
SET password_hash = '$2a$10$aeWZgtStUBqYgAbuRsEHuOjmADLMJlymi1HO1rCHnmAdAR8j/.sd6',
    avatar_url = '/prototype-images/avatar-chef.png',
    bio = 'TasteNote 演示账号，密码 secret123。'
WHERE username = 'demo';

INSERT INTO users (username, password_hash, nickname, avatar_url, bio)
VALUES
  ('mika_eats', '$2a$10$aeWZgtStUBqYgAbuRsEHuOjmADLMJlymi1HO1rCHnmAdAR8j/.sd6', 'Mika Eats', '/prototype-images/avatar-mika.png', '专注东京与深夜食堂。'),
  ('kenji_tokyo', '$2a$10$aeWZgtStUBqYgAbuRsEHuOjmADLMJlymi1HO1rCHnmAdAR8j/.sd6', 'Kenji_Tokyo', '/prototype-images/avatar-kenji.png', '拉面、咖啡和小酒馆记录者。'),
  ('amelie_luna', '$2a$10$aeWZgtStUBqYgAbuRsEHuOjmADLMJlymi1HO1rCHnmAdAR8j/.sd6', 'Amelie Luna', '/prototype-images/avatar-amelie.png', '探索地中海风味与现代摆盘的交汇。')
ON DUPLICATE KEY UPDATE
  nickname = VALUES(nickname),
  avatar_url = VALUES(avatar_url),
  bio = VALUES(bio);

INSERT INTO shops (name, city, district, address, average_price, rating)
SELECT '一兰拉面 涩谷店', '东京', '涩谷', '东京都涩谷区神南1-22-7', 90, 4.8
WHERE NOT EXISTS (SELECT 1 FROM shops WHERE name = '一兰拉面 涩谷店' AND city = '东京');

INSERT INTO shops (name, city, district, address, average_price, rating)
SELECT '隐藏牛排馆', '纽约', '苏豪', 'Mercer St 18', 320, 4.7
WHERE NOT EXISTS (SELECT 1 FROM shops WHERE name = '隐藏牛排馆' AND city = '纽约');

INSERT INTO shops (name, city, district, address, average_price, rating)
SELECT '地中海早午餐', '雅典', '普拉卡', 'Adrianou 42', 140, 4.6
WHERE NOT EXISTS (SELECT 1 FROM shops WHERE name = '地中海早午餐' AND city = '雅典');

INSERT INTO shops (name, city, district, address, average_price, rating)
SELECT '夜市烧烤', '首尔', '明洞', 'Myeongdong 7-gil', 110, 4.5
WHERE NOT EXISTS (SELECT 1 FROM shops WHERE name = '夜市烧烤' AND city = '首尔');

INSERT INTO shops (name, city, district, address, average_price, rating)
SELECT '夏季冰淇淋实验室', '米兰', '布雷拉', 'Via Brera 9', 48, 4.6
WHERE NOT EXISTS (SELECT 1 FROM shops WHERE name = '夏季冰淇淋实验室' AND city = '米兰');

INSERT INTO tags (name, usage_count)
VALUES
  ('拉面', 0),
  ('东京探店', 0),
  ('豚骨', 0),
  ('牛排', 0),
  ('早午餐', 0),
  ('地中海', 0),
  ('甜点', 0),
  ('烧烤', 0),
  ('米兰', 0)
ON DUPLICATE KEY UPDATE usage_count = usage_count;

INSERT INTO notes (author_id, title, content, cover_url, shop_id, city, district, status, like_count, favorite_count, comment_count, heat_score)
SELECT u.id, '东京最棒的豚骨拉面？寻找完美高汤',
       '在涩谷附近的小巷里发现了这家宝藏店铺。汤底经过18小时熬制，呈现出如丝绸般顺滑的质感，完美吸附在劲道的细面上。',
       '/prototype-images/ramen-hero-clean.png', s.id, '东京', '涩谷', 'PUBLISHED', 2, 1, 2, 0
FROM users u, shops s
WHERE u.username = 'mika_eats'
  AND s.name = '一兰拉面 涩谷店'
  AND NOT EXISTS (SELECT 1 FROM notes WHERE title = '东京最棒的豚骨拉面？寻找完美高汤');

INSERT INTO notes (author_id, title, content, cover_url, shop_id, city, district, status, like_count, favorite_count, comment_count, heat_score)
SELECT u.id, '隐藏在巷弄的最佳牛排馆',
       '烤度稳定，配菜克制，适合需要安静晚餐的周末。',
       '/prototype-images/steak.png', s.id, '纽约', '苏豪', 'PUBLISHED', 1, 0, 0, 0
FROM users u, shops s
WHERE u.username = 'kenji_tokyo'
  AND s.name = '隐藏牛排馆'
  AND NOT EXISTS (SELECT 1 FROM notes WHERE title = '隐藏在巷弄的最佳牛排馆');

INSERT INTO notes (author_id, title, content, cover_url, shop_id, city, district, status, like_count, favorite_count, comment_count, heat_score)
SELECT u.id, '周末早午餐：只有地中海风情',
       '橄榄、番茄和轻盈奶酪组合得很舒服，适合慢慢吃的一餐。',
       '/prototype-images/salad.png', s.id, '雅典', '普拉卡', 'PUBLISHED', 1, 1, 0, 0
FROM users u, shops s
WHERE u.username = 'amelie_luna'
  AND s.name = '地中海早午餐'
  AND NOT EXISTS (SELECT 1 FROM notes WHERE title = '周末早午餐：只有地中海风情');

INSERT INTO notes (author_id, title, content, cover_url, shop_id, city, district, status, like_count, favorite_count, comment_count, heat_score)
SELECT u.id, '终极蓝莓松饼教学',
       '糖浆从松饼边缘慢慢落下，蓝莓酸甜度刚好。',
       '/prototype-images/pancakes.png', NULL, '伦敦', '家庭厨房', 'PUBLISHED', 0, 0, 0, 0
FROM users u
WHERE u.username = 'demo'
  AND NOT EXISTS (SELECT 1 FROM notes WHERE title = '终极蓝莓松饼教学');

INSERT INTO notes (author_id, title, content, cover_url, shop_id, city, district, status, like_count, favorite_count, comment_count, heat_score)
SELECT u.id, '夜市宝藏：路边烧烤',
       '炭火香气直接，调味偏辣，是适合朋友聚餐的夜宵。',
       '/prototype-images/skewers.png', s.id, '首尔', '明洞', 'PUBLISHED', 1, 0, 0, 0
FROM users u, shops s
WHERE u.username = 'mika_eats'
  AND s.name = '夜市烧烤'
  AND NOT EXISTS (SELECT 1 FROM notes WHERE title = '夜市宝藏：路边烧烤');

INSERT INTO notes (author_id, title, content, cover_url, shop_id, city, district, status, like_count, favorite_count, comment_count, heat_score)
SELECT u.id, '冰淇淋之梦：夏季限定版',
       '巧克力酱和香草冰淇淋的比例很稳，适合夏季午后。',
       '/prototype-images/gelato.png', s.id, '米兰', '布雷拉', 'PUBLISHED', 0, 0, 0, 0
FROM users u, shops s
WHERE u.username = 'kenji_tokyo'
  AND s.name = '夏季冰淇淋实验室'
  AND NOT EXISTS (SELECT 1 FROM notes WHERE title = '冰淇淋之梦：夏季限定版');

INSERT INTO note_images (note_id, image_url, object_key, sort_order, width, height)
SELECT n.id, n.cover_url, CONCAT('seed/', n.id, '-cover.png'), 0, 900, 900
FROM notes n
WHERE n.cover_url LIKE '/prototype-images/%'
  AND NOT EXISTS (SELECT 1 FROM note_images WHERE note_id = n.id AND sort_order = 0);

INSERT INTO note_images (note_id, image_url, object_key, sort_order, width, height)
SELECT n.id, '/prototype-images/ramen-alt.png', CONCAT('seed/', n.id, '-alt.png'), 1, 900, 900
FROM notes n
WHERE n.title = '东京最棒的豚骨拉面？寻找完美高汤'
  AND NOT EXISTS (SELECT 1 FROM note_images WHERE note_id = n.id AND sort_order = 1);

INSERT INTO note_tags (note_id, tag_id)
SELECT n.id, t.id FROM notes n, tags t
WHERE n.title = '东京最棒的豚骨拉面？寻找完美高汤'
  AND t.name IN ('拉面', '东京探店', '豚骨')
  AND NOT EXISTS (SELECT 1 FROM note_tags WHERE note_id = n.id AND tag_id = t.id);

INSERT INTO note_tags (note_id, tag_id)
SELECT n.id, t.id FROM notes n, tags t
WHERE n.title = '隐藏在巷弄的最佳牛排馆'
  AND t.name IN ('牛排')
  AND NOT EXISTS (SELECT 1 FROM note_tags WHERE note_id = n.id AND tag_id = t.id);

INSERT INTO note_tags (note_id, tag_id)
SELECT n.id, t.id FROM notes n, tags t
WHERE n.title = '周末早午餐：只有地中海风情'
  AND t.name IN ('早午餐', '地中海')
  AND NOT EXISTS (SELECT 1 FROM note_tags WHERE note_id = n.id AND tag_id = t.id);

INSERT INTO note_tags (note_id, tag_id)
SELECT n.id, t.id FROM notes n, tags t
WHERE n.title = '终极蓝莓松饼教学'
  AND t.name IN ('甜点')
  AND NOT EXISTS (SELECT 1 FROM note_tags WHERE note_id = n.id AND tag_id = t.id);

INSERT INTO note_tags (note_id, tag_id)
SELECT n.id, t.id FROM notes n, tags t
WHERE n.title = '夜市宝藏：路边烧烤'
  AND t.name IN ('烧烤')
  AND NOT EXISTS (SELECT 1 FROM note_tags WHERE note_id = n.id AND tag_id = t.id);

INSERT INTO note_tags (note_id, tag_id)
SELECT n.id, t.id FROM notes n, tags t
WHERE n.title = '冰淇淋之梦：夏季限定版'
  AND t.name IN ('甜点', '米兰')
  AND NOT EXISTS (SELECT 1 FROM note_tags WHERE note_id = n.id AND tag_id = t.id);

INSERT INTO comments (note_id, user_id, content, deleted)
SELECT n.id, u.id, '看起来太棒了！排队的人多吗？我下个月打算去。', FALSE
FROM notes n, users u
WHERE n.title = '东京最棒的豚骨拉面？寻找完美高汤'
  AND u.username = 'amelie_luna'
  AND NOT EXISTS (SELECT 1 FROM comments WHERE note_id = n.id AND content = '看起来太棒了！排队的人多吗？我下个月打算去。');

INSERT INTO comments (note_id, user_id, content, deleted)
SELECT n.id, u.id, '那颗溏心蛋真是绝了。照片的光影也很有水平。', FALSE
FROM notes n, users u
WHERE n.title = '东京最棒的豚骨拉面？寻找完美高汤'
  AND u.username = 'kenji_tokyo'
  AND NOT EXISTS (SELECT 1 FROM comments WHERE note_id = n.id AND content = '那颗溏心蛋真是绝了。照片的光影也很有水平。');

INSERT INTO likes (user_id, note_id, active)
SELECT u.id, n.id, TRUE FROM users u, notes n
WHERE u.username = 'demo'
  AND n.title = '东京最棒的豚骨拉面？寻找完美高汤'
  AND NOT EXISTS (SELECT 1 FROM likes WHERE user_id = u.id AND note_id = n.id);

INSERT INTO favorites (user_id, note_id, active)
SELECT u.id, n.id, TRUE FROM users u, notes n
WHERE u.username = 'demo'
  AND n.title = '周末早午餐：只有地中海风情'
  AND NOT EXISTS (SELECT 1 FROM favorites WHERE user_id = u.id AND note_id = n.id);

INSERT INTO notifications (receiver_id, actor_id, type, biz_id, content, read_flag)
SELECT receiver.id, actor.id, 'LIKE', n.id, '点赞了你的笔记', FALSE
FROM users receiver, users actor, notes n
WHERE receiver.username = 'demo'
  AND actor.username = 'mika_eats'
  AND n.title = '东京最棒的豚骨拉面？寻找完美高汤'
  AND NOT EXISTS (SELECT 1 FROM notifications WHERE receiver_id = receiver.id AND actor_id = actor.id AND type = 'LIKE' AND biz_id = n.id);

INSERT INTO notifications (receiver_id, actor_id, type, biz_id, content, read_flag)
SELECT receiver.id, actor.id, 'COMMENT', n.id, '评论了你的笔记', FALSE
FROM users receiver, users actor, notes n
WHERE receiver.username = 'demo'
  AND actor.username = 'kenji_tokyo'
  AND n.title = '终极蓝莓松饼教学'
  AND NOT EXISTS (SELECT 1 FROM notifications WHERE receiver_id = receiver.id AND actor_id = actor.id AND type = 'COMMENT' AND biz_id = n.id);
