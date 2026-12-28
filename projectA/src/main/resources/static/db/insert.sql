-- ============================================================
-- ProjectA（いただき麻辣湯）初期データ登録SQL
-- ============================================================
START TRANSACTION;

-- アレルゲンマスタ
INSERT INTO `allergen_master` (`allergen_id`, `allergen_name`) VALUES
    (1,'えび'),
    (2,'かに'),
    (3,'小麦'),
    (4,'そば'),
    (5,'卵'),
    (6,'乳製品'),
    (7,'落花生'),
    (8,'くるみ'),
    (9,'カシューナッツ'),
    (10,'ごま'),
    (11,'大豆'),
    (12,'豚肉'),
    (13,'牛肉'),
    (14,'鶏肉'),
    (15,'魚類'),
    (99,'アレルギーなし')
ON DUPLICATE KEY UPDATE `allergen_id` = `allergen_id`;

-- 食材カテゴリマスタ
INSERT INTO `ingredient_category_master` (`ingredient_category_id`, `ingredient_category_name`) VALUES
    (1,'麺類'),
    (2,'野菜類'),
    (3,'肉類'),
    (4,'魚介類'),
    (5,'練り物類'),
    (6,'その他')
ON DUPLICATE KEY UPDATE `ingredient_category_id` = `ingredient_category_id`;

-- 食材基本単位設定
INSERT INTO `ingredient_unit_settings` (`setting_id`, `unit_weight`, `unit_price`) VALUES
    (1,50,200)
ON DUPLICATE KEY UPDATE `setting_id` = `setting_id`;

-- 注文ステータスマスタ
INSERT INTO `order_status_master` (`order_status_id`, `order_status_name`) VALUES
    (1,'注文済み'),
    (2,'調理中'),
    (3,'配達中'),
    (4,'配達完了'),
    (5,'キャンセル')
ON DUPLICATE KEY UPDATE `order_status_id` = `order_status_id`;

-- 支払方法マスタ
INSERT INTO `payment_method_master` (`payment_method_id`, `payment_method_name`) VALUES
    (1,'現金'),
    (2,'クレジットカード'),
    (3,'PayPay')
ON DUPLICATE KEY UPDATE `payment_method_id` = `payment_method_id`;

-- 配達ステータスマスタ
INSERT INTO `delivery_status_master` (`delivery_status_id`, `delivery_status_name`) VALUES
    (1,'準備中'),
    (2,'配達中'),
    (3,'配達完了'),
    (4,'キャンセル')
ON DUPLICATE KEY UPDATE `delivery_status_id` = `delivery_status_id`;

-- 初期管理者（1名）
INSERT INTO `administrators` (`administrator_id`, `administrator_name`, `email`, `password`) VALUES
    (1,'管理者1','admin1@example.com','$2b$10$0blwyvGcpvS6zongAVxvcOY87Zr0CmWpXkOfBUYtrawy9uPf0EJRe')
ON DUPLICATE KEY UPDATE `administrator_id` = `administrator_id`;

-- スープマスタ
INSERT INTO `soups` (`soup_id`, `soup_name`, `stock_quantity`, `calories`, `image_file_name`, `comment`) VALUES
    (1,'麻辣スープ',100,180,'mala_soup.png','唐辛子と花椒の辛さとしびれが楽しめる定番スープ。'),
    (2,'薬膳スープ',100,60,'herbal_soup.png','数種類の薬膳素材と香辛料を使用した香り豊かなスープ。'),
    (3,'牛骨スープ',100,150,'beef_bone_soup.png','牛骨の旨味が溶け込んだ、まろやかでコクのあるスープ。'),
    (4,'トマトスープ',100,90,'tomato_soup.png','トマトの甘味と程よい酸味が楽しめるスープ。')
ON DUPLICATE KEY UPDATE `soup_id` = `soup_id`;

-- 食材マスタ
INSERT INTO `ingredients` (`ingredient_id`, `ingredient_name`, `ingredient_category_id`, `stock_quantity`, `calories`, `image_file_name`, `comment`) VALUES
    (1,'白菜',2,100,7,'napa_cabbage.png','スープがよく染み込む、甘みのある定番野菜。'),
    (2,'牛すじ麺',1,100,75,'corn_noodles.png','もちもちとした食感が楽しめる麺です。'),
    (3,'刀削麺',1,100,75,'knife_cut_noodles.png','もちもち食感で食べ応えのある幅広麺。'),
    (4,'ブンモジャ',6,100,80,'bunmoja.png','もちもちぷるぷるのクセになる食感。'),
    (5,'チンゲン菜',2,100,5,'bok_choy.png','シャキシャキ食感が楽しめる中華の定番野菜。'),
    (6,'豆苗',2,100,14,'pea_shoots.png','ほんのり甘く、さっぱりとした味わい。'),
    (7,'もやし',2,100,8,'bean_sprouts.png','シャキッとした食感がアクセントに。'),
    (8,'れんこん',2,100,33,'lotus_root.png','歯ごたえのあるシャキシャキ食感。'),
    (9,'姫タケノコ',2,100,12,'baby_bamboo_shoots.png','やわらかく、ほどよい歯ごたえ。'),
    (10,'ヤングコーン',2,100,15,'baby_corn.png','やさしい甘みとサクサク食感。'),
    (11,'えのき',6,100,17,'enoki.png','スープによく絡む、シャキシャキきのこ。'),
    (12,'パクチー',2,100,9,'cilantro.png','爽やかな香りが麻辣湯のアクセントに。'),
    (13,'じゃがいも',2,100,30,'potato_slices.png','ほくほく食感とやさしい甘み。'),
    (14,'しいたけ',6,100,13,'shiitake.png','豊かな香りとうまみが広がるきのこ。'),
    (15,'ほうれん草',2,100,9,'spinach.png','やわらかな葉とまろやかな味わい。'),
    (16,'ラム肉',3,100,125,'sliced_beef.png','ラム肉ならではの風味が麻辣スープによく合います。'),
    (18,'豚肉',3,100,183,'pork_belly.png','脂の甘みと濃厚なうまみが魅力。'),
    (20,'鴨の血',6,100,25,'duck_blood.png','つるんとなめらかな食感の本格中華食材。'),
    (22,'イカ',4,100,38,'squid.png','ほどよい弾力と魚介のうまみ。'),
    (23,'カニカマ',5,100,45,'crab_sticks.png','ほんのり甘く、スープとの相性抜群。'),
    (24,'ひよこかまぼこ',5,100,55,'chick_fish_cake.png','かわいいひよこ型のぷりぷりかまぼこ。'),
    (25,'蟹子包',5,100,90,'circus_fish_ball.png','食感が楽しめる包み型の練り物です。'),
    (26,'彩虹巻',5,100,75,'spiral_fish_cake.png','彩り豊かな見た目が楽しい練り物です。'),
    (27,'うずらの卵',6,100,79,'quail_eggs.png','ひと口サイズのまろやかな味わい。'),
    (28,'目玉焼き',6,100,105,'fried_egg.png','卵のコクがスープのおいしさを引き立てる。'),
    (29,'湯葉',6,100,75,'dried_tofu.png','大豆の風味が楽しめる具材です。'),
    (30,'揚げパン',6,100,200,'youtiao.png','スープを吸ってじゅわっと広がるおいしさ。'),
    (31,'ぶたまん',6,100,125,'pig_bun.png','かわいいぶたの形をした具材。'),
    (32,'パンダブンモジャ',6,100,80,'panda_bunmoja.png','かわいいパンダの形をしたブンモジャです。'),
    (101,'春雨',1,100,39,'glass_noodles.png','つるつるとした喉ごしで、スープによく合います。'),
    (102,'黒きくらげ',6,100,7,'black_wood_ear.png','コリコリとした食感が楽しめる具材です。'),
    (103,'白きくらげ',6,100,8,'white_wood_ear.png','ぷるぷるとした食感が特徴の具材です。'),
    (104,'海老',4,100,49,'shrimp.png','ぷりぷりとした食感と、魚介の旨味が楽しめます。')
ON DUPLICATE KEY UPDATE `ingredient_id` = `ingredient_id`;

-- スープアレルゲン
INSERT INTO `soup_allergens` (`soup_allergen_id`, `soup_id`, `allergen_id`) VALUES
    (1,1,3),
    (2,1,10),
    (3,1,11),
    (4,2,11),
    (5,2,14),
    (6,3,11),
    (7,3,13),
    (8,4,11),
    (9,4,14)
ON DUPLICATE KEY UPDATE `soup_allergen_id` = `soup_allergen_id`;

-- 食材アレルゲン
INSERT INTO `ingredient_allergens` (`ingredient_allergen_id`, `ingredient_id`, `allergen_id`) VALUES
    (3,18,12),
    (6,27,5),
    (7,28,5),
    (8,29,11),
    (17,2,3),
    (18,3,3),
    (19,23,2),
    (20,23,3),
    (21,23,5),
    (22,23,11),
    (23,23,15),
    (24,24,3),
    (25,24,5),
    (26,24,15),
    (27,25,3),
    (28,25,5),
    (29,25,15),
    (30,26,3),
    (31,26,5),
    (32,26,15),
    (33,30,3),
    (34,30,5),
    (35,30,6),
    (36,31,3),
    (37,31,10),
    (38,31,11),
    (39,31,12),
    (95,25,2),
    (96,104,1),
    (99,1,1)
ON DUPLICATE KEY UPDATE `ingredient_allergen_id` = `ingredient_allergen_id`;

COMMIT;
