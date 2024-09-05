-- V2: Product availability, order breakdown/coupons/payment tracking, and password reset tokens
ALTER TABLE `product` ADD COLUMN `is_available` BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE `orders` ADD COLUMN `subtotal` DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE `orders` ADD COLUMN `tax_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE `orders` ADD COLUMN `delivery_fee` DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE `orders` ADD COLUMN `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE `orders` ADD COLUMN `coupon_code` VARCHAR(30) NULL;
ALTER TABLE `orders` ADD COLUMN `payment_status` VARCHAR(30) NOT NULL DEFAULT 'Pending';
ALTER TABLE `orders` ADD COLUMN `payment_reference` VARCHAR(100) NULL;

CREATE TABLE IF NOT EXISTS `coupons` (
  `code` VARCHAR(30) NOT NULL,
  `discount_percent` INT NOT NULL,
  `min_order` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `active` BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (`code`)
);

INSERT INTO `coupons` (`code`, `discount_percent`, `min_order`, `active`) VALUES
('COFFEE10', 10, 150.00, TRUE),
('WELCOME20', 20, 300.00, TRUE);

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
);
