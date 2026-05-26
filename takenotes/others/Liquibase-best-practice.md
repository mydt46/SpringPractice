**Liquibase - versioning database**:

## 1. Treat database changes like source code

Lưu changelog trong Git, review qua PR, deploy cùng version application
<--> Liquibase quản lý thay đổi bằng **changeset**, đây là đơn vị change cơ bản trong changelog. ([Liquibase Documentation][1])

Ví dụ cấu trúc:

```text
src/main/resources/db/changelog/
  db.changelog-master.yaml
  changes/
    01-init-table.sql
    02-create-role-data.sql
```

`db.changelog-master.yaml`:

```yaml
databaseChangeLog:
  - include:
      file: db/changelog/changes/01-init-table.sql
  - include:
      file: db/changelog/changes/02-create-role-data.sql
```

## 2. Không sửa changeset đã chạy

Sau khi changeset đã được apply vào DB, **không edit lại nó**. Vì Liquibase lưu checksum trong bảng `DATABASECHANGELOG`.

Sai:

```yaml
# Đã chạy rồi, sau đó sửa lại column/type
- changeSet:
    id: 002-add-user-email
    author: mydao
```

Đúng: tạo changeset mới.

```yaml
- changeSet:
    id: 004-alter-user-email-length
    author: mydao
    changes:
      - modifyDataType:
          tableName: users
          columnName: email
          newDataType: varchar(255)
```

## 3. Đặt `id` rõ ràng, unique

Nên dùng format dễ trace:

```text
YYYYMMDD-HHMM-short-description
```

Ví dụ:

```yaml
- changeSet:
    id: 20260525-2100-create-users-table
    author: mydao
```

Tránh dùng id quá chung như:

```text
1
2
test
update-table
```

## 4. Mỗi changeset nên nhỏ và có mục đích rõ

Tốt:

```yaml
create-users-table
add-index-users-email
add-column-users-status
```

Không nên gom quá nhiều thứ trong một changeset:

```yaml
create-20-tables-and-insert-data
```

Vì khi rollback/debug/review sẽ rất khó.

## 5. Luôn nghĩ tới rollback

Liquibase có command rollback để quay DB về trạng thái trước một tag/version. ([Liquibase Documentation][2])

Ví dụ:

```yaml
- changeSet:
    id: 20260525-2100-add-status-to-users
    author: mydao
    changes:
      - addColumn:
          tableName: users
          columns:
            - column:
                name: status
                type: varchar(20)
                defaultValue: ACTIVE
    rollback:
      - dropColumn:
          tableName: users
          columnName: status
```

Đặc biệt cần rollback rõ ràng cho:

```text
drop table
drop column
delete data
update data
rename column
```

## 6. Dùng preconditions để tránh lỗi khi deploy

Ví dụ chỉ tạo index nếu index chưa tồn tại:

```yaml
- changeSet:
    id: 20260525-2110-add-index-users-email
    author: mydao
    preConditions:
      - onFail: MARK_RAN
      - not:
          indexExists:
            indexName: idx_users_email
    changes:
      - createIndex:
          tableName: users
          indexName: idx_users_email
          columns:
            - column:
                name: email
```

Preconditions giúp kiểm tra trạng thái DB trước khi chạy changeset, có thể halt, skip, mark ran hoặc warning. ([liquibase.org][3])

## 7. Không dùng changelog khác nhau cho từng environment

Nên có **một bộ changelog chung** cho dev/staging/prod. Khác biệt môi trường thì xử lý bằng `context`, `label`, property hoặc precondition. Liquibase hỗ trợ context/label để kiểm soát changeset nào được chạy trong migration. ([Liquibase Documentation][4])

Ví dụ seed data chỉ chạy local/dev:

```yaml
- changeSet:
    id: 20260525-2120-insert-dev-users
    author: mydao
    context: dev
    changes:
      - insert:
          tableName: users
          columns:
            - column:
                name: username
                value: test_user
```

## 8. Tách schema migration và test/dev data

Không nên để data test chạy vào production.

```text
db/changelog/schema/
db/changelog/data/dev/
db/changelog/data/test/
```

Seed data nên dùng `context: dev` hoặc `context: test`.

## 9. Với Spring Boot, cấu hình rõ changelog

```yaml
spring:
  liquibase:
    change-log: classpath:/db/changelog/db.changelog-master.yaml
    enabled: true
```

Với production, thường nên để migration chạy trong CI/CD hoặc deployment step riêng, thay vì để nhiều instance app cùng tự migrate khi startup.

## 10. Cẩn thận với dữ liệu lớn

Tránh changeset kiểu:

```sql
UPDATE big_table SET status = 'ACTIVE';
```

Nếu bảng lớn, nên:

```text
- chạy theo batch
- thêm column nullable trước
- backfill dữ liệu từng phần
- sau đó mới add NOT NULL constraint
- tạo index cẩn thận, tránh lock lâu
```

## 11. Không lưu secret trong changelog

Không commit password, token, private key, production credential vào changelog. Database credentials nên đi qua environment variables, CI/CD secrets hoặc config riêng.

## 12. Checklist thực tế trước khi merge migration

Trước khi merge PR, nên check:

```text
[ ] changeset id unique
[ ] không sửa changeset cũ đã chạy
[ ] rollback hợp lý
[ ] có precondition nếu cần
[ ] không chứa test data cho production
[ ] chạy được trên local clean database
[ ] chạy được trên database đã có dữ liệu
[ ] impact tới bảng lớn/index/constraint đã được cân nhắc
```

Rule dễ nhớ:

> **Changelog là lịch sử database. Không rewrite lịch sử, chỉ thêm migration mới.**

[1]: https://docs.liquibase.com/secure/user-guide-5-1-1/what-is-a-changeset?utm_source=chatgpt.com "Secure 5.1: What is a Changeset?"
[2]: https://docs.liquibase.com/secure/reference-guide-5-1-1/init-update-and-rollback-commands/rollback?utm_source=chatgpt.com "rollback"
[3]: https://www.liquibase.org/get-started/core-usage/liquibase-core-concepts-author-database-changes?utm_source=chatgpt.com "Core Liquibase Concepts | Author Database Changes"
[4]: https://docs.liquibase.com/secure/user-guide-5-1-1/what-is-a-changelog?utm_source=chatgpt.com "Secure 5.1: What is a Changelog?"
