-- liquibase formatted sql
-- changeset author:002

CREATE TABLE `cards` (
  `id` int NOT NULL AUTO_INCREMENT,
  `balance` decimal(38,2) NOT NULL,
  `card_number` varchar(255) NOT NULL,
  `expiration_date` date DEFAULT NULL,
  `status` enum('ACTIVE','BLOCKED','EXPIRED') NOT NULL,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqualp9iflk959u561wanavuj1` (`card_number`),
  KEY `FKcmanafgwbibfijy2o5isfk3d5` (`user_id`),
  CONSTRAINT `FKcmanafgwbibfijy2o5isfk3d5` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;