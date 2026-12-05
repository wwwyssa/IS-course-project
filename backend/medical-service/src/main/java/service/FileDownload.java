package service;

import dto.StoredFileData;
import java.io.IOException;
import storage.DownloadedObject;

public record FileDownload(StoredFileData metadata, DownloadedObject object) implements AutoCloseable {
    @Override
    public void close() throws IOException {
        object.close();
    }
}
