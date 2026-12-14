package service;

import dto.StoredFileData;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import mapper.EntityMapper;
import model.Pet;
import model.StoredFile;
import model.User;
import model.UserRole;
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

    public FileService(FileRepository repository, ObjectStorage storage,
                       TransactionalObjectWriter writer, DocxValidator validator) {
        this.repository = repository;
        this.storage = storage;
        this.writer = writer;
        this.validator = validator;
    }

    @Transactional
    public StoredFileData uploadMedicalCard(int actorId, int cardId, String filename, byte[] content) {
        User actor = actor(actorId);
        if (!isStaff(actor)) { throw new SecurityException("Only staff may upload medical cards"); }
        if (cardId <= 0) { throw new IllegalArgumentException("Card ID must be positive"); }
        repository.findCard(cardId).orElseThrow(() -> new NoSuchElementException("Medical card not found"));
        validator.validate(filename, content);
        var object = writer.put("medical-cards/" + cardId + "/" + UUID.randomUUID() + ".docx",
                content, DocxValidator.CONTENT_TYPE);
        StoredFile file = new StoredFile(null, cardId, null, object.contentType(), object.bucket(),
                object.key(), filename, object.sizeBytes(), null);
        return EntityMapper.toData(repository.save(file));
    }

    public FileDownload download(int actorId, int fileId) {
        User actor = actor(actorId);
        if (fileId <= 0) { throw new IllegalArgumentException("File ID must be positive"); }
        StoredFile file = repository.findFile(fileId).orElseThrow(() -> new NoSuchElementException("File metadata not found"));
        requireRead(actor, repository.findFilePet(file));
        var object = storage.get(file.getBucket(), file.getS3ObjectKey());
        return new FileDownload(EntityMapper.toData(file), object);
    }

    public List<StoredFileData> getPetFiles(int actorId, int petId) {
        User actor = actor(actorId);
        if (petId <= 0) { throw new IllegalArgumentException("Pet ID must be positive"); }
        Pet pet = repository.findPet(petId).orElseThrow(() -> new NoSuchElementException("Pet not found"));
        requireRead(actor, pet);
        return repository.getPetFiles(petId).stream().map(EntityMapper::toData).toList();
    }

    private User actor(int actorId) {
        if (actorId <= 0) { throw new SecurityException("Authenticated user is required"); }
        return repository.findUser(actorId).orElseThrow(() -> new SecurityException("User not found"));
    }

    private boolean isStaff(User actor) {
        return actor.getRole() == UserRole.STAFF || actor.getRole() == UserRole.VET || actor.getRole() == UserRole.ADMIN;
    }

    private void requireRead(User actor, Pet pet) {
        if (!isStaff(actor) && !(actor.getRole() == UserRole.OWNER && actor.getUserId().equals(pet.getOwnerId()))) {
            throw new SecurityException("No access to this pet's files");
        }
    }
}
