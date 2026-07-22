package mydao.SpringPractice.springsecurity.dto;

public record AuthTokenResponse(String accessToken, String refreshToken) {
}
