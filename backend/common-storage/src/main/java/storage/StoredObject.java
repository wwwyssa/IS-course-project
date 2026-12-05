package storage;

public record StoredObject(String bucket, String key, long sizeBytes, String contentType) {
}
