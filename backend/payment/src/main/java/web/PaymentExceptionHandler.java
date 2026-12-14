package web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import service.PaymentConflictException;

@RestControllerAdvice
public class PaymentExceptionHandler {
    @ExceptionHandler(PaymentConflictException.class)
    public ProblemDetail conflict(PaymentConflictException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, failure.getMessage());
    }
}
