package dto;

import java.time.LocalDate;

/** Данные Pet; связи представлены ID, без JPA-прокси. */
public class PetData {
    public Integer petId;
    public Integer ownerId;
    public String name;
    public String species;
    public String breed;
    public String gender;
    public String characteristics;
    public LocalDate birthday;
}
