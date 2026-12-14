package service;

import dto.MedicalCardData;
import dto.MedicalCardRequest;
import dto.PendingMedicalCardData;
import dto.UpdateMedicalCardRequest;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import mapper.EntityMapper;
import model.MedicalCard;
import model.Pet;
import model.VerificationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.MedicalRepository;

@Service
@Transactional(readOnly = true)
public class MedicalService {
    private final MedicalRepository medical;
    private final MedicalAccessPolicy access;

    public MedicalService(MedicalRepository medical, MedicalAccessPolicy access) {
        this.medical = medical; this.access = access;
    }

    @Transactional
    public MedicalCardData create(int actorId, MedicalCardRequest request) {
        access.requireStaff(access.actor(actorId));
        if (request.petId == null) { throw new IllegalArgumentException("Pet ID required"); }
        pet(request.petId);
        var card = new MedicalCard();
        card.setPetId(request.petId); card.setAllergies(request.allergies); card.setVerStatus(VerificationStatus.PENDING);
        // UNIQUE(pet_id) остаётся окончательной защитой при параллельном создании.
        return EntityMapper.toData(medical.insert(card));
    }

    public MedicalCardData getByPet(int actorId, int petId) {
        access.requireRead(access.actor(actorId), pet(petId));
        return EntityMapper.toData(medical.findByPet(petId).orElseThrow(() -> new NoSuchElementException("Medical card not found")));
    }

    @Transactional
    public MedicalCardData update(int actorId, int id, UpdateMedicalCardRequest request) {
        access.requireStaff(access.actor(actorId)); positive(id);
        var card = medical.lockCard(id).orElseThrow(() -> new NoSuchElementException("Medical card not found"));
        if (!Objects.equals(card.getAllergies(), request.allergies)) {
            card.setAllergies(request.allergies); card.setVerStatus(VerificationStatus.PENDING);
        }
        medical.flush();
        return EntityMapper.toData(card);
    }

    public List<PendingMedicalCardData> pending(int actorId, int limit, int offset) {
        access.requireVerifier(access.actor(actorId));
        if (limit < 1 || limit > 100 || offset < 0) { throw new IllegalArgumentException("limit: 1..100, offset >= 0"); }
        return medical.pending(limit, offset);
    }

    @Transactional
    public MedicalCardData verify(int actorId, int id, VerificationStatus decision) {
        access.requireVerifier(access.actor(actorId)); positive(id);
        if (decision != VerificationStatus.VERIFIED && decision != VerificationStatus.REJECTED) {
            throw new IllegalArgumentException("Only VERIFIED or REJECTED is allowed");
        }
        var card = medical.lockCard(id).orElseThrow(() -> new NoSuchElementException("Medical card not found"));
        card.setVerStatus(decision); medical.flush();
        return EntityMapper.toData(card);
    }

    public String history(int actorId, int petId) {
        access.requireRead(access.actor(actorId), pet(petId));
        return medical.history(petId);
    }

    private Pet pet(int id) {
        positive(id);
        return medical.findPet(id).orElseThrow(() -> new NoSuchElementException("Pet not found"));
    }
    private void positive(int value) { if (value <= 0) { throw new IllegalArgumentException("ID must be positive"); } }
}
