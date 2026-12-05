package dto;

import java.math.BigDecimal;

/** Данные AdditionalService; связи представлены ID, без JPA-прокси. */
public class AdditionalServiceData {
    public Integer serviceId;
    public String name;
    public BigDecimal price;
}
