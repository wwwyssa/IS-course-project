package web;

import jakarta.validation.ConstraintViolationException;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail authentication(AuthenticationException failure) { return problem(401, "Invalid authentication data"); }

    @ExceptionHandler(SecurityException.class)
    public ProblemDetail forbidden(SecurityException failure) { return problem(403, "No access to this resource"); }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail missing(NoSuchElementException failure) { return problem(404, "Resource not found"); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail conflict(DataIntegrityViolationException failure) { return problem(409, "Data conflicts with an existing record"); }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail tooLarge(MaxUploadSizeExceededException failure) { return problem(413, "File exceeds the upload limit"); }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class,
            ConstraintViolationException.class, HandlerMethodValidationException.class,
            MissingServletRequestPartException.class, MethodArgumentTypeMismatchException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class})
    public ProblemDetail invalid(Exception failure) { return problem(400, "Invalid request parameters or file"); }

    private ProblemDetail problem(int status, String detail) { return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(status), detail); }
}
