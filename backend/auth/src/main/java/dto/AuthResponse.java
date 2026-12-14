package dto;

public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserData user) {
}
