package dto;

import java.math.BigDecimal;

/** Данные RoomCategory; связи представлены ID, без JPA-прокси. */
public class RoomCategoryData {
    public Integer categoryId;
    public String name;
    public BigDecimal pricePerDay;
}
