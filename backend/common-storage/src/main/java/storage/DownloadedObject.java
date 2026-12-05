package storage;

import java.io.IOException;
import java.io.InputStream;

/** Поток закрывает вызывающий код после передачи файла пользователю. */
public record DownloadedObject(InputStream content, long sizeBytes, String contentType) implements AutoCloseable {
    @Override
    public void close() throws IOException {
        content.close();
    }
}
