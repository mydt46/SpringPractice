
---

## 1. JpaAuditing?

`JpaAuditing` dùng để **tự động fill các field audit** cho entity, ví dụ:

```java
createdAt
updatedAt
createdBy
updatedBy
```

Thay vì mỗi lần save/update bạn phải tự set thủ công:

```java
user.setCreatedAt(LocalDateTime.now());
user.setUpdatedAt(LocalDateTime.now());
user.setCreatedBy(currentUsername);
user.setUpdatedBy(currentUsername);
userRepository.save(user);
```

Vấn đề:

```text
- code bị lặp ở nhiều service
- dễ quên set updatedAt
- logic audit bị rải rác
- khó thống nhất format/timezone/user
```

Dùng `JpaAuditing`, Spring tự xử lý:

```java
@CreatedDate
private LocalDateTime createdAt;

@LastModifiedDate
private LocalDateTime updatedAt;

@CreatedBy
private String createdBy;

@LastModifiedBy
private String updatedBy;
```

---

## 2. Flow chính của JpaAuditing

Flow khi insert:

```text
Client gọi API
        ↓
Service gọi repository.save(entity)
        ↓
JPA chuẩn bị persist entity
        ↓
AuditingEntityListener được trigger
        ↓
Spring fill @CreatedDate, @CreatedBy, @LastModifiedDate, @LastModifiedBy
        ↓
Hibernate insert vào DB
```

Flow khi update:

```text
Client gọi API
        ↓
Load entity từ DB
        ↓
Thay đổi field
        ↓
Transaction commit / dirty checking
        ↓
AuditingEntityListener được trigger
        ↓
Spring update @LastModifiedDate, @LastModifiedBy
        ↓
Hibernate update DB
```

---

## 3. Config cơ bản

### Step 1: Enable auditing

```java
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
```

---

### Step 2: Tạo base audit entity

```java
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
```

Entity kế thừa:

```java
@Entity
@Table(name = "users")
public class User extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
}
```

---

## 4. Nếu cần createdBy / updatedBy

### Step 1: thêm field

```java
@CreatedBy
@Column(name = "created_by", updatable = false)
private String createdBy;

@LastModifiedBy
@Column(name = "updated_by")
private String updatedBy;
```

---

### Step 2: tạo `AuditorAware`

```java
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        return Optional.of("system");
    }
}
```

Nếu dùng Spring Security:

```java
@Component
public class SecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.of("system");
        }

        return Optional.of(authentication.getName());
    }
}
```

Config:

```java
@Configuration
@EnableJpaAuditing(auditorAwareRef = "securityAuditorAware")
public class JpaAuditingConfig {
}
```

---

## 5. Best practices thực tế

### 1. Dùng `Instant` thay vì `LocalDateTime`

Nên dùng:

```java
private Instant createdAt;
private Instant updatedAt;
```

Vì `Instant` rõ ràng là UTC timestamp.

Tránh dùng nếu hệ thống nhiều timezone:

```java
private LocalDateTime createdAt;
```

---

### 2. Tách audit field vào base class

Nên có:

```java
@MappedSuperclass
public abstract class AuditableEntity {
}
```

Không nên copy field audit vào từng entity.

---

### 3. Không cho update `createdAt`, `createdBy`

```java
@Column(updatable = false)
private Instant createdAt;

@Column(updatable = false)
private String createdBy;
```

---

### 4. Không expose audit field tùy tiện cho client update

DTO request không nên có:

```java
createdAt
updatedAt
createdBy
updatedBy
```

Client không nên tự truyền các field này.

---

### 5. Dùng DB migration để tạo column

Nếu dùng Liquibase/Flyway, nên tạo column rõ ràng:

```sql
created_at timestamp not null,
updated_at timestamp not null,
created_by varchar(100),
updated_by varchar(100)
```

Đừng phụ thuộc vào Hibernate `ddl-auto`.

---

### 6. Với batch/job, dùng auditor là `system`

Ví dụ:

```text
API user update     → updated_by = username
Scheduled job update → updated_by = system
Kafka consumer       → updated_by = kafka-consumer
```

---

## 6. Trade-off / điểm cần chú ý

### 1. Chỉ hoạt động khi đi qua JPA lifecycle

JpaAuditing hoạt động tốt với:

```java
repository.save(entity)
dirty checking trong transaction
```

Nhưng không tự chạy với native SQL:

```java
@Modifying
@Query(value = "UPDATE users SET username = ? WHERE id = ?", nativeQuery = true)
```

Lúc này `updated_at` sẽ **không tự update**, trừ khi bạn set trong SQL:

```sql
UPDATE users
SET username = ?,
    updated_at = CURRENT_TIMESTAMP
WHERE id = ?
```

---

### 2. Bulk update JPQL cũng có thể bypass auditing

Ví dụ:

```java
@Modifying
@Query("UPDATE User u SET u.status = :status WHERE u.id = :id")
void updateStatus(...);
```

Câu này update trực tiếp DB, không trigger entity listener như update entity bình thường.

---

### 3. Auditing không thay thế audit log/history

JpaAuditing chỉ lưu trạng thái cuối:

```text
created_at
updated_at
created_by
updated_by
```

Nó không trả lời được:

```text
ai đã đổi field nào?
giá trị cũ là gì?
giá trị mới là gì?
đổi lúc nào?
```

Nếu cần audit history, nên dùng:

```text
Hibernate Envers
custom audit_log table
database trigger
CDC/event log
```

---

### 4. Có thể tăng số lần update ngoài ý muốn

Nếu entity bị dirty, `updatedAt` sẽ đổi. Với những flow phức tạp, có thể bạn thấy record bị update timestamp dù business data thay đổi rất ít.

---

### 5. Phụ thuộc vào application time

`@CreatedDate`, `@LastModifiedDate` thường lấy thời gian từ application JVM.

Nếu nhiều server lệch giờ, audit time có thể không chuẩn. Nên:

```text
- đồng bộ NTP
- dùng UTC
- hoặc dùng DB default/current_timestamp nếu muốn DB là source of truth
```

---

## 7. Khi nào nên dùng JpaAuditing?

Nên dùng khi bạn cần audit cơ bản:

```text
created_at
updated_at
created_by
updated_by
```

Cho các entity như:

```text
User
Order
Product
Invoice
Task
Customer
```

Không đủ nếu bạn cần audit chi tiết kiểu:

```text
field-level history
version history
legal/compliance audit
restore previous version
```

---

## Tóm gọn

`JpaAuditing` giúp bạn tự động hóa các field audit cơ bản trong entity.

```text
Ưu điểm:
- giảm code lặp
- thống nhất audit field
- dễ maintain
- phù hợp CRUD app

Nhược điểm:
- không chạy với native SQL/bulk update
- không lưu lịch sử thay đổi chi tiết
- phụ thuộc JPA lifecycle
- cần xử lý cẩn thận với timezone/current user
```
