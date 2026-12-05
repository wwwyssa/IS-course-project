package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * JPA-сущность таблицы {@code public.pets}.
 */
@Entity
@Table(name = "pets", schema = "public")
public class Pet {
    /** Колонка {@code pet_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id", nullable = false, updatable = false)
    private Integer petId;

    /** Колонка {@code owner_id}; NOT NULL в БД. */
    @Column(name = "owner_id", nullable = false)
    private Integer ownerId;

    /** Колонка {@code name}; NOT NULL в БД. */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** Колонка {@code species}; NOT NULL в БД. */
    @Column(name = "species", nullable = false, length = 50)
    private String species;

    /** Колонка {@code breed}; NULL разрешён. */
    @Column(name = "breed", nullable = true, length = 100)
    private String breed;

    /** Колонка {@code gender}; NULL разрешён. */
    @Column(name = "gender", nullable = true, length = 8)
    private String gender;

    /** Колонка {@code characteristics}; NULL разрешён. */
    @Column(name = "characteristics", nullable = true, columnDefinition = "text")
    private String characteristics;

    /** Колонка {@code birthday}; NULL разрешён. */
    @Column(name = "birthday", nullable = true)
    private LocalDate birthday;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", referencedColumnName = "user_id", nullable = false, insertable = false, updatable = false)
    private User owner;

    public Pet() {
    }

    public Pet(
            Integer petId,
            Integer ownerId,
            String name,
            String species,
            String breed,
            String gender,
            String characteristics,
            LocalDate birthday
    ) {
        this.petId = petId;
        this.ownerId = ownerId;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.gender = gender;
        this.characteristics = characteristics;
        this.birthday = birthday;
    }

    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
    }

    public Integer getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Integer ownerId) {
        this.ownerId = ownerId;
        this.owner = null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCharacteristics() {
        return characteristics;
    }

    public void setCharacteristics(String characteristics) {
        this.characteristics = characteristics;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public User getOwner() {
        return owner;
    }
}
