package mydao.SpringPractice.springsecurity.dto;

import lombok.Value;

@Value
public class LoginRequest {
    String username;
    String password;
    Boolean rememberMe;
}

/**
 * the @Value annotation is the immutable variant of @Data
 *  automatically marks a class as final (not contain Setter) and all fields as private and final
 *  ensuring thread-safe data immutability
 *
 *  @ToString
 *  @EqualsAndHashCode
 *  @AllArgsConstructor
 *  @FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
 *  @Getter
 */
