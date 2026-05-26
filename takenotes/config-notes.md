# Liquibase Với Spring Boot 4
Spring Boot 4 bắt đầu modularize nhiều starter/auto-config hơn so với 2.x/3.x.

Nên có thể xảy ra case:

```text
liquibase-core có trong classpath
NHƯNG
LiquibaseAutoConfiguration không được activate
```

`spring-boot-liquibase` giải quyết đúng vấn đề đó.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-liquibase</artifactId>
</dependency>
```
[OLD-Ver] Trong khi liquibase-core chỉ là thư viện Liquibase:

```xml
<dependency>
    <groupId>org.liquibase</groupId>
    <artifactId>liquibase-core</artifactId>
</dependency>
```

---
# File .sql trong liquibase

File .sql phải có format Liquibase formatted SQL

```sql
--liquibase formatted sql

--changeset mydt:02-create-role-data
INSERT INTO `spring_practice`.`role` (`id`, `updated_by`, `description`, `name`)
VALUES ('1', 'admin', 'User role', 'USER',
        ('2', 'admin', 'Admin role', 'ADMIN');
```
