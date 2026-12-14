package service;

import model.Pet;
import model.User;
import model.UserRole;
import org.springframework.stereotype.Component;
import repository.MedicalRepository;

@Component
public class MedicalAccessPolicy {
    private final MedicalRepository medical;
    public MedicalAccessPolicy(MedicalRepository medical) { this.medical = medical; }

    public User actor(int actorId) {
        if (actorId <= 0) { throw new SecurityException("Authentication required"); }
        return medical.findUser(actorId).orElseThrow(() -> new SecurityException("User not found"));
    }

    public void requireStaff(User actor) {
        if (!staff(actor)) { throw new SecurityException("Medical staff access required"); }
    }

    public void requireVerifier(User actor) {
        if (actor.getRole() != UserRole.VET && actor.getRole() != UserRole.ADMIN) {
            throw new SecurityException("Only a veterinarian or administrator may verify medical cards");
        }
    }

    public void requireRead(User actor, Pet pet) {
        if (!staff(actor) && !(actor.getRole() == UserRole.OWNER && actor.getUserId().equals(pet.getOwnerId()))) {
            throw new SecurityException("No access to this pet's medical information");
        }
    }

    private boolean staff(User actor) {
        return actor.getRole() == UserRole.STAFF || actor.getRole() == UserRole.VET || actor.getRole() == UserRole.ADMIN;
    }
}
