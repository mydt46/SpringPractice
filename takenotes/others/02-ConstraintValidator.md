`ConstraintValidator` dùng để tạo **custom validation annotation** khi các annotation có sẵn như `@NotNull`, `@Size`, `@Email`, `@Pattern` không đủ đáp ứng business rule.

Ví dụ bạn muốn validate:

```text
- password phải mạnh
- username không chứa ký tự đặc biệt
- ngày kết thúc phải sau ngày bắt đầu
- enum value hợp lệ
- email không trùng trong DB
- request chỉ hợp lệ khi field A + field B thỏa điều kiện
```

---

## 1. ConstraintValidator giải quyết vấn đề gì?

Thay vì viết validation rải rác trong service:

```java
if (!isStrongPassword(request.getPassword())) {
    throw new BadRequestException("Weak password");
}
```

Bạn có thể gom rule thành annotation:

```java
@StrongPassword
private String password;
```

Ưu điểm:

```text
- validation rõ ràng ngay trên DTO/entity
- tái sử dụng được
- tách validation khỏi business service
- tích hợp tốt với @Valid / @Validated
```

---

## 2. Flow chính

```text
Client gửi request
        ↓
Controller nhận @RequestBody @Valid
        ↓
Spring gọi Bean Validation
        ↓
Annotation custom được phát hiện
        ↓
ConstraintValidator được gọi
        ↓
isValid(...) trả true/false
        ↓
Nếu false → MethodArgumentNotValidException
        ↓
Trả lỗi validation cho client
```


---

## 3. Cách config custom validator

### Step 1: Tạo annotation

```java
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = StrongPasswordValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPassword {

    String message() default "Password is not strong enough";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
```

---

### Step 2: Tạo validator

```java
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator
        implements ConstraintValidator<StrongPassword, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // để @NotBlank xử lý null/empty
        }

        return value.length() >= 8
                && value.matches(".*[A-Z].*")
                && value.matches(".*[a-z].*")
                && value.matches(".*\\d.*")
                && value.matches(".*[^a-zA-Z0-9].*");
    }
}
```

---

### Step 3: Dùng trong DTO

```java
public class RegisterRequest {

    @NotBlank
    private String username;

    @NotBlank
    @StrongPassword
    private String password;
}
```

---

## 4. Validate nhiều field cùng lúc

Ví dụ rule:

```text
endDate phải sau startDate
```

Không nên đặt ở field riêng lẻ. Nên đặt ở class level.

### Annotation

```java
@Documented
@Constraint(validatedBy = ValidDateRangeValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDateRange {

    String message() default "endDate must be after startDate";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
```

### DTO

```java
@ValidDateRange
public class CreatePromotionRequest {

    private LocalDate startDate;

    private LocalDate endDate;

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
}
```

### Validator

```java
public class ValidDateRangeValidator
        implements ConstraintValidator<ValidDateRange, CreatePromotionRequest> {

    @Override
    public boolean isValid(CreatePromotionRequest value,
                           ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        if (value.getStartDate() == null || value.getEndDate() == null) {
            return true; // để @NotNull xử lý riêng
        }

        return value.getEndDate().isAfter(value.getStartDate());
    }
}
```

---

## 5. Custom message cho field cụ thể

Với class-level validation, lỗi mặc định thường nằm ở object, không phải field. Có thể gắn lỗi vào `endDate`:

```java
@Override
public boolean isValid(CreatePromotionRequest value,
                       ConstraintValidatorContext context) {
    if (value == null || value.getStartDate() == null || value.getEndDate() == null) {
        return true;
    }

    boolean valid = value.getEndDate().isAfter(value.getStartDate());

    if (!valid) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("endDate must be after startDate")
                .addPropertyNode("endDate")
                .addConstraintViolation();
    }

    return valid;
}
```

---

## 6. Có inject Spring Bean vào Validator được không?

Có.

Ví dụ validate email không được trùng:

```java
@Component
public class UniqueEmailValidator
        implements ConstraintValidator<UniqueEmail, String> {

    private final UserRepository userRepository;

    public UniqueEmailValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (email == null || email.isBlank()) {
            return true;
        }

        return !userRepository.existsByEmail(email);
    }
}
```

Annotation:

```java
@Documented
@Constraint(validatedBy = UniqueEmailValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface UniqueEmail {

    String message() default "Email already exists";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
```

Dùng:

```java
@NotBlank
@Email
@UniqueEmail
private String email;
```

---

## 7. Best practices thực tế

### 1. Dùng custom validator cho validation rule, không dùng cho business flow phức tạp

Nên dùng:

```text
- format hợp lệ
- rule đơn giản
- check cross-field
- check tồn tại/trùng lặp cơ bản
```

Không nên nhồi vào validator:

```text
- tạo order
- trừ tồn kho
- gọi payment gateway
- gửi email
- update database
```

---

### 2. Null thường nên return true

Trong custom validator:

```java
if (value == null) {
    return true;
}
```

Vì null nên để annotation khác xử lý:

```java
@NotNull
@NotBlank
```

Nếu `@StrongPassword` tự xử lý luôn null, message có thể bị lẫn:

```text
Password is not strong enough
```

thay vì:

```text
Password is required
```

---

### 3. Validator nên stateless

Không nên lưu state theo request:

```java
private String currentEmail; // không nên
```

Validator có thể được reuse. Hãy coi nó như singleton/stateless component.

---

### 4. Tách DTO validation và Entity validation

Thực tế nên validate chủ yếu ở DTO request:

```java
CreateUserRequest
UpdateUserRequest
SearchOrderRequest
```

Không nên nhồi quá nhiều annotation business vào Entity, vì entity có thể được dùng trong nhiều flow khác nhau.

---

### 5. Đặt tên annotation theo business language

Tốt:

```java
@StrongPassword
@ValidDateRange
@UniqueEmail
@ExistingProductId
```

Không rõ nghĩa:

```java
@CustomValid
@CheckValid
@MyValidator
```

---

### 6. Với DB check, vẫn cần unique constraint ở database

`@UniqueEmail` chỉ giúp báo lỗi đẹp sớm hơn. Nó không chống được race condition hoàn toàn.

Ví dụ 2 request cùng lúc:

```text
Request A check email chưa tồn tại → true
Request B check email chưa tồn tại → true
Request A insert thành công
Request B insert lỗi duplicate key
```

Vì vậy vẫn cần:

```sql
ALTER TABLE users ADD CONSTRAINT uk_users_email UNIQUE (email);
```

---

### 7. Viết GlobalExceptionHandler để trả lỗi đẹp

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        ex.getBindingResult().getGlobalErrors()
                .forEach(error -> errors.put(error.getObjectName(), error.getDefaultMessage()));

        return ResponseEntity.badRequest().body(errors);
    }
}
```

---

## 8. Trade-off / điểm cần chú ý

### 1. Có thể làm validation bị “ẩn”

Nhìn service có vẻ không validate gì, nhưng validation đã nằm ở annotation.

Điều này tốt nếu team thống nhất convention, nhưng gây khó debug nếu annotation quá nhiều.

---

### 2. Validator gọi DB có thể ảnh hưởng performance

Ví dụ DTO có list 100 item, mỗi item validate product id:

```text
100 item → 100 query existsById
```

Dễ tạo N+1 query.

Case này nên validate theo batch trong service:

```text
collect productIds
query 1 lần
compare result
```

---

### 3. Không thay thế database constraint

Validator chạy ở application layer. Nó không đảm bảo dữ liệu đúng nếu:

```text
- app khác insert vào DB
- batch job bypass validation
- native SQL update
- race condition
```

Database constraint vẫn là lớp bảo vệ cuối.

---

### 4. Không phù hợp với business logic nhiều context

Ví dụ:

```text
admin update user thì email có thể trùng tạm thời
user register thì email không được trùng
import file thì cho phép skip invalid rows
```

Nếu rule phụ thuộc context nhiều, service-level validation có thể rõ ràng hơn.

---

## Tóm gọn

`ConstraintValidator` phù hợp khi bạn muốn tạo annotation validation riêng:

```java
@StrongPassword
@UniqueEmail
@ValidDateRange
```

Nó giúp:

```text
- code sạch hơn
- validation reusable
- tích hợp tự nhiên với @Valid
- tách validation khỏi service
```

Nhưng cần nhớ:

```text
- không dùng cho business flow nặng
- không thay DB constraint
- cẩn thận khi validator gọi DB
- nên stateless
- null thường return true và để @NotNull/@NotBlank xử lý
```
