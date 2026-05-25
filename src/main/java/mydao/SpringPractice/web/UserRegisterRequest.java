package mydao.SpringPractice.web;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import mydao.SpringPractice.system.entity.User;
import mydao.SpringPractice.system.validator.FullName;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisterRequest {
    @NotBlank
    private String userName;
    @NotBlank
    private String password;
    @FullName
    @NotBlank
    private String fullName;

    public User toUser() {
        return User.builder()
                .fullName(this.getFullName())
                .userName(this.getUserName())
                .enabled(true)
                .build();
    }
}
