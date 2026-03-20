-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema mydb
-- -----------------------------------------------------
-- -----------------------------------------------------
-- Schema hanarodb
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema hanarodb
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `hanarodb` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci ;
USE `hanarodb` ;

-- -----------------------------------------------------
-- Table `hanarodb`.`users`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `hanarodb`.`users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `created_at` DATETIME(6) NULL DEFAULT NULL,
  `updated_at` DATETIME(6) NULL DEFAULT NULL,
  `email` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(255) NULL DEFAULT NULL,
  `password` VARCHAR(255) NOT NULL,
  `role` ENUM('ROLE_ADMIN', 'ROLE_USER') NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `UK6dotkott2kjsp8vw4d0m25fb7` (`email` ASC) VISIBLE,
  UNIQUE INDEX `UK2ty1xmrrgtn89xt7kyxx6ta7h` (`nickname` ASC) VISIBLE)
ENGINE = InnoDB
AUTO_INCREMENT = 5
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `hanarodb`.`account`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `hanarodb`.`account` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `created_at` DATETIME(6) NULL DEFAULT NULL,
  `updated_at` DATETIME(6) NULL DEFAULT NULL,
  `account_number` VARCHAR(255) NULL DEFAULT NULL,
  `balance` BIGINT NULL DEFAULT NULL,
  `user_id` BIGINT NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `UK66gkcp94endmotfwb8r4ocxm9` (`account_number` ASC) VISIBLE,
  INDEX `FKra7xoi9wtlcq07tmoxxe5jrh4` (`user_id` ASC) VISIBLE,
  CONSTRAINT `FKra7xoi9wtlcq07tmoxxe5jrh4`
    FOREIGN KEY (`user_id`)
    REFERENCES `hanarodb`.`users` (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 6
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `hanarodb`.`product`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `hanarodb`.`product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `created_at` DATETIME(6) NULL DEFAULT NULL,
  `updated_at` DATETIME(6) NULL DEFAULT NULL,
  `deposit_amount` BIGINT NULL DEFAULT NULL,
  `image_url` VARCHAR(255) NULL DEFAULT NULL,
  `interest_rate` DOUBLE NULL DEFAULT NULL,
  `name` VARCHAR(255) NULL DEFAULT NULL,
  `payment_cycle` VARCHAR(255) NULL DEFAULT NULL,
  `period` INT NULL DEFAULT NULL,
  `product_type` ENUM('DEPOSIT', 'SAVING') NULL DEFAULT NULL,
  `cancel_interest_rate` DOUBLE NOT NULL,
  `maturity_interest_rate` DOUBLE NOT NULL,
  PRIMARY KEY (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 7
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `hanarodb`.`subscription`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `hanarodb`.`subscription` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `created_at` DATETIME(6) NULL DEFAULT NULL,
  `updated_at` DATETIME(6) NULL DEFAULT NULL,
  `interest` DOUBLE NULL DEFAULT NULL,
  `status` VARCHAR(255) NULL DEFAULT NULL,
  `account_id` BIGINT NULL DEFAULT NULL,
  `product_id` BIGINT NULL DEFAULT NULL,
  `user_id` BIGINT NULL DEFAULT NULL,
  `accumulated_interest` DOUBLE NULL DEFAULT NULL,
  `cancel_date` DATE NULL DEFAULT NULL,
  `maturity_date` DATE NULL DEFAULT NULL,
  `principal_amount` BIGINT NULL DEFAULT NULL,
  `start_date` DATE NULL DEFAULT NULL,
  `maturity_account_id` BIGINT NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `FKa7rlfnh5jn8tdfab71nkbeh9w` (`account_id` ASC) VISIBLE,
  INDEX `FKg40gg635cui0m07vh433dri4x` (`product_id` ASC) VISIBLE,
  INDEX `FKqwd9pkhbsmapx9poug5wnnpkc` (`user_id` ASC) VISIBLE,
  INDEX `FKruj4605a33np0v2yx1346muuo` (`maturity_account_id` ASC) VISIBLE,
  CONSTRAINT `FKa7rlfnh5jn8tdfab71nkbeh9w`
    FOREIGN KEY (`account_id`)
    REFERENCES `hanarodb`.`account` (`id`),
  CONSTRAINT `FKg40gg635cui0m07vh433dri4x`
    FOREIGN KEY (`product_id`)
    REFERENCES `hanarodb`.`product` (`id`),
  CONSTRAINT `FKqwd9pkhbsmapx9poug5wnnpkc`
    FOREIGN KEY (`user_id`)
    REFERENCES `hanarodb`.`users` (`id`),
  CONSTRAINT `FKruj4605a33np0v2yx1346muuo`
    FOREIGN KEY (`maturity_account_id`)
    REFERENCES `hanarodb`.`account` (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 3
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
