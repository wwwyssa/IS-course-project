package web;

import dto.PetData;
import dto.PetRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import security.UserPrincipal;
import service.PetService;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private final PetService pets;
    public PetController(PetService pets) { this.pets = pets; }

    @GetMapping
    public List<PetData> list(@AuthenticationPrincipal UserPrincipal actor, @RequestParam(required = false) Integer ownerId,
                             @RequestParam(defaultValue = "50") int limit, @RequestParam(defaultValue = "0") int offset) {
        return pets.list(actor, ownerId, limit, offset);
    }
    @GetMapping("/{id}") public PetData get(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { return pets.get(actor, id); }
    @PostMapping
    public ResponseEntity<PetData> create(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody PetRequest request) {
        var result = pets.create(actor, request);
        return ResponseEntity.created(URI.create("/api/pets/" + result.petId)).body(result);
    }
    @PutMapping("/{id}")
    public PetData update(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody PetRequest request) {
        return pets.update(actor, id, request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) {
        pets.delete(actor, id); return ResponseEntity.noContent().build();
    }
}
