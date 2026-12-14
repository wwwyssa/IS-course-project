package service;

import dto.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import mapper.EntityMapper;
import model.*;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import repository.BookingRepository;
import repository.CatalogRepository;
import repository.PetRepository;
import security.UserPrincipal;

@Service
@Transactional(readOnly = true)
public class BookingService {
    private final BookingRepository bookings;
    private final PetRepository pets;
    private final CatalogRepository catalog;
    private final BookingAccessPolicy access;
    private final BookingStateMachine states;
    private final ZoneId zone;
    private final ApplicationEventPublisher events;

    public BookingService(BookingRepository bookings, PetRepository pets, CatalogRepository catalog,
                          BookingAccessPolicy access, BookingStateMachine states,
                          ApplicationEventPublisher events,
                          @org.springframework.beans.factory.annotation.Value("${app.booking.time-zone:Europe/Moscow}") String zone) {
        this.bookings = bookings; this.pets = pets; this.catalog = catalog; this.access = access;
        this.states = states; this.zone = ZoneId.of(zone);
        this.events = events;
    }

    @Transactional
    public BookingDetails create(UserPrincipal principal, CreateBookingRequest request) {
        bookings.lockPricing(); expireInternal();
        return createInternal(principal, request);
    }

    private BookingDetails createInternal(UserPrincipal principal, CreateBookingRequest request) {
        var actor = access.actor(principal);
        Pet pet = pets.lock(request.petId).orElseThrow(NoSuchElementException::new);
        access.requireManage(actor, pet); access.requireUnbannedOwner(pet);
        dates(request.startDate, request.endDate); selections(request.services);
        Room room = catalog.room(request.roomId).orElseThrow(NoSuchElementException::new);
        if (!room.getIsAvailable()) { throw new BookingConflictException("Номер выведен из эксплуатации"); }
        requireAvailable(pet.getPetId(), room.getRoomId(), request.startDate, request.endDate, 0);
        BigDecimal price = catalog.category(room.getCategoryId()).orElseThrow(NoSuchElementException::new).getPricePerDay();
        var booking = new Booking(); booking.setPetId(pet.getPetId()); booking.setRoomId(room.getRoomId());
        booking.setStartDate(request.startDate); booking.setEndDate(request.endDate); booking.setRoomPricePerDay(price);
        booking.setDiscountPercent(discount(request.promoCode)); bookings.insert(booking);
        for (var selection : request.services) {
            AdditionalService service = catalog.service(selection.serviceId).orElseThrow(NoSuchElementException::new);
            bookings.insertItem(new BookingServiceItem(null, booking.getBookingId(), service.getServiceId(), selection.quantity, service.getPrice()));
        }
        recalculate(booking); return details(booking);
    }

    public BookingQuote quote(BookingQuoteRequest request) {
        dates(request.startDate, request.endDate); selections(request.services);
        Room room = catalog.room(request.roomId).orElseThrow(NoSuchElementException::new);
        if (!room.getIsAvailable()) { throw new BookingConflictException("Номер выведен из эксплуатации"); }
        if (catalog.available(request.startDate, request.endDate, room.getCategoryId()).stream().noneMatch(r -> r.getRoomId().equals(room.getRoomId()))) {
            throw new BookingConflictException("Номер занят на выбранные даты");
        }
        for (var item : request.services) { catalog.service(item.serviceId).orElseThrow(NoSuchElementException::new); }
        var price = catalog.category(room.getCategoryId()).orElseThrow(NoSuchElementException::new).getPricePerDay();
        var discount = discount(request.promoCode);
        String json = request.services.stream().map(s -> "{\"service_id\":" + s.serviceId + ",\"quantity\":" + s.quantity + "}")
                .collect(java.util.stream.Collectors.joining(",", "[", "]"));
        return new BookingQuote(room.getRoomId(), request.startDate, request.endDate, price, discount,
                catalog.quote(request.startDate, request.endDate, price, json, discount));
    }

    @Transactional
    public List<BookingData> list(UserPrincipal principal, Integer petId, BookingStatus status, int limit, int offset) {
        var actor = access.actor(principal); access.page(limit, offset); requireBookingRole(actor);
        if (petId != null) { positive(petId); access.requireManage(actor, pets.find(petId).orElseThrow(NoSuchElementException::new)); }
        expireInternal();
        return bookings.list(access.staff(actor) ? null : actor.getUserId(), petId, status, limit, offset)
                .stream().map(EntityMapper::toData).toList();
    }

    @Transactional
    public BookingDetails get(UserPrincipal principal, int id) {
        expireInternal(); return details(authorized(principal, id, true));
    }

    @Transactional
    public BookingDetails changeDates(UserPrincipal principal, int id, StayDates request) {
        bookings.lockPricing(); expireInternal();
        var booking = authorized(principal, id, true); requireEditable(booking);
        Pet pet = pets.lock(booking.getPetId()).orElseThrow(NoSuchElementException::new); access.requireUnbannedOwner(pet);
        dates(request.startDate, request.endDate);
        if (!catalog.room(booking.getRoomId()).orElseThrow(NoSuchElementException::new).getIsAvailable()) { throw new BookingConflictException("Номер выведен из эксплуатации"); }
        requireAvailable(pet.getPetId(), booking.getRoomId(), request.startDate, request.endDate, id);
        booking.setStartDate(request.startDate); booking.setEndDate(request.endDate); recalculate(booking); return details(booking);
    }

    @Transactional
    public BookingDetails setService(UserPrincipal principal, int id, int serviceId, int quantity) {
        positive(serviceId); positive(quantity); bookings.lockPricing();
        var booking = authorized(principal, id, true); requireEditable(booking);
        var pet = pets.lock(booking.getPetId()).orElseThrow(NoSuchElementException::new); access.requireUnbannedOwner(pet);
        var selected = catalog.service(serviceId).orElseThrow(NoSuchElementException::new);
        var existing = bookings.items(id).stream().filter(i -> i.getServiceId().equals(serviceId)).findFirst();
        if (existing.isPresent()) { existing.get().setQuantity(quantity); }
        else { bookings.insertItem(new BookingServiceItem(null, id, serviceId, quantity, selected.getPrice())); }
        recalculate(booking); return details(booking);
    }

    @Transactional
    public BookingDetails deleteService(UserPrincipal principal, int id, int serviceId) {
        positive(serviceId); bookings.lockPricing(); var booking = authorized(principal, id, true); requireEditable(booking);
        var item = bookings.items(id).stream().filter(i -> i.getServiceId().equals(serviceId)).findFirst().orElseThrow(NoSuchElementException::new);
        bookings.deleteItem(item); recalculate(booking); return details(booking);
    }

    @Transactional
    public BookingDetails applyPromo(UserPrincipal principal, int id, String code) {
        bookings.lockPricing(); var booking = authorized(principal, id, true); requireEditable(booking);
        booking.setDiscountPercent(discount(code)); recalculate(booking); return details(booking);
    }

    @Transactional
    public BookingDetails removePromo(UserPrincipal principal, int id) {
        bookings.lockPricing(); var booking = authorized(principal, id, true); requireEditable(booking);
        booking.setDiscountPercent(BigDecimal.ZERO); recalculate(booking); return details(booking);
    }

    @Transactional
    public BookingDetails cancel(UserPrincipal principal, int id) {
        expireInternal(); var booking = authorized(principal, id, true);
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.EXPIRED) { return details(booking); }
        if (booking.getStatus() == BookingStatus.CONFIRMED && !booking.getStartDate().isAfter(today())) {
            throw new BookingConflictException("Подтверждённую бронь можно отменить только до дня заезда");
        }
        booking.setStatus(states.target(booking.getStatus(), BookingEvent.CANCEL)); bookings.flush();
        events.publishEvent(new BookingPaymentCancellation(id)); return details(bookings.refresh(booking));
    }

    @Transactional
    public BookingDetails checkIn(UserPrincipal principal, int id) {
        access.requireStaff(access.actor(principal)); var booking = authorized(principal, id, true);
        if (booking.getStatus() == BookingStatus.CHECKED_IN) { return details(booking); }
        if (today().isBefore(booking.getStartDate()) || !today().isBefore(booking.getEndDate())) { throw new BookingConflictException("Заселение возможно в период проживания"); }
        access.requireUnbannedOwner(pets.find(booking.getPetId()).orElseThrow(NoSuchElementException::new));
        booking.setStatus(states.target(booking.getStatus(), BookingEvent.CHECK_IN)); return details(bookings.refresh(booking));
    }

    @Transactional
    public BookingDetails checkOut(UserPrincipal principal, int id) {
        access.requireStaff(access.actor(principal)); var booking = authorized(principal, id, true);
        if (booking.getStatus() == BookingStatus.COMPLETED) { return details(booking); }
        states.target(booking.getStatus(), BookingEvent.CHECK_OUT);
        bookings.checkOut(id); return details(bookings.refresh(booking));
    }

    @Transactional
    public BookingDetails extend(UserPrincipal principal, int id, ExtensionRequest request) {
        bookings.lockPricing(); expireInternal(); var original = authorized(principal, id, true);
        if (original.getStatus() != BookingStatus.CONFIRMED && original.getStatus() != BookingStatus.CHECKED_IN) {
            throw new BookingConflictException("Продлить можно подтверждённое или текущее проживание");
        }
        if (original.getEndDate().isBefore(today())) { throw new BookingConflictException("Проживание уже закончилось"); }
        var continuation = new CreateBookingRequest(); continuation.petId = original.getPetId(); continuation.roomId = original.getRoomId();
        continuation.startDate = original.getEndDate(); continuation.endDate = request.endDate;
        return createInternal(principal, continuation);
    }

    @Transactional
    public void expireUnpaid() { expireInternal(); }

    private void expireInternal() { bookings.expire(); events.publishEvent(new BookingPaymentCancellation(null)); }
    private void requireEditable(Booking booking) {
        if (booking.getStatus() != BookingStatus.AWAITING_PAYMENT || !booking.getTimePay().isAfter(bookings.now())) {
            throw new BookingConflictException("Изменять можно только бронь с действующим сроком оплаты");
        }
        if (bookings.hasBlockingPayment(booking.getBookingId())) { throw new BookingConflictException("Есть активная или успешная попытка оплаты"); }
    }
    private Booking authorized(UserPrincipal principal, int id, boolean lock) {
        positive(id); var actor = access.actor(principal); requireBookingRole(actor);
        var booking = (lock ? bookings.lock(id) : bookings.find(id)).orElseThrow(NoSuchElementException::new);
        access.requireManage(actor, pets.find(booking.getPetId()).orElseThrow(NoSuchElementException::new)); return booking;
    }
    private void requireBookingRole(User actor) {
        if (!access.staff(actor) && actor.getRole() != UserRole.OWNER) { throw new SecurityException("No booking access"); }
    }
    private BookingDetails details(Booking booking) {
        return new BookingDetails(EntityMapper.toData(booking), bookings.items(booking.getBookingId()).stream().map(EntityMapper::toData).toList(),
                bookings.payments(booking.getBookingId()).stream().map(EntityMapper::toData).toList());
    }
    private void recalculate(Booking booking) { bookings.recalculate(booking.getBookingId()); bookings.refresh(booking); }
    private BigDecimal discount(String code) {
        if (code == null) { return BigDecimal.ZERO; }
        if (code.isBlank()) { throw new IllegalArgumentException("Empty promo code"); }
        var promo = catalog.promo(code.strip().toUpperCase(Locale.ROOT)).orElseThrow(() -> new NoSuchElementException("Promo not found"));
        if (!promo.getIsActive()) { throw new BookingConflictException("Промокод отключён"); }
        return promo.getDiscountPercent();
    }
    private void requireAvailable(int pet, int room, LocalDate start, LocalDate end, int excluded) {
        if (bookings.petOverlaps(pet, start, end, excluded)) { throw new BookingConflictException("У питомца уже есть бронь на эти даты"); }
        if (bookings.roomOverlaps(room, start, end, excluded)) { throw new BookingConflictException("Номер занят на выбранные даты"); }
    }
    private void dates(LocalDate start, LocalDate end) {
        if (start == null || end == null || !end.isAfter(start) || start.isBefore(today())) { throw new IllegalArgumentException("Invalid stay dates"); }
    }
    private LocalDate today() { return LocalDate.now(zone); }
    private void positive(int value) { if (value <= 0) { throw new IllegalArgumentException("Value must be positive"); } }
    private void selections(List<ServiceSelection> selections) {
        var seen = new HashSet<Integer>();
        for (var item : selections) {
            if (!seen.add(item.serviceId)) { throw new IllegalArgumentException("Duplicate service selection"); }
        }
    }
}
