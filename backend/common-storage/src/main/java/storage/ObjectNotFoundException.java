package storage;

public class ObjectNotFoundException extends ObjectStorageException {
    public ObjectNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
