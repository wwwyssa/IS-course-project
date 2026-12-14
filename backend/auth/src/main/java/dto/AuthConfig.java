package dto;

public record AuthConfig(String telegramBotUsername, long telegramMaxAgeSeconds, boolean telegramConfigured) {}
