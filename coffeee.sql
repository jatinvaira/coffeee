-- Coffeee Shop Database Schema (MySQL 8.0+)
CREATE DATABASE IF NOT EXISTS `coffeee`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `coffeee`;

CREATE TABLE IF NOT EXISTS `register` (
  `Id` INT NOT NULL AUTO_INCREMENT,
  `Name` VARCHAR(100) NOT NULL,
  `Email` VARCHAR(120) NOT NULL,
  `Phone` VARCHAR(20) NOT NULL,
  `Password` VARCHAR(255) NOT NULL,
  `User` ENUM('Customer', 'Admin') NOT NULL DEFAULT 'Customer',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`Id`),
  UNIQUE KEY `uq_register_email` (`Email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `register` (`Id`, `Name`, `Email`, `Phone`, `Password`, `User`) VALUES
(1, 'Coffeee Admin', 'admin@coffeee.com', '9876543210', '$2a$10$Vn8xn3KuRkVUky3DeM.TAuqnoVoQIYVqY3.2oZ3dsjRBdCRJsolXa', 'Admin'),
(2, 'Demo Customer', 'customer@coffeee.com', '9123456789', '$2a$10$OPF4I2OPJOOXfTG6Hl9q/eeN6GODcMz.A0np94WeALtPMTL89xu42', 'Customer')
ON DUPLICATE KEY UPDATE `Name` = VALUES(`Name`);

CREATE TABLE IF NOT EXISTS `product` (
  `product_id` INT NOT NULL AUTO_INCREMENT,
  `product_name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(500) NOT NULL,
  `price` DECIMAL(10,2) NOT NULL,
  `category` VARCHAR(50) NOT NULL DEFAULT 'Hot Coffee',
  `image_url` VARCHAR(255) NOT NULL DEFAULT 'image/menu-1.png',
  `is_available` BOOLEAN NOT NULL DEFAULT TRUE,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `product` (`product_id`, `product_name`, `description`, `price`, `category`, `image_url`, `is_available`) VALUES
(1, 'Espresso Shot', 'Intense and bold; a quick caffeine kick.', 80.00, 'Hot Coffee', 'image/menu-1.png', TRUE),
(2, 'Latte Delight', 'Creamy espresso with steamed milk artistry.', 120.00, 'Hot Coffee', 'image/menu-2.png', TRUE),
(3, 'Caramel Macchiato', 'Rich espresso meets velvety milk and caramel swirls.', 150.00, 'Specialty', 'image/menu-3.png', TRUE),
(4, 'Iced Americano', 'Chilled perfection for coffee lovers.', 130.00, 'Iced Coffee', 'image/menu-4.png', TRUE),
(5, 'Cappuccino Classic', 'The perfect blend of espresso, steamed milk, and foam.', 140.00, 'Hot Coffee', 'image/menu-5.png', TRUE),
(6, 'Mocha Madness', 'Espresso infused with rich chocolate and steamed milk.', 160.00, 'Specialty', 'image/menu-6.png', TRUE),
(7, 'Caramel Latte', 'A delightful combination of caramel, espresso, and milk.', 150.00, 'Hot Coffee', 'image/menu-2.png', TRUE),
(8, 'Vanilla Latte', 'Smooth espresso with a touch of vanilla sweetness.', 200.00, 'Specialty', 'image/menu-3.png', TRUE),
(9, 'Classic Cold Coffee', 'Chilled blended coffee topped with light cream.', 180.00, 'Iced Coffee', 'image/menu-4.png', TRUE)
ON DUPLICATE KEY UPDATE `product_name` = VALUES(`product_name`);

CREATE TABLE IF NOT EXISTS `cart_items` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `product_id` INT NOT NULL,
  `quantity` INT NOT NULL DEFAULT 1,
  `added_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_cart_user_product` (`user_id`, `product_id`),
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `register` (`Id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`product_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `orders` (
  `order_id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `subtotal` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `tax_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `delivery_fee` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `coupon_code` VARCHAR(30) NULL,
  `total_amount` DECIMAL(10,2) NOT NULL,
  `delivery_address` VARCHAR(255) NOT NULL,
  `phone` VARCHAR(20) NOT NULL,
  `payment_method` VARCHAR(50) NOT NULL DEFAULT 'Cash on Delivery',
  `payment_status` VARCHAR(30) NOT NULL DEFAULT 'Pending',
  `payment_reference` VARCHAR(100) NULL,
  `status` ENUM('Pending', 'Preparing', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Pending',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `register` (`Id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `order_items` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `order_id` INT NOT NULL,
  `product_id` INT NOT NULL,
  `product_name` VARCHAR(100) NOT NULL,
  `unit_price` DECIMAL(10,2) NOT NULL,
  `quantity` INT NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `coupons` (
  `code` VARCHAR(30) NOT NULL,
  `discount_percent` INT NOT NULL,
  `min_order` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `active` BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `coupons` (`code`, `discount_percent`, `min_order`, `active`) VALUES
('COFFEE10', 10, 150.00, TRUE),
('WELCOME20', 20, 300.00, TRUE)
ON DUPLICATE KEY UPDATE `discount_percent` = VALUES(`discount_percent`);

CREATE TABLE IF NOT EXISTS `password_reset_tokens` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `token` VARCHAR(128) NOT NULL,
  `expires_at` TIMESTAMP NOT NULL,
  `used` BOOLEAN NOT NULL DEFAULT FALSE,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_reset_token` (`token`),
  CONSTRAINT `fk_reset_user` FOREIGN KEY (`user_id`) REFERENCES `register` (`Id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `reservation` (
  `Id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NULL,
  `Name` VARCHAR(100) NOT NULL,
  `Email` VARCHAR(120) NOT NULL,
  `Phone` VARCHAR(20) NOT NULL,
  `Date` DATE NOT NULL,
  `ATime` TIME NOT NULL,
  `DTime` TIME NOT NULL,
  `Guests` INT NOT NULL,
  `Message` VARCHAR(500) NOT NULL DEFAULT '',
  `Status` ENUM('Pending', 'Confirmed', 'Cancelled') NOT NULL DEFAULT 'Pending',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`Id`),
  CONSTRAINT `fk_reservation_user` FOREIGN KEY (`user_id`) REFERENCES `register` (`Id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `review` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NULL,
  `name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(120) NOT NULL,
  `review` TEXT NOT NULL,
  `star` INT NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_review_email` (`email`),
  CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `register` (`Id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `review` (`id`, `name`, `email`, `review`, `star`) VALUES
(1, 'Amit Patel', 'amit.patel@gmail.com', 'I like their Mocha. Smooth chocolate and rich espresso!', 5),
(2, 'Anita Verma', 'anita.verma@gmail.com', 'Nice place to hang out with friends and work peacefully.', 4),
(3, 'Neha Gupta', 'neha.gupta@gmail.com', 'Friendly staff and super quick table service.', 4),
(4, 'Pooja Joshi', 'pooja.joshi@gmail.com', 'Vanilla Latte was very tasty and balanced.', 5),
(5, 'Rahul Gupta', 'rahul.gupta@gmail.com', 'Iced Americano is refreshing on warm afternoons.', 4),
(6, 'Rajesh Sharma', 'rajesh.sharma@gmail.com', 'Great coffee and cozy ambiance!', 5),
(7, 'Sneha Singh', 'sneha.singh@gmail.com', 'Caramel Latte is delicious! Definitely coming back.', 5),
(8, 'Vikram Kumar', 'vikram.kumar@gmail.com', 'Good ambiance and consistent espresso shots.', 4)
ON DUPLICATE KEY UPDATE `review` = VALUES(`review`);
