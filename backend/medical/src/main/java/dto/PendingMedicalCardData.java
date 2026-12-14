package dto;

import model.VerificationStatus;

/** Проекция существующей функции get_pending_medical_cards(). */
public record PendingMedicalCardData(Integer cardId, Integer petId, String petName, String species,
                                     Integer ownerId, String ownerName, String allergies, VerificationStatus verStatus) {}
