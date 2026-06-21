-- Schema and seed for password-grant-server-simple (no roles/authorities).
-- Run once against your MySQL instance (database: eazybank_simple).

DROP DATABASE IF EXISTS `eazybank_simple`;
CREATE DATABASE `eazybank_simple`;
USE `eazybank_simple`;

CREATE TABLE `user_account` (
  `id` int NOT NULL AUTO_INCREMENT,
  `customer_id` int NOT NULL,
  `email` varchar(45) NOT NULL,
  `pwd` varchar(200) NOT NULL,
  `removed` bit(1) DEFAULT NULL,
  PRIMARY KEY (`id`)
);

-- Password: EazyBytes@12345
INSERT  INTO `user_account` (`customer_id`, `email`, `pwd`, `removed`) VALUES (1, 'happy@example.com', '{noop}EazyBytes@12345', 0);

-- Password: 987
INSERT  INTO `user_account` (`customer_id`, `email`, `pwd`, `removed`) VALUES (2, 'admin@example.com', '{bcrypt}$2a$12$cfXEFJI/C4YSGDuj8r6KnOeKHTd82W022S8lHTZFgRBqSvtahKVGm', 0);

-- Password: 123
INSERT  INTO `user_account` (`customer_id`, `email`, `pwd`, `removed`) VALUES (1, 'tf', '{bcrypt}$2a$10$.EGF/9QGp2eXZT/ZX4hdm.PtRZyn19DucE4AKChjUHP/U/J43YB2y', 0);
