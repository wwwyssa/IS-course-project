package dto;

import java.math.BigDecimal;

/** Данные PromoCode; связи представлены ID, без JPA-прокси. */
public class PromoCodeData {
    public Integer promoId;
    public String code;
    public BigDecimal discountPercent;
    public boolean isActive;
}
