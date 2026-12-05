package dto;

import model.UserRole;

/** Данные User; связи представлены ID, без JPA-прокси. */
public class UserData {
    public Integer userId;
    public String fullName;
    public String email;
    public String phone;
    public UserRole role;
    public boolean isBanned;
    public Long telegramId;
}
