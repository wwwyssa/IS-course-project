package service;

import dto.BookingDocumentData;
import java.io.IOException;
import storage.DownloadedObject;

public record DocumentDownload(BookingDocumentData metadata, DownloadedObject object) implements AutoCloseable {
    @Override
    public void close() throws IOException {
        object.close();
    }
}
