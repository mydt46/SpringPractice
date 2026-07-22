package mydao.SpringPractice.springsecurity.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class JwtTokenUtil {
    /**
     * Generate a sufficient number of secure random keys to suit compliant signatures.
     */
    private static final byte[] API_KEY_SECRET_BYTES = SecurityConstants.JWT_SECRET_KEY.getBytes();
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(API_KEY_SECRET_BYTES);

    public static String createToken(String username, String id, List<String> roles, boolean isRememberMe) {
        long expiration = isRememberMe ? SecurityConstants.EXPIRATION_REMEMBER : SecurityConstants.EXPIRATION;
        String token = buildToken(username, id, expiration)
                .claim(SecurityConstants.ROLE_CLAIMS, String.join(",", roles))
                .claim(SecurityConstants.TOKEN_USE_CLAIM, SecurityConstants.ACCESS_TOKEN_USE)
                .compact();

        return SecurityConstants.TOKEN_PREFIX + token; //"Bearer <token>";
    }

    public static String createRefreshToken(String username, String id) {
        String token = buildToken(username, id, SecurityConstants.REFRESH_EXPIRATION)
                .claim(SecurityConstants.TOKEN_USE_CLAIM, SecurityConstants.REFRESH_TOKEN_USE)
                .compact();

        return SecurityConstants.TOKEN_PREFIX + token;
    }

    private static io.jsonwebtoken.JwtBuilder buildToken(String username, String id, long expiration) {
        final Date createdDate = new Date();
        final Date expirationDate = new Date(createdDate.getTime() + expiration * 1000);

        return Jwts.builder()
                .header()
                .type(SecurityConstants.TOKEN_TYPE)
                .and()
                .issuer("SnailClimb")
                .subject(username)
                .issuedAt(createdDate)
                .expiration(expirationDate)
                .id(id)
                .claim("nonce", UUID.randomUUID().toString())
                .signWith(SECRET_KEY);
    }

    public static String getId(String token) {
        Claims claims = getClaims(token);
        return claims.getId();
    }

    public static String getUsername(String token) {
        Claims claims = getClaims(token);
        return claims.getSubject();
    }

    public static boolean isRefreshToken(String token) {
        Claims claims = getClaims(token);
        return SecurityConstants.REFRESH_TOKEN_USE.equals(claims.get(SecurityConstants.TOKEN_USE_CLAIM));
    }

    public static String withTokenPrefix(String token) {
        if (token == null || token.startsWith(SecurityConstants.TOKEN_PREFIX)) {
            return token;
        }
        return SecurityConstants.TOKEN_PREFIX + token;
    }

    public static String withoutTokenPrefix(String token) {
        if (token != null && token.startsWith(SecurityConstants.TOKEN_PREFIX)) {
            return token.substring(SecurityConstants.TOKEN_PREFIX.length());
        }
        return token;
    }

    public static UsernamePasswordAuthenticationToken getAuthentication(String token) {
        Claims claims = getClaims(token);
        List<SimpleGrantedAuthority> authorities = getAuthorities(claims);
        String userName = claims.getSubject();
        return new UsernamePasswordAuthenticationToken(userName, token, authorities);
    }

    private static List<SimpleGrantedAuthority> getAuthorities(Claims claims) {
        String role = (String) claims.get(SecurityConstants.ROLE_CLAIMS);
        return Arrays.stream(role.split(","))
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    private static Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(withoutTokenPrefix(token))
                .getPayload();
    }
}
