-- ============================================================
-- ProjectA（いただき麻辣湯）データベース作成SQL
-- ============================================================

-- 注意：既存の対象テーブルとデータをすべて削除します。
-- 実行前にバックアップを取得してください。

-- ------------------------------------------------------------
-- 既存テーブルの削除（外部キー依存関係の逆順）
-- ------------------------------------------------------------
SET @OLD_FOREIGN_KEY_CHECKS = @@SESSION.FOREIGN_KEY_CHECKS;
SET SESSION FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `order_number_sequences`;
DROP TABLE IF EXISTS `deliveries`;
DROP TABLE IF EXISTS `order_dish_ingredients`;
DROP TABLE IF EXISTS `order_dishes`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `cart_dish_ingredients`;
DROP TABLE IF EXISTS `cart_dishes`;
DROP TABLE IF EXISTS `carts`;
DROP TABLE IF EXISTS `ingredient_allergens`;
DROP TABLE IF EXISTS `soup_allergens`;
DROP TABLE IF EXISTS `user_allergens`;
DROP TABLE IF EXISTS `ingredients`;
DROP TABLE IF EXISTS `soups`;
DROP TABLE IF EXISTS `delivery_status_master`;
DROP TABLE IF EXISTS `payment_method_master`;
DROP TABLE IF EXISTS `order_status_master`;
DROP TABLE IF EXISTS `ingredient_unit_settings`;
DROP TABLE IF EXISTS `ingredient_category_master`;
DROP TABLE IF EXISTS `allergen_master`;
DROP TABLE IF EXISTS `users`;
DROP TABLE IF EXISTS `administrators`;

-- 外部キー制約の設定を元に戻す
SET SESSION FOREIGN_KEY_CHECKS = @OLD_FOREIGN_KEY_CHECKS;

-- ------------------------------------------------------------
-- 01. 管理者（administrators）
-- ------------------------------------------------------------
CREATE TABLE `administrators` (
  `administrator_id` int NOT NULL AUTO_INCREMENT,
  `administrator_name` varchar(50) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`administrator_id`),
  UNIQUE KEY `email` (`email`)
);

-- ------------------------------------------------------------
-- 02. 会員（users）
-- ------------------------------------------------------------
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `user_name` varchar(50) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `postal_code` varchar(10) NOT NULL,
  `prefecture` varchar(10) NOT NULL,
  `city` varchar(50) NOT NULL,
  `address_line` varchar(255) NOT NULL,
  `phone` varchar(15) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0',
  `deleted_at` datetime DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`)
);

-- ------------------------------------------------------------
-- 03. アレルゲンマスタ（allergen_master）
-- ------------------------------------------------------------
CREATE TABLE `allergen_master` (
  `allergen_id` int NOT NULL AUTO_INCREMENT,
  `allergen_name` varchar(50) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`allergen_id`)
);

-- ------------------------------------------------------------
-- 04. 食材カテゴリマスタ（ingredient_category_master）
-- ------------------------------------------------------------
CREATE TABLE `ingredient_category_master` (
  `ingredient_category_id` int NOT NULL AUTO_INCREMENT,
  `ingredient_category_name` varchar(50) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ingredient_category_id`)
);

-- ------------------------------------------------------------
-- 05. 食材基本単位設定（ingredient_unit_settings）
-- ------------------------------------------------------------
CREATE TABLE `ingredient_unit_settings` (
  `setting_id` int NOT NULL AUTO_INCREMENT,
  `unit_weight` int NOT NULL,
  `unit_price` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`setting_id`)
);

-- ------------------------------------------------------------
-- 06. 注文ステータスマスタ（order_status_master）
-- ------------------------------------------------------------
CREATE TABLE `order_status_master` (
  `order_status_id` int NOT NULL AUTO_INCREMENT,
  `order_status_name` varchar(50) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_status_id`)
);

-- ------------------------------------------------------------
-- 07. 支払方法マスタ（payment_method_master）
-- ------------------------------------------------------------
CREATE TABLE `payment_method_master` (
  `payment_method_id` int NOT NULL AUTO_INCREMENT,
  `payment_method_name` varchar(50) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_method_id`)
);

-- ------------------------------------------------------------
-- 08. 配達ステータスマスタ（delivery_status_master）
-- ------------------------------------------------------------
CREATE TABLE `delivery_status_master` (
  `delivery_status_id` int NOT NULL AUTO_INCREMENT,
  `delivery_status_name` varchar(50) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_status_id`)
);

-- ------------------------------------------------------------
-- 09. スープ（soups）
-- ------------------------------------------------------------
CREATE TABLE `soups` (
  `soup_id` int NOT NULL AUTO_INCREMENT,
  `soup_name` varchar(50) NOT NULL,
  `stock_quantity` int NOT NULL,
  `calories` int NOT NULL,
  `image_file_name` varchar(255) DEFAULT NULL,
  `comment` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0',
  `deleted_at` datetime DEFAULT NULL,
  PRIMARY KEY (`soup_id`)
);

-- ------------------------------------------------------------
-- 10. 食材（ingredients）
-- ------------------------------------------------------------
CREATE TABLE `ingredients` (
  `ingredient_id` int NOT NULL AUTO_INCREMENT,
  `ingredient_name` varchar(50) NOT NULL,
  `ingredient_category_id` int NOT NULL,
  `stock_quantity` int NOT NULL,
  `calories` int NOT NULL,
  `image_file_name` varchar(255) DEFAULT NULL,
  `comment` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0',
  `deleted_at` datetime DEFAULT NULL,
  PRIMARY KEY (`ingredient_id`),
  FOREIGN KEY (`ingredient_category_id`) REFERENCES `ingredient_category_master` (`ingredient_category_id`)
);

-- ------------------------------------------------------------
-- 11. 会員アレルゲン（user_allergens）
-- ------------------------------------------------------------
CREATE TABLE `user_allergens` (
  `user_allergen_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `allergen_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_allergen_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  FOREIGN KEY (`allergen_id`) REFERENCES `allergen_master` (`allergen_id`)
);

-- ------------------------------------------------------------
-- 12. スープアレルゲン（soup_allergens）
-- ------------------------------------------------------------
CREATE TABLE `soup_allergens` (
  `soup_allergen_id` int NOT NULL AUTO_INCREMENT,
  `soup_id` int NOT NULL,
  `allergen_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`soup_allergen_id`),
  FOREIGN KEY (`soup_id`) REFERENCES `soups` (`soup_id`),
  FOREIGN KEY (`allergen_id`) REFERENCES `allergen_master` (`allergen_id`)
);

-- ------------------------------------------------------------
-- 13. 食材アレルゲン（ingredient_allergens）
-- ------------------------------------------------------------
CREATE TABLE `ingredient_allergens` (
  `ingredient_allergen_id` int NOT NULL AUTO_INCREMENT,
  `ingredient_id` int NOT NULL,
  `allergen_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ingredient_allergen_id`),
  FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients` (`ingredient_id`),
  FOREIGN KEY (`allergen_id`) REFERENCES `allergen_master` (`allergen_id`)
);

-- ------------------------------------------------------------
-- 14. カート（carts）
-- ------------------------------------------------------------
CREATE TABLE `carts` (
  `cart_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
);

-- ------------------------------------------------------------
-- 15. カート料理（cart_dishes）
-- ------------------------------------------------------------
CREATE TABLE `cart_dishes` (
  `cart_dish_id` int NOT NULL AUTO_INCREMENT,
  `cart_id` int NOT NULL,
  `soup_id` int NOT NULL,
  `spicy_level` int NOT NULL,
  `total_price` int NOT NULL,
  `quantity` int NOT NULL,
  `subtotal` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_dish_id`),
  FOREIGN KEY (`cart_id`) REFERENCES `carts` (`cart_id`),
  FOREIGN KEY (`soup_id`) REFERENCES `soups` (`soup_id`)
);

-- ------------------------------------------------------------
-- 16. カート料理食材（cart_dish_ingredients）
-- ------------------------------------------------------------
CREATE TABLE `cart_dish_ingredients` (
  `cart_dish_ingredient_id` int NOT NULL AUTO_INCREMENT,
  `cart_dish_id` int NOT NULL,
  `ingredient_id` int NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_dish_ingredient_id`),
  FOREIGN KEY (`cart_dish_id`) REFERENCES `cart_dishes` (`cart_dish_id`),
  FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients` (`ingredient_id`)
);

-- ------------------------------------------------------------
-- 17. 注文（orders）
-- ------------------------------------------------------------
CREATE TABLE `orders` (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `total_calories` int NOT NULL,
  `order_date_time` datetime NOT NULL,
  `total_amount` int NOT NULL,
  `payment_method_id` int NOT NULL,
  `payment_method_name` varchar(50) NOT NULL,
  `order_status_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  FOREIGN KEY (`payment_method_id`) REFERENCES `payment_method_master` (`payment_method_id`),
  FOREIGN KEY (`order_status_id`) REFERENCES `order_status_master` (`order_status_id`)
);

-- ------------------------------------------------------------
-- 18. 注文料理（order_dishes）
-- ------------------------------------------------------------
CREATE TABLE `order_dishes` (
  `order_dish_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `soup_id` int NOT NULL,
  `soup_name` varchar(50) NOT NULL,
  `soup_calories` int NOT NULL,
  `spicy_level` int NOT NULL,
  `total_price` int NOT NULL,
  `bowl_calories` int NOT NULL,
  `quantity` int NOT NULL,
  `subtotal` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_dish_id`),
  FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  FOREIGN KEY (`soup_id`) REFERENCES `soups` (`soup_id`)
);

-- ------------------------------------------------------------
-- 19. 注文料理食材（order_dish_ingredients）
-- ------------------------------------------------------------
CREATE TABLE `order_dish_ingredients` (
  `order_dish_ingredient_id` int NOT NULL AUTO_INCREMENT,
  `order_dish_id` int NOT NULL,
  `ingredient_id` int NOT NULL,
  `ingredient_name` varchar(50) NOT NULL,
  `calories` int NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` int NOT NULL,
  `weight_grams` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_dish_ingredient_id`),
  FOREIGN KEY (`order_dish_id`) REFERENCES `order_dishes` (`order_dish_id`),
  FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients` (`ingredient_id`)
);

-- ------------------------------------------------------------
-- 20. 配送情報（deliveries）
-- ------------------------------------------------------------
CREATE TABLE `deliveries` (
  `delivery_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `delivery_status_id` int NOT NULL,
  `order_user_name` varchar(50) NOT NULL,
  `postal_code` varchar(10) NOT NULL,
  `prefecture` varchar(10) NOT NULL,
  `city` varchar(50) NOT NULL,
  `address_line` varchar(255) NOT NULL,
  `phone` varchar(15) NOT NULL,
  `departure_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`delivery_id`),
  FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  FOREIGN KEY (`delivery_status_id`) REFERENCES `delivery_status_master` (`delivery_status_id`)
);

-- ------------------------------------------------------------
-- 21. 注文番号採番管理（order_number_sequences）
-- ------------------------------------------------------------
CREATE TABLE `order_number_sequences` (
  `sequence_date` date NOT NULL,
  `last_sequence_number` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`sequence_date`)
);
