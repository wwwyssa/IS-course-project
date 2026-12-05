package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * JPA-сущность таблицы {@code public.vet_profiles}.
 */
@Entity
@Table(name = "vet_profiles", schema = "public")
public class VetProfile {
    /** Колонка {@code user_id}; NOT NULL в БД. */
    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private Integer userId;

    /** Колонка {@code specialization}; NOT NULL в БД. */
    @Column(name = "specialization", nullable = false, columnDefinition = "text")
    private String specialization;

    /** Колонка {@code experience_years}; NOT NULL в БД. */
    @Column(name = "experience_years", nullable = false)
    private int experienceYears;

    /** Колонка {@code biography}; NULL разрешён. */
    @Column(name = "biography", nullable = true, columnDefinition = "text")
    private String biography;

    /** Колонка {@code rating}; NULL разрешён. */
    @Column(name = "rating", nullable = true, precision = 3, scale = 2)
    private BigDecimal rating;

    /** Колонка {@code is_active}; NOT NULL в БД. */
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    /** Навигационная связь; FK записывается через ID. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id", nullable = false, insertable = false, updatable = false)
    private User user;

    public VetProfile() {
    }

    public VetProfile(
            Integer userId,
            String specialization,
            int experienceYears,
            String biography,
            BigDecimal rating,
            boolean isActive
    ) {
        this.userId = userId;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.biography = biography;
        this.rating = rating;
        this.isActive = isActive;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
        this.user = null;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }

    public User getUser() {
        return user;
    }
}
