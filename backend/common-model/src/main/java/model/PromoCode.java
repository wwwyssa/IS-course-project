package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * JPA-сущность таблицы {@code public.promo_codes}.
 */
@Entity
@Table(name = "promo_codes", schema = "public")
public class PromoCode {
    /** Колонка {@code promo_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promo_id", nullable = false, updatable = false)
    private Integer promoId;

    /** Колонка {@code code}; NOT NULL в БД. */
    @Column(name = "code", nullable = false, unique = true, length = 100)
    private String code;

    /** Колонка {@code discount_percent}; NOT NULL в БД. */
    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    /** Колонка {@code is_active}; NOT NULL в БД. */
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public PromoCode() {
    }

    public PromoCode(
            Integer promoId,
            String code,
            BigDecimal discountPercent,
            boolean isActive
    ) {
        this.promoId = promoId;
        this.code = code;
        this.discountPercent = discountPercent;
        this.isActive = isActive;
    }

    public Integer getPromoId() {
        return promoId;
    }

    public void setPromoId(Integer promoId) {
        this.promoId = promoId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
}
