-- liquibase formatted sql
-- changeset author:003

CREATE TABLE `transactions` (
  `id` int NOT NULL AUTO_INCREMENT,
  `amount` decimal(38,2) NOT NULL,
  `successfully_completed` bit(1) NOT NULL,
  `operation_time` datetime(6) NOT NULL,
  `from_card_id` int NOT NULL,
  `to_card_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2rjf7q3aokek0bc3817l80p77` (`from_card_id`),
  KEY `FKrjipfg1tkqdhun7vvoe5m6rca` (`to_card_id`),
  CONSTRAINT `FK2rjf7q3aokek0bc3817l80p77` FOREIGN KEY (`from_card_id`) REFERENCES `cards` (`id`),
  CONSTRAINT `FKrjipfg1tkqdhun7vvoe5m6rca` FOREIGN KEY (`to_card_id`) REFERENCES `cards` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;