package mydao.SpringPractice.springsecurity.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

/**
 * AuthenticationEntryPoint is used to handle exceptions
 *      when anonymous users access resources that require permissions.
 */
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    /**
     * requires permissions without providing a token, or when the token is incorrect or expired
     * response: 401
     */
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, authException.getMessage());
    }
}
