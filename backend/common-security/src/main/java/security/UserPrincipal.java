package security;

import java.security.Principal;
import model.UserRole;

public record UserPrincipal(int userId, UserRole role) implements Principal {
    @Override
    public String getName() {
        return Integer.toString(userId);
    }
}
