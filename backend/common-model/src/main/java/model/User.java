package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность таблицы {@code public.users}.
 */
@Entity
@Table(name = "users", schema = "public")
public class User {
    /** Колонка {@code user_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id", nullable = false, updatable = false)
    private Integer userId;

    /** Колонка {@code full_name}; NOT NULL в БД. */
    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    /** Колонка {@code email}; NOT NULL в БД. */
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    /** Колонка {@code phone}; NOT NULL в БД. */
    @Column(name = "phone", nullable = false, unique = true, length = 50)
    private String phone;

    /** Колонка {@code role}; NOT NULL в БД. */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 50)
    private UserRole role;

    /** Колонка {@code is_banned}; NOT NULL в БД. */
    @Column(name = "is_banned", nullable = false)
    private boolean isBanned;

    /** Колонка {@code telegram_id}; NULL разрешён. */
    @Column(name = "telegram_id", nullable = true, unique = true)
    private Long telegramId;

    public User() {
    }

    public User(
            Integer userId,
            String fullName,
            String email,
            String phone,
            UserRole role,
            boolean isBanned,
            Long telegramId
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.isBanned = isBanned;
        this.telegramId = telegramId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean getIsBanned() {
        return isBanned;
    }

    public void setIsBanned(boolean isBanned) {
        this.isBanned = isBanned;
    }

    public Long getTelegramId() {
        return telegramId;
    }

    public void setTelegramId(Long telegramId) {
        this.telegramId = telegramId;
    }
}
