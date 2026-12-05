package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * JPA-сущность таблицы {@code public.room_categories}.
 */
@Entity
@Table(name = "room_categories", schema = "public")
public class RoomCategory {
    /** Колонка {@code category_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id", nullable = false, updatable = false)
    private Integer categoryId;

    /** Колонка {@code name}; NOT NULL в БД. */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** Колонка {@code price_per_day}; NOT NULL в БД. */
    @Column(name = "price_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    public RoomCategory() {
    }

    public RoomCategory(
            Integer categoryId,
            String name,
            BigDecimal pricePerDay
    ) {
        this.categoryId = categoryId;
        this.name = name;
        this.pricePerDay = pricePerDay;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(BigDecimal pricePerDay) {
        this.pricePerDay = pricePerDay;
    }
}
