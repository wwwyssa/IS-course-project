package storage;

public interface ObjectStorage {
    StoredObject put(String key, byte[] content, String contentType);

    DownloadedObject get(String bucket, String key);

    void delete(String bucket, String key);

    void checkBucket();
}
