-- liquibase formatted sql
-- changeset author:004

INSERT IGNORE INTO `users` (`email`, `first_name`, `last_name`, `password`, `role`)
VALUES (
    'admin',
    'admin',
    'admin',
    '$2a$10$.u9e7mGjCVL6UEeJmheiTOsDcAaPHbtHBxWGbB1aqWQ1.qzA0jWIq',
    'ROLE_ADMIN'
    );