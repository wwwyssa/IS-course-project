package storage;

import java.util.Objects;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.S3Exception;

public class S3ObjectStorage implements ObjectStorage {
    private final S3Client client;
    private final String bucket;

    public S3ObjectStorage(S3Client client, String bucket) {
        this.client = Objects.requireNonNull(client);
        this.bucket = Objects.requireNonNull(bucket);
    }

    @Override
    public void checkBucket() {
        try {
            client.headBucket(request -> request.bucket(bucket));
        } catch (SdkException failure) {
            throw new ObjectStorageException("S3 bucket is unavailable: " + bucket, failure);
        }
    }

    @Override
    public StoredObject put(String key, byte[] content, String contentType) {
        requireText(key, "Object key");
        requireText(contentType, "Content type");
        Objects.requireNonNull(content, "Content");
        try {
            client.putObject(request -> request.bucket(bucket).key(key).contentType(contentType),
                    RequestBody.fromBytes(content));
            return new StoredObject(bucket, key, content.length, contentType);
        } catch (SdkException failure) {
            throw new ObjectStorageException("Unable to upload S3 object", failure);
        }
    }

    @Override
    public DownloadedObject get(String bucket, String key) {
        requireText(bucket, "Bucket");
        requireText(key, "Object key");
        try {
            var response = client.getObject(request -> request.bucket(bucket).key(key));
            return new DownloadedObject(response, response.response().contentLength(), response.response().contentType());
        } catch (S3Exception failure) {
            if (failure.statusCode() == 404) {
                throw new ObjectNotFoundException("S3 object not found", failure);
            }
            throw new ObjectStorageException("Unable to download S3 object", failure);
        } catch (SdkException failure) {
            throw new ObjectStorageException("Unable to download S3 object", failure);
        }
    }

    @Override
    public void delete(String bucket, String key) {
        requireText(bucket, "Bucket");
        requireText(key, "Object key");
        try {
            client.deleteObject(request -> request.bucket(bucket).key(key));
        } catch (SdkException failure) {
            throw new ObjectStorageException("Unable to delete S3 object", failure);
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }
}
