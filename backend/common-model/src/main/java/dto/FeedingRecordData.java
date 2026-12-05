package dto;

import java.math.BigDecimal;

/** Данные FeedingRecord; связи представлены ID, без JPA-прокси. */
public class FeedingRecordData {
    public Integer activityId;
    public String foodDescription;
    public BigDecimal grams;
}
