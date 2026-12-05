package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность таблицы {@code public.pet_locations}.
 */
@Entity
@Table(name = "pet_locations", schema = "public")
public class PetLocation {
    /** Колонка {@code location_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id", nullable = false, updatable = false)
    private Integer locationId;

    /** Колонка {@code name}; NOT NULL в БД. */
    @Column(name = "name", nullable = false, unique = true, length = 150)
    private String name;

    public PetLocation() {
    }

    public PetLocation(
            Integer locationId,
            String name
    ) {
        this.locationId = locationId;
        this.name = name;
    }

    public Integer getLocationId() {
        return locationId;
    }

    public void setLocationId(Integer locationId) {
        this.locationId = locationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
