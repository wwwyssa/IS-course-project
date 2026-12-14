package web;

import dto.StoredFileData;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import security.UserPrincipal;
import service.FileService;

@RestController
@RequestMapping("/api/medical")
public class MedicalFileController {
    private final FileService files;

    public MedicalFileController(FileService files) { this.files = files; }

    @PostMapping(value = "/cards/{cardId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StoredFileData> upload(@AuthenticationPrincipal UserPrincipal actor,
            @PathVariable int cardId, @RequestPart("file") MultipartFile file) throws IOException {
        StoredFileData saved = files.uploadMedicalCard(actor.userId(), cardId, file.getOriginalFilename(), file.getBytes());
        return ResponseEntity.created(URI.create("/api/medical/files/" + saved.fileId + "/content")).body(saved);
    }

    @GetMapping("/pets/{petId}/files")
    public List<StoredFileData> list(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int petId) {
        return files.getPetFiles(actor.userId(), petId);
    }

    @GetMapping("/files/{fileId}/content")
    public ResponseEntity<StreamingResponseBody> download(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int fileId) {
        var download = files.download(actor.userId(), fileId);
        String name = download.metadata().originalName == null ? "file-" + fileId : download.metadata().originalName;
        StreamingResponseBody body = output -> {
            try (download) { download.object().content().transferTo(output); }
        };
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(download.metadata().type))
                .contentLength(download.object().sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(name, StandardCharsets.UTF_8).build().toString())
                .body(body);
    }
}
