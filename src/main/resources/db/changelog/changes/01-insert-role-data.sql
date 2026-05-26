--liquibase formatted sql

--changeset mydt:01-insert-role-data
INSERT INTO role (id, updated_by, description, name)
VALUES (1, 'admin', 'User role', 'USER'),
        (2, 'admin', 'Admin role', 'ADMIN');

