package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * JPA-сущность таблицы {@code public.pet_medical_cards}.
 */
@Entity
@Table(name = "pet_medical_cards", schema = "public")
public class MedicalCard {
    /** Колонка {@code card_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_id", nullable = false, updatable = false)
    private Integer cardId;

    /** Колонка {@code pet_id}; NOT NULL в БД. */
    @Column(name = "pet_id", nullable = false, unique = true)
    private Integer petId;

    /** Колонка {@code allergies}; NULL разрешён. */
    @Column(name = "allergies", nullable = true, columnDefinition = "text")
    private String allergies;

    /** Колонка {@code ver_status}; NOT NULL в БД. */
    @Enumerated(EnumType.STRING)
    @Column(name = "ver_status", nullable = false, length = 50)
    private VerificationStatus verStatus = VerificationStatus.PENDING;

    /** Навигационная связь; FK записывается через ID. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", referencedColumnName = "pet_id", nullable = false, insertable = false, updatable = false)
    private Pet pet;

    public MedicalCard() {
    }

    public MedicalCard(
            Integer cardId,
            Integer petId,
            String allergies,
            VerificationStatus verStatus
    ) {
        this.cardId = cardId;
        this.petId = petId;
        this.allergies = allergies;
        this.verStatus = verStatus;
    }

    public Integer getCardId() {
        return cardId;
    }

    public void setCardId(Integer cardId) {
        this.cardId = cardId;
    }

    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
        this.pet = null;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public VerificationStatus getVerStatus() {
        return verStatus;
    }

    public void setVerStatus(VerificationStatus verStatus) {
        this.verStatus = verStatus;
    }

    public Pet getPet() {
        return pet;
    }
}
