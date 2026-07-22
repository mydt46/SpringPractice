package mydao.SpringPractice.springsecurity.service;

import mydao.SpringPractice.springsecurity.dto.AuthTokenResponse;
import mydao.SpringPractice.springsecurity.dto.LoginRequest;
import mydao.SpringPractice.springsecurity.dto.RefreshTokenRequest;
import mydao.SpringPractice.system.entity.Role;
import mydao.SpringPractice.system.entity.User;
import mydao.SpringPractice.system.entity.UserRole;
import mydao.SpringPractice.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userService, stringRedisTemplate, currentUserService);
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void createToken_ValidCredentials_ReturnsAccessAndRefreshTokens() {
        User user = enabledUser();
        LoginRequest request = new LoginRequest("john@example.com", "password", false);

        when(userService.find("john@example.com")).thenReturn(user);
        when(userService.check("password", "encoded-password")).thenReturn(true);

        AuthTokenResponse response = authService.createToken(request);

        assertThat(response.accessToken()).startsWith("Bearer ");
        assertThat(response.refreshToken()).startsWith("Bearer ");
        verify(valueOperations).set(eq("1"), eq(response.accessToken()), anyLong(), eq(TimeUnit.SECONDS));
        verify(valueOperations).set(eq("refresh:1"), eq(response.refreshToken()), anyLong(), eq(TimeUnit.SECONDS));
    }

    @Test
    void refreshToken_ValidStoredRefreshToken_RotatesTokens() {
        User user = enabledUser();
        LoginRequest loginRequest = new LoginRequest("john@example.com", "password", false);

        when(userService.find("john@example.com")).thenReturn(user);
        when(userService.check("password", "encoded-password")).thenReturn(true);
        AuthTokenResponse loginResponse = authService.createToken(loginRequest);

        String rawRefreshToken = loginResponse.refreshToken().replace("Bearer ", "");
        when(valueOperations.get("refresh:1")).thenReturn(loginResponse.refreshToken());
        when(userService.find("john@example.com")).thenReturn(user);

        AuthTokenResponse refreshed = authService.refreshToken(new RefreshTokenRequest(rawRefreshToken));

        assertThat(refreshed.accessToken()).startsWith("Bearer ");
        assertThat(refreshed.refreshToken()).startsWith("Bearer ");
        assertThat(refreshed.refreshToken()).isNotEqualTo(loginResponse.refreshToken());
        verify(valueOperations).set(eq("1"), eq(refreshed.accessToken()), anyLong(), eq(TimeUnit.SECONDS));
        verify(valueOperations).set(eq("refresh:1"), eq(refreshed.refreshToken()), anyLong(), eq(TimeUnit.SECONDS));
    }

    private User enabledUser() {
        User user = User.builder()
                .id(1L)
                .userName("john@example.com")
                .fullName("John Example")
                .password("encoded-password")
                .enabled(true)
                .build();
        Role role = new Role("USER", "User");
        user.setUserRoles(new ArrayList<>(List.of(new UserRole(user, role))));
        return user;
    }
}
