package service;

import dto.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;
import mapper.EntityMapper;
import model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.BookingRepository;
import repository.CatalogRepository;
import security.UserPrincipal;

@Service
@Transactional(readOnly = true)
public class CatalogService {
    private final CatalogRepository catalog;
    private final BookingRepository bookings;
    private final BookingAccessPolicy access;
    private final ZoneId zone;

    public CatalogService(CatalogRepository catalog, BookingRepository bookings, BookingAccessPolicy access,
                          @org.springframework.beans.factory.annotation.Value("${app.booking.time-zone:Europe/Moscow}") String zone) {
        this.catalog = catalog; this.bookings = bookings; this.access = access; this.zone = ZoneId.of(zone);
    }

    public List<RoomData> rooms(Integer categoryId) { positive(categoryId); return catalog.rooms(categoryId).stream().map(EntityMapper::toData).toList(); }
    public RoomData room(int id) { positive(id); return EntityMapper.toData(catalog.room(id).orElseThrow(NoSuchElementException::new)); }
    public List<RoomCategoryData> categories() { return catalog.categories().stream().map(EntityMapper::toData).toList(); }
    public RoomCategoryData category(int id) { positive(id); return EntityMapper.toData(catalog.category(id).orElseThrow(NoSuchElementException::new)); }
    public List<AdditionalServiceData> services() { return catalog.services().stream().map(EntityMapper::toData).toList(); }
    public AdditionalServiceData service(int id) { positive(id); return EntityMapper.toData(catalog.service(id).orElseThrow(NoSuchElementException::new)); }
    public List<PromoCodeData> promos(UserPrincipal actor) { access.requireStaff(access.actor(actor)); return catalog.promos().stream().map(EntityMapper::toData).toList(); }

    public List<RoomData> available(LocalDate start, LocalDate end, Integer categoryId) {
        dates(start, end); positive(categoryId);
        return catalog.available(start, end, categoryId).stream().map(EntityMapper::toData).toList();
    }

    @Transactional
    public RoomCategoryData saveCategory(UserPrincipal actor, Integer id, RoomCategoryRequest request) {
        write(actor, id);
        var value = id == null ? new RoomCategory() : catalog.category(id).orElseThrow(NoSuchElementException::new);
        value.setName(request.name.strip()); value.setPricePerDay(request.pricePerDay);
        if (id == null) { catalog.insert(value); } else { catalog.flush(); }
        return EntityMapper.toData(value);
    }

    @Transactional
    public RoomData saveRoom(UserPrincipal actor, Integer id, RoomRequest request) {
        write(actor, id); catalog.category(request.categoryId).orElseThrow(NoSuchElementException::new);
        var value = id == null ? new Room() : catalog.room(id).orElseThrow(NoSuchElementException::new);
        value.setCategoryId(request.categoryId); value.setRoomNumber(request.roomNumber.strip()); value.setIsAvailable(request.isAvailable);
        if (id == null) { catalog.insert(value); } else { catalog.flush(); }
        return EntityMapper.toData(value);
    }

    @Transactional
    public AdditionalServiceData saveService(UserPrincipal actor, Integer id, AdditionalServiceRequest request) {
        write(actor, id);
        var value = id == null ? new AdditionalService() : catalog.service(id).orElseThrow(NoSuchElementException::new);
        value.setName(request.name.strip()); value.setPrice(request.price);
        if (id == null) { catalog.insert(value); } else { catalog.flush(); }
        return EntityMapper.toData(value);
    }

    @Transactional
    public PromoCodeData savePromo(UserPrincipal actor, Integer id, PromoCodeRequest request) {
        write(actor, id);
        var value = id == null ? new PromoCode() : catalog.promo(id).orElseThrow(NoSuchElementException::new);
        value.setCode(request.code); value.setDiscountPercent(request.discountPercent); value.setIsActive(request.isActive);
        if (id == null) { catalog.insert(value); } else { catalog.flush(); }
        return EntityMapper.toData(value);
    }

    @Transactional public void deleteRoom(UserPrincipal actor, int id) { write(actor, id); catalog.delete(catalog.room(id).orElseThrow(NoSuchElementException::new)); }
    @Transactional public void deleteCategory(UserPrincipal actor, int id) { write(actor, id); catalog.delete(catalog.category(id).orElseThrow(NoSuchElementException::new)); }
    @Transactional public void deleteService(UserPrincipal actor, int id) { write(actor, id); catalog.delete(catalog.service(id).orElseThrow(NoSuchElementException::new)); }
    @Transactional public void deletePromo(UserPrincipal actor, int id) { write(actor, id); catalog.delete(catalog.promo(id).orElseThrow(NoSuchElementException::new)); }

    private void write(UserPrincipal actor, Integer id) { access.requireStaff(access.actor(actor)); positive(id); bookings.lockPricing(); }
    private void positive(Integer id) { if (id != null && id <= 0) { throw new IllegalArgumentException("ID must be positive"); } }
    private void dates(LocalDate start, LocalDate end) {
        if (start == null || end == null || !end.isAfter(start) || start.isBefore(LocalDate.now(zone))) {
            throw new IllegalArgumentException("Invalid stay dates");
        }
    }
}
