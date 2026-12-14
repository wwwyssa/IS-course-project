package web;

import dto.MedicalCardData;
import dto.MedicalCardRequest;
import dto.MedicalCardVerificationRequest;
import dto.PendingMedicalCardData;
import dto.UpdateMedicalCardRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import security.UserPrincipal;
import service.MedicalService;

@RestController
@RequestMapping("/api/medical")
public class MedicalController {
    private final MedicalService medical;
    public MedicalController(MedicalService medical) { this.medical = medical; }

    @PostMapping("/cards")
    public ResponseEntity<MedicalCardData> create(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody MedicalCardRequest request) {
        var result = medical.create(actor.userId(), request);
        return ResponseEntity.created(URI.create("/api/medical/pets/" + result.petId + "/card")).cacheControl(CacheControl.noStore()).body(result);
    }

    @GetMapping("/pets/{petId}/card")
    public ResponseEntity<MedicalCardData> get(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int petId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(medical.getByPet(actor.userId(), petId));
    }

    @PutMapping("/cards/{id}")
    public ResponseEntity<MedicalCardData> update(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id,
                                                @Valid @RequestBody UpdateMedicalCardRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(medical.update(actor.userId(), id, request));
    }

    @GetMapping("/cards/pending")
    public ResponseEntity<List<PendingMedicalCardData>> pending(@AuthenticationPrincipal UserPrincipal actor,
            @RequestParam(defaultValue = "50") int limit, @RequestParam(defaultValue = "0") int offset) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(medical.pending(actor.userId(), limit, offset));
    }

    @PatchMapping("/cards/{id}/verification")
    public ResponseEntity<MedicalCardData> verify(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id,
                                                @Valid @RequestBody MedicalCardVerificationRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(medical.verify(actor.userId(), id, request.verStatus));
    }

    @GetMapping(value = "/pets/{petId}/history", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> history(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int petId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_JSON)
                .body(medical.history(actor.userId(), petId));
    }
}
