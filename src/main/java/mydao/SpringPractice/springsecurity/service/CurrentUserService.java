package mydao.SpringPractice.springsecurity.service;

import lombok.extern.slf4j.Slf4j;
import mydao.SpringPractice.system.entity.User;
import mydao.SpringPractice.system.exception.UserNameNotFoundException;
import mydao.SpringPractice.system.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class CurrentUserService {

    private final UserService userService;
    public CurrentUserService(UserService userService) {
        this.userService = userService;
    }

    public User getCurrentUser() {
        String username = getCurrentUserName();
        if (username == null || username.isEmpty()) {
            log.error("No username found in security context");
            Map<String, Object> data = new HashMap<>();
            data.put("message", "User information not found");
            throw new UserNameNotFoundException(data);
        }
        log.info("Getting current user with username: {}", username);
        return userService.find(username);
    }

    private String getCurrentUserName() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null) {
            log.info("Authentication principal: {}, type: {}",
                    authentication.getPrincipal(),
                    authentication.getPrincipal().getClass().getName());
            return (String) authentication.getPrincipal();
        }
        return null;
    }
}
