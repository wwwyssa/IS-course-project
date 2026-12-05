package dto;

import model.VerificationStatus;

/** Данные MedicalCard; связи представлены ID, без JPA-прокси. */
public class MedicalCardData {
    public Integer cardId;
    public Integer petId;
    public String allergies;
    public VerificationStatus verStatus;
}
