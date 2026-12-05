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

/**
 * JPA-сущность таблицы {@code public.rooms}.
 */
@Entity
@Table(name = "rooms", schema = "public")
public class Room {
    /** Колонка {@code room_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id", nullable = false, updatable = false)
    private Integer roomId;

    /** Колонка {@code category_id}; NOT NULL в БД. */
    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    /** Колонка {@code room_number}; NOT NULL в БД. */
    @Column(name = "room_number", nullable = false, unique = true, length = 20)
    private String roomNumber;

    /** Колонка {@code is_available}; NOT NULL в БД. */
    @Column(name = "is_available", nullable = false)
    private boolean isAvailable = true;

    /** Навигационная связь; FK записывается через ID. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", referencedColumnName = "category_id", nullable = false, insertable = false, updatable = false)
    private RoomCategory category;

    public Room() {
    }

    public Room(
            Integer roomId,
            Integer categoryId,
            String roomNumber,
            boolean isAvailable
    ) {
        this.roomId = roomId;
        this.categoryId = categoryId;
        this.roomNumber = roomNumber;
        this.isAvailable = isAvailable;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
        this.category = null;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public RoomCategory getCategory() {
        return category;
    }
}
