package storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Удаляет новый объект при откате транзакции метаданных, включая внешний rollback. */
public class TransactionalObjectWriter {
    private static final Logger log = LoggerFactory.getLogger(TransactionalObjectWriter.class);
    private final ObjectStorage storage;

    public TransactionalObjectWriter(ObjectStorage storage) {
        this.storage = storage;
    }

    public StoredObject put(String key, byte[] content, String contentType) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("A database transaction is required before uploading an object");
        }
        StoredObject object = storage.put(key, content, contentType);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    try {
                        storage.delete(object.bucket(), object.key());
                    } catch (RuntimeException failure) {
                        log.error("Unable to remove rolled-back S3 object {}/{}", object.bucket(), object.key(), failure);
                    }
                } else if (status == STATUS_UNKNOWN) {
                    log.error("Unknown database transaction outcome; S3 object retained: {}/{}", object.bucket(), object.key());
                }
            }
        });
        return object;
    }
}
