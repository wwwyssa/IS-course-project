package web;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import storage.ObjectNotFoundException;
import storage.ObjectStorageException;

@RestControllerAdvice
public class StorageExceptionHandler {
    @ExceptionHandler(ObjectNotFoundException.class)
    public ProblemDetail missing(ObjectNotFoundException failure) {
        return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(404), "Stored object not found");
    }

    @ExceptionHandler(ObjectStorageException.class)
    public ProblemDetail unavailable(ObjectStorageException failure) {
        return ProblemDetail.forStatusAndDetail(org.springframework.http.HttpStatusCode.valueOf(503), "Object storage is unavailable");
    }
}
