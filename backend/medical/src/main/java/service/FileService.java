package service;

import dto.StoredFileData;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import mapper.EntityMapper;
import model.StoredFile;
import model.VerificationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.FileRepository;
import storage.ObjectStorage;
import storage.TransactionalObjectWriter;

/** actorId передаётся сервером из проверенной личности пользователя. */
@Service
@Transactional(readOnly = true)
public class FileService {
    private final FileRepository repository;
    private final ObjectStorage storage;
    private final TransactionalObjectWriter writer;
    private final DocxValidator validator;
    private final MedicalAccessPolicy access;

    public FileService(FileRepository repository, ObjectStorage storage,
                       TransactionalObjectWriter writer, DocxValidator validator, MedicalAccessPolicy access) {
        this.repository = repository;
        this.storage = storage;
        this.writer = writer;
        this.validator = validator;
        this.access = access;
    }

    @Transactional
    public StoredFileData uploadMedicalCard(int actorId, int cardId, String filename, byte[] content) {
        access.requireStaff(access.actor(actorId));
        if (cardId <= 0) { throw new IllegalArgumentException("Card ID must be positive"); }
        validator.validate(filename, content);
        var card = repository.lockCard(cardId).orElseThrow(() -> new NoSuchElementException("Medical card not found"));
        var object = writer.put("medical-cards/" + cardId + "/" + UUID.randomUUID() + ".docx",
                content, DocxValidator.CONTENT_TYPE);
        StoredFile file = new StoredFile(null, cardId, null, object.contentType(), object.bucket(),
                object.key(), filename, object.sizeBytes(), null);
        card.setVerStatus(VerificationStatus.PENDING);
        return EntityMapper.toData(repository.save(file));
    }

    public FileDownload download(int actorId, int fileId) {
        var actor = access.actor(actorId);
        if (fileId <= 0) { throw new IllegalArgumentException("File ID must be positive"); }
        StoredFile file = repository.findFile(fileId).orElseThrow(() -> new NoSuchElementException("File metadata not found"));
        access.requireRead(actor, repository.findFilePet(file));
        var object = storage.get(file.getBucket(), file.getS3ObjectKey());
        return new FileDownload(EntityMapper.toData(file), object);
    }

    public List<StoredFileData> getPetFiles(int actorId, int petId) {
        var actor = access.actor(actorId);
        if (petId <= 0) { throw new IllegalArgumentException("Pet ID must be positive"); }
        var pet = repository.findPet(petId).orElseThrow(() -> new NoSuchElementException("Pet not found"));
        access.requireRead(actor, pet);
        return repository.getPetFiles(petId).stream().map(EntityMapper::toData).toList();
    }

}
