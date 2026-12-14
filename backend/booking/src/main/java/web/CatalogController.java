package web;

import dto.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import security.UserPrincipal;
import service.CatalogService;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    private final CatalogService catalog;
    public CatalogController(CatalogService catalog) { this.catalog = catalog; }

    @GetMapping("/rooms") public List<RoomData> rooms(@RequestParam(required = false) Integer categoryId) { return catalog.rooms(categoryId); }
    @GetMapping("/rooms/{id}") public RoomData room(@PathVariable int id) { return catalog.room(id); }
    @GetMapping("/categories") public List<RoomCategoryData> categories() { return catalog.categories(); }
    @GetMapping("/categories/{id}") public RoomCategoryData category(@PathVariable int id) { return catalog.category(id); }
    @GetMapping("/services") public List<AdditionalServiceData> services() { return catalog.services(); }
    @GetMapping("/services/{id}") public AdditionalServiceData service(@PathVariable int id) { return catalog.service(id); }
    @GetMapping("/promos") public List<PromoCodeData> promos(@AuthenticationPrincipal UserPrincipal actor) { return catalog.promos(actor); }
    @GetMapping("/availability")
    public List<RoomData> available(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                    @RequestParam(required = false) Integer categoryId) { return catalog.available(startDate, endDate, categoryId); }

    @PostMapping("/categories")
    public ResponseEntity<RoomCategoryData> createCategory(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody RoomCategoryRequest request) {
        var result = catalog.saveCategory(actor, null, request); return ResponseEntity.created(URI.create("/api/catalog/categories/" + result.categoryId)).body(result);
    }
    @PutMapping("/categories/{id}") public RoomCategoryData updateCategory(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody RoomCategoryRequest request) { return catalog.saveCategory(actor, id, request); }
    @DeleteMapping("/categories/{id}") public ResponseEntity<Void> deleteCategory(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { catalog.deleteCategory(actor, id); return ResponseEntity.noContent().build(); }

    @PostMapping("/rooms")
    public ResponseEntity<RoomData> createRoom(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody RoomRequest request) {
        var result = catalog.saveRoom(actor, null, request); return ResponseEntity.created(URI.create("/api/catalog/rooms/" + result.roomId)).body(result);
    }
    @PutMapping("/rooms/{id}") public RoomData updateRoom(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody RoomRequest request) { return catalog.saveRoom(actor, id, request); }
    @DeleteMapping("/rooms/{id}") public ResponseEntity<Void> deleteRoom(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { catalog.deleteRoom(actor, id); return ResponseEntity.noContent().build(); }

    @PostMapping("/services")
    public ResponseEntity<AdditionalServiceData> createService(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody AdditionalServiceRequest request) {
        var result = catalog.saveService(actor, null, request); return ResponseEntity.created(URI.create("/api/catalog/services/" + result.serviceId)).body(result);
    }
    @PutMapping("/services/{id}") public AdditionalServiceData updateService(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody AdditionalServiceRequest request) { return catalog.saveService(actor, id, request); }
    @DeleteMapping("/services/{id}") public ResponseEntity<Void> deleteService(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { catalog.deleteService(actor, id); return ResponseEntity.noContent().build(); }

    @PostMapping("/promos")
    public ResponseEntity<PromoCodeData> createPromo(@AuthenticationPrincipal UserPrincipal actor, @Valid @RequestBody PromoCodeRequest request) {
        var result = catalog.savePromo(actor, null, request); return ResponseEntity.created(URI.create("/api/catalog/promos/" + result.promoId)).body(result);
    }
    @PutMapping("/promos/{id}") public PromoCodeData updatePromo(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id, @Valid @RequestBody PromoCodeRequest request) { return catalog.savePromo(actor, id, request); }
    @DeleteMapping("/promos/{id}") public ResponseEntity<Void> deletePromo(@AuthenticationPrincipal UserPrincipal actor, @PathVariable int id) { catalog.deletePromo(actor, id); return ResponseEntity.noContent().build(); }
}
