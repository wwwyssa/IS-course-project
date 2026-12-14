package service;

import dto.PetData;
import dto.PetRequest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;
import mapper.EntityMapper;
import model.Pet;
import model.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.PetRepository;
import security.UserPrincipal;

@Service
@Transactional(readOnly = true)
public class PetService {
    private final PetRepository pets;
    private final BookingAccessPolicy access;
    private final ZoneId zone;

    public PetService(PetRepository pets, BookingAccessPolicy access,
                      @org.springframework.beans.factory.annotation.Value("${app.booking.time-zone:Europe/Moscow}") String zone) {
        this.pets = pets; this.access = access; this.zone = ZoneId.of(zone);
    }

    public List<PetData> list(UserPrincipal principal, Integer ownerId, int limit, int offset) {
        var actor = access.actor(principal); access.page(limit, offset);
        if (ownerId != null && ownerId <= 0) { throw new IllegalArgumentException("Owner ID must be positive"); }
        if (actor.getRole() == UserRole.OWNER) {
            if (ownerId != null && !ownerId.equals(actor.getUserId())) { throw new SecurityException("Another owner"); }
            ownerId = actor.getUserId();
        }
        return pets.list(ownerId, limit, offset).stream().map(EntityMapper::toData).toList();
    }

    public PetData get(UserPrincipal principal, int id) {
        Pet pet = find(id, false); access.requireRead(access.actor(principal), pet); return EntityMapper.toData(pet);
    }

    @Transactional
    public PetData create(UserPrincipal principal, PetRequest request) {
        var actor = access.actor(principal);
        var pet = new Pet(); pet.setOwnerId(request.ownerId); access.requireManage(actor, pet);
        if (pets.findUser(request.ownerId).orElseThrow(NoSuchElementException::new).getRole() != UserRole.OWNER) {
            throw new BookingConflictException("Питомца можно добавить только владельцу с ролью OWNER");
        }
        fill(pet, request); return EntityMapper.toData(pets.insert(pet));
    }

    @Transactional
    public PetData update(UserPrincipal principal, int id, PetRequest request) {
        var actor = access.actor(principal); Pet pet = find(id, true); access.requireManage(actor, pet);
        if (!pet.getOwnerId().equals(request.ownerId)) { throw new BookingConflictException("Смена владельца не поддерживается"); }
        fill(pet, request); pets.flush(); return EntityMapper.toData(pet);
    }

    @Transactional
    public void delete(UserPrincipal principal, int id) {
        var actor = access.actor(principal); Pet pet = find(id, true); access.requireManage(actor, pet); pets.delete(pet);
    }

    private Pet find(int id, boolean lock) {
        if (id <= 0) { throw new IllegalArgumentException("Pet ID must be positive"); }
        return (lock ? pets.lock(id) : pets.find(id)).orElseThrow(NoSuchElementException::new);
    }

    private void fill(Pet pet, PetRequest request) {
        if (request.birthday != null && request.birthday.isAfter(LocalDate.now(zone))) { throw new IllegalArgumentException("Birthday is in the future"); }
        pet.setName(request.name.strip()); pet.setSpecies(request.species.strip()); pet.setBreed(request.breed);
        pet.setGender(request.gender); pet.setCharacteristics(request.characteristics); pet.setBirthday(request.birthday);
    }
}
