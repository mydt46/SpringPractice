package mydao.SpringPractice.springsecurity.common;

public class SecurityConstants {

    public static final String ROLE_CLAIMS = "rol";
    public static final String TOKEN_USE_CLAIM = "token_use";
    public static final String ACCESS_TOKEN_USE = "access";
    public static final String REFRESH_TOKEN_USE = "refresh";
    public static final String REFRESH_TOKEN_KEY_PREFIX = "refresh:";

    /**
     * rememberMe = false, expiration time = 1h
     */
    public static final long EXPIRATION = 60 * 60L;

    /**
     * rememberMe = true, expiration time = 7 days
     */
    public static final long EXPIRATION_REMEMBER = 60 * 60 * 24 * 7L;

    /**
     * Refresh token expiration time = 7 days
     */
    public static final long REFRESH_EXPIRATION = 60 * 60 * 24 * 7L;

    /**
     * The JWT signing key
     * should be hardcoded into the application code
     * and stored in an environment variable or a .properties file.
     */
    public static final String JWT_SECRET_KEY = "fb6ea46feb92e474ecd336cef09bdb405941f89417819257cb7408b90475b1af";

    // JWT token defaults
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String TOKEN_TYPE = "JWT";

    public static final String H2_CONSOLE = "/h2-console/**";

    // System WHITELIST
    public static final String[] SYSTEM_WHITELIST = {
            "/auth/login",
            "/auth/refresh",
            "/users/sign-up",
            "/test/**"
    };
}
