

# Liquibase?

Trước đây:

```text
dev tự chạy sql
staging tự chạy sql
prod DBA tự chạy sql
```

→ rất dễ:

```text
missing script
sai thứ tự
quên migration
schema lệch môi trường
```

Liquibase biến DB schema thành:

```text
version-controlled
repeatable
traceable
automated
```

giống cách Git quản lý source code.

---

# 1. Developer tạo migration mới


```text
- tạo table
- add column
- create index
- update data
- add constraint
```

Developer tạo 1 changeset mới:

```yaml
# db.changelog-002-user.yaml

databaseChangeLog:
  - changeSet:
      id: 20260525-create-users
      author: mydao
      changes:
        - createTable:
            tableName: users
            columns:
              - column:
                  name: id
                  type: bigint
                  constraints:
                    primaryKey: true

              - column:
                  name: username
                  type: varchar(100)
```

Sau đó include vào master changelog:

```yaml
databaseChangeLog:
  - include:
      file: db/changelog/db.changelog-001-init.yaml

  - include:
      file: db/changelog/db.changelog-002-user.yaml
```

---

# 2. Application start lên

Khi Spring Boot startup:

```text
Spring Boot
    ↓
Liquibase AutoConfiguration
    ↓
Liquibase được initialize
```

Nếu config:

```yaml
spring:
  liquibase:
    enabled: true
    change-log: classpath:/db/changelog/db.changelog-master.yaml
```

thì Spring sẽ tự gọi Liquibase.

---

# 3. Liquibase connect tới DB

Liquibase dùng chính datasource của Spring:

```text
Spring DataSource
    ↓
JDBC Connection
    ↓
Database
```

---

# 4. Liquibase kiểm tra bảng metadata

Liquibase tạo và dùng 2 bảng đặc biệt:

## DATABASECHANGELOG

Lưu lịch sử migration đã chạy:

```text
ID
AUTHOR
FILENAME
DATEEXECUTED
MD5SUM
ORDEREXECUTED
```

Ví dụ:

| ID                    | AUTHOR | FILE                       |
| --------------------- | ------ | -------------------------- |
| 20260525-create-users | mydao  | db.changelog-002-user.yaml |

---

## DATABASECHANGELOGLOCK

Dùng để lock migration.

Mục tiêu:

```text
chỉ 1 instance được migrate tại 1 thời điểm
```

Rất quan trọng khi:

```text
multiple pods
multiple servers
k8s deployment
autoscaling
```

---

# 5. Liquibase parse changelog

Liquibase đọc:

```text
master changelog
    ↓
include files
    ↓
changesets
```

Ví dụ:

```text
db.changelog-master.yaml
    ↓
001-init.yaml
002-user.yaml
003-order.yaml
```

---

# 6. So sánh với DATABASECHANGELOG

Liquibase check:

```text
changeset này đã chạy chưa?
```

Dựa trên:

```text
(id + author + filepath)
```

Nếu:

```text
đã chạy
→ skip
```

Nếu:

```text
chưa chạy
→ execute
```

---

# 7. Execute SQL

Liquibase convert YAML/XML/JSON thành SQL thật.

Liquibase generate SQL theo DB dialect.

---

# 8. Commit transaction

Nếu thành công:

```text
execute SQL
    ↓
commit
    ↓
insert record vào DATABASECHANGELOG
```

Nếu lỗi:

```text
rollback transaction
```

---

# 9. Application start hoàn tất

Sau khi migration xong:

```text
Liquibase done
    ↓
Spring Boot hoàn tất startup
    ↓
Application ready
```

---

# Flow tổng thể

```text
Spring Boot Start
        ↓
Liquibase Init
        ↓
Connect DB
        ↓
Acquire DATABASECHANGELOGLOCK
        ↓
Read changelog files
        ↓
Check DATABASECHANGELOG
        ↓
Find unapplied changesets
        ↓
Generate SQL
        ↓
Execute SQL
        ↓
Commit
        ↓
Insert migration history
        ↓
Release lock
        ↓
App startup completed
```

---

# Thực tế trong CI/CD

Flow thường là:

```text
Developer tạo changeset
        ↓
Commit Git
        ↓
CI build image
        ↓
Deploy staging
        ↓
Liquibase migrate staging DB
        ↓
Test OK
        ↓
Deploy production
        ↓
Liquibase migrate prod DB
```

---

# Những điều rất quan trọng trong thực tế

## 1. Không sửa changeset cũ

Vì checksum sẽ mismatch:

```text
Validation Failed:
MD5Sum Check Failed
```

---

## 2. Migration phải backward compatible

Ví dụ rollout nhiều pod:

```text
Pod A dùng schema cũ
Pod B dùng schema mới
```

Nên migration thường theo phase:

```text
1. add nullable column
2. deploy app mới
3. backfill data
4. add constraint
5. remove old column
```

---

## 3. Tránh migration nặng khi startup

Ví dụ:

```sql
ALTER TABLE huge_table ...
CREATE INDEX ...
UPDATE millions rows ...
```

Có thể làm app startup rất lâu.

Production thường:

```text
CI/CD chạy liquibase riêng
```

thay vì để app tự migrate lúc startup.

---

