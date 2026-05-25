package mydao.SpringPractice.springsecurity.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

/**
 * AccessDeniedHandler is used to handle exceptions
 *      when an authenticated user accesses a resource without permission.
 */
public class JwtAccessDeniedHandler implements AccessDeniedHandler {
    /**
     * requires permissions but lacks sufficient permissions
     * response: 403
     */
    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException)
            throws IOException {
        accessDeniedException = new AccessDeniedException("Sorry you don not enough permissions to access it!");
        response.sendError(HttpServletResponse.SC_FORBIDDEN, accessDeniedException.getMessage());
    }
}
