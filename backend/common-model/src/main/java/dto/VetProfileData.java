package dto;

import java.math.BigDecimal;

/** Данные VetProfile; связи представлены ID, без JPA-прокси. */
public class VetProfileData {
    public Integer userId;
    public String specialization;
    public int experienceYears;
    public String biography;
    public BigDecimal rating;
    public boolean isActive;
}
