package mydao.SpringPractice.springsecurity.filter;

import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import mydao.SpringPractice.springsecurity.common.JwtTokenUtil;
import mydao.SpringPractice.springsecurity.common.SecurityConstants;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * The filter processes all HTTP requests
 *  and checks for the presence of an Authorization header with the correct token.
 *
 *  For example, if the token is not expired or the signing key is correct.
 */
@Slf4j
public class JwtAuthorizationFilter extends BasicAuthenticationFilter {

//    private final StringRedisTemplate stringRedisTemplate;
//    public JwtAuthorizationFilter(AuthenticationManager authenticationManager, StringRedisTemplate stringRedisTemplate) {
//        super(authenticationManager);
//        this.stringRedisTemplate = stringRedisTemplate;
//    }

    public JwtAuthorizationFilter(AuthenticationManager authenticationManager) {
        super(authenticationManager);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {

        String token = request.getHeader(SecurityConstants.TOKEN_HEADER);
        if (token == null || !token.startsWith(SecurityConstants.TOKEN_PREFIX)) {
            log.debug("No token found in request header or invalid format");
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
            return;
        }

        String tokenValue = token.replace(SecurityConstants.TOKEN_PREFIX, "");
        UsernamePasswordAuthenticationToken authentication = null;
        try {
//            String previousToken = stringRedisTemplate.opsForValue().get(JwtTokenUtil.getId(tokenValue));
//            if (previousToken == null) {
//                log.warn("Token not found in Redis - user may be logged out or token expired");
//                SecurityContextHolder.clearContext();
//                chain.doFilter(request, response);
//                return;
//            }
//
//            if (!token.equals(previousToken)) {
//                log.warn("Token in request doesn't match stored token - possible token reuse attempt");
//                SecurityContextHolder.clearContext();
//                chain.doFilter(request, response);
//                return;
//            }

            authentication = JwtTokenUtil.getAuthentication(tokenValue);
            if (authentication != null && authentication.getPrincipal() != null) {
                log.debug("Successfully authenticated user: {}", authentication.getPrincipal());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                log.warn("Could not create authentication from token");
                SecurityContextHolder.clearContext();
            }
        } catch (JwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            SecurityContextHolder.clearContext();
        } catch (Exception e) {
            log.error("Error processing authentication: {}", e.getMessage());
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}

/**
 * The BasicAuthenticationFilter is a core component of Spring Security
 *  responsible for processing HTTP Basic authentication credentials.
 *  It extracts the username and password from the Authorization header, validates them,
 *  and populates the SecurityContextHolder with the authenticated user's information
 */
