package mydao.SpringPractice.springsecurity.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mydao.SpringPractice.springsecurity.common.JwtTokenUtil;
import mydao.SpringPractice.springsecurity.common.SecurityConstants;
import mydao.SpringPractice.springsecurity.config.JwtUser;
import mydao.SpringPractice.springsecurity.dto.AuthTokenResponse;
import mydao.SpringPractice.springsecurity.dto.LoginRequest;
import mydao.SpringPractice.springsecurity.dto.RefreshTokenRequest;
import mydao.SpringPractice.system.entity.User;
import mydao.SpringPractice.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Slf4j
public class AuthService {
    private final UserService userService;
    private final StringRedisTemplate stringRedisTemplate;
    private final CurrentUserService currentUserService;

    public AuthTokenResponse createToken(LoginRequest loginRequest) {
        User user = userService.find(loginRequest.getEmail());
        if (!userService.check(loginRequest.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("The user name or password is not correct.");
        }
        return createTokenResponse(user, Boolean.TRUE.equals(loginRequest.getRememberMe()));
    }

    public AuthTokenResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        if (refreshTokenRequest == null || refreshTokenRequest.refreshToken() == null || refreshTokenRequest.refreshToken().isBlank()) {
            throw new BadCredentialsException("Refresh token is required.");
        }

        String refreshToken = JwtTokenUtil.withTokenPrefix(refreshTokenRequest.refreshToken());
        if (!JwtTokenUtil.isRefreshToken(refreshToken)) {
            throw new BadCredentialsException("Invalid refresh token.");
        }

        String userId = JwtTokenUtil.getId(refreshToken);
        String storedRefreshToken = stringRedisTemplate.opsForValue().get(refreshTokenKey(userId));
        if (!refreshToken.equals(storedRefreshToken)) {
            throw new BadCredentialsException("Refresh token is not valid.");
        }

        User user = userService.find(JwtTokenUtil.getUsername(refreshToken));
        return createTokenResponse(user, false);
    }

    private AuthTokenResponse createTokenResponse(User user, boolean rememberMe) {
        JwtUser jwtUser = new JwtUser(user);
        if (!jwtUser.isEnabled()) {
            throw new BadCredentialsException("User is forbidden to login");
        }
        List<String> authorities = jwtUser.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        String userId = user.getId().toString();
        String accessToken = JwtTokenUtil.createToken(user.getUserName(), userId, authorities, rememberMe);
        String refreshToken = JwtTokenUtil.createRefreshToken(user.getUserName(), userId);
        long accessExpiration = rememberMe ? SecurityConstants.EXPIRATION_REMEMBER : SecurityConstants.EXPIRATION;
        stringRedisTemplate.opsForValue().set(userId, accessToken, accessExpiration, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(refreshTokenKey(userId), refreshToken, SecurityConstants.REFRESH_EXPIRATION, TimeUnit.SECONDS);
        return new AuthTokenResponse(accessToken, refreshToken);
    }

    private String refreshTokenKey(String userId) {
        return SecurityConstants.REFRESH_TOKEN_KEY_PREFIX + userId;
    }

    public void removeToken() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                log.warn("No authenticated user found for logout");
                return;
            }

            User currentUser = currentUserService.getCurrentUser();
            if (currentUser != null && currentUser.getId() != null) {
                String userId = currentUser.getId().toString();
                log.info("Removing token for user ID: {}", userId);
                Boolean deleted = stringRedisTemplate.delete(userId);
                stringRedisTemplate.delete(refreshTokenKey(userId));
                log.info("Token deletion result: {}", deleted);
            } else {
                log.warn("User ID is null, cannot remove token");
            }
        } catch (UsernameNotFoundException ex) {
            log.error("User not found during logout: {}", ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Error during logout: {}", ex.getMessage());
            throw ex;
        }
    }
}
