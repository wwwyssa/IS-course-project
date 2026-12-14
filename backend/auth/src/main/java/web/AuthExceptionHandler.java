package web;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import service.RegistrationRequiredException;
import service.TelegramUnavailableException;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(RegistrationRequiredException.class)
    public ProblemDetail registration(RegistrationRequiredException failure) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(409), "Email and phone are required for a new profile");
        problem.setProperty("code", "registration_required");
        return problem;
    }

    @ExceptionHandler(TelegramUnavailableException.class)
    public ProblemDetail unavailable(TelegramUnavailableException failure) {
        return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(503), "Telegram login is not configured");
    }
}
