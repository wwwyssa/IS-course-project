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
 * JPA-сущность таблицы {@code public.feeding_records}.
 */
@Entity
@Table(name = "feeding_records", schema = "public")
public class FeedingRecord {
    /** Колонка {@code activity_id}; NOT NULL в БД. */
    @Id
    @Column(name = "activity_id", nullable = false, updatable = false)
    private Integer activityId;

    /** Колонка {@code food_description}; NOT NULL в БД. */
    @Column(name = "food_description", nullable = false, columnDefinition = "text")
    private String foodDescription;

    /** Колонка {@code grams}; NOT NULL в БД. */
    @Column(name = "grams", nullable = false, precision = 10, scale = 2)
    private BigDecimal grams;

    /** Навигационная связь; FK записывается через ID. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activity_id", referencedColumnName = "activity_id", nullable = false, insertable = false, updatable = false)
    private PetActivity activity;

    public FeedingRecord() {
    }

    public FeedingRecord(
            Integer activityId,
            String foodDescription,
            BigDecimal grams
    ) {
        this.activityId = activityId;
        this.foodDescription = foodDescription;
        this.grams = grams;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
        this.activity = null;
    }

    public String getFoodDescription() {
        return foodDescription;
    }

    public void setFoodDescription(String foodDescription) {
        this.foodDescription = foodDescription;
    }

    public BigDecimal getGrams() {
        return grams;
    }

    public void setGrams(BigDecimal grams) {
        this.grams = grams;
    }

    public PetActivity getActivity() {
        return activity;
    }
}
