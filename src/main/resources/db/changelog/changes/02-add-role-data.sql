--liquibase formatted sql

--changeset mydt:02-add-role-data
INSERT INTO role (id, updated_by, description, name)
VALUES (3, 'admin', 'Manager role', 'MANAGER'),
        (4, 'admin', 'Temp User role', 'TEMP_USER');

