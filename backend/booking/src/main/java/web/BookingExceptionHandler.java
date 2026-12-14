package web;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import service.BookingConflictException;

@RestControllerAdvice
public class BookingExceptionHandler {
    @ExceptionHandler(BookingConflictException.class)
    public ProblemDetail conflict(BookingConflictException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, failure.getMessage());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ProblemDetail concurrent(ConcurrencyFailureException failure) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Данные изменились; повторите запрос");
    }
}
