package service;

import java.util.NoSuchElementException;
import model.Pet;
import model.User;
import model.UserRole;
import org.springframework.stereotype.Component;
import repository.PetRepository;
import security.UserPrincipal;

@Component
public class BookingAccessPolicy {
    private final PetRepository pets;
    public BookingAccessPolicy(PetRepository pets) { this.pets = pets; }

    public User actor(UserPrincipal principal) {
        if (principal == null) { throw new SecurityException("Authentication required"); }
        return pets.findUser(principal.userId()).orElseThrow(() -> new SecurityException("User not found"));
    }
    public boolean staff(User user) { return user.getRole() == UserRole.STAFF || user.getRole() == UserRole.ADMIN; }
    public void requireStaff(User user) { if (!staff(user)) { throw new SecurityException("Staff access required"); } }
    public void requireRead(User user, Pet pet) {
        if (!staff(user) && user.getRole() != UserRole.VET && !owns(user, pet)) { throw new SecurityException("No access to pet"); }
    }
    public void requireManage(User user, Pet pet) {
        if (!staff(user) && !owns(user, pet)) { throw new SecurityException("No access to pet"); }
    }
    public void requireUnbannedOwner(Pet pet) {
        User owner = pets.findUser(pet.getOwnerId()).orElseThrow(NoSuchElementException::new);
        if (owner.getRole() != UserRole.OWNER) { throw new BookingConflictException("Владелец питомца должен иметь роль OWNER"); }
        if (owner.getIsBanned()) { throw new BookingConflictException("Владельцу запрещены новые бронирования и услуги"); }
    }
    public boolean owns(User user, Pet pet) {
        return user.getRole() == UserRole.OWNER && user.getUserId().equals(pet.getOwnerId());
    }
    public void page(int limit, int offset) {
        if (limit < 1 || limit > 100 || offset < 0) { throw new IllegalArgumentException("limit: 1..100, offset >= 0"); }
    }
}
