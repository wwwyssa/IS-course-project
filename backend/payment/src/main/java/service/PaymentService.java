package service;

import dto.PaymentData;
import dto.PaymentRequest;
import java.util.List;
import java.util.NoSuchElementException;
import mapper.EntityMapper;
import model.*;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import repository.PaymentRepository;
import security.UserPrincipal;

@Service
@Transactional(readOnly = true)
public class PaymentService {
    private final PaymentRepository payments;
    private final MockBankApi bank;
    private final PaymentStateMachine states;

    public PaymentService(PaymentRepository payments, MockBankApi bank, PaymentStateMachine states) {
        this.payments = payments; this.bank = bank; this.states = states;
    }

    /** Блокировка брони удерживается до сохранения результата синхронного mock. */
    @Transactional
    public PaymentData create(UserPrincipal principal, PaymentRequest request) {
        if (request.bookingId == null || request.bookingId <= 0 || request.idemKey == null
                || request.idemKey.isBlank() || request.idemKey.length() > 255) { throw new IllegalArgumentException("Invalid payment request"); }
        var actor = actor(principal);
        payments.lockIdempotencyKey(request.idemKey);
        var booking = payments.lockBooking(request.bookingId).orElseThrow(NoSuchElementException::new);
        requireAccess(actor, booking);
        var existing = payments.byKey(request.idemKey);
        if (existing.isPresent()) {
            if (!existing.get().getBookingId().equals(request.bookingId)) {
                throw new PaymentConflictException("Ключ идемпотентности уже использован для другой брони");
            }
            cancelPayments(booking);
            return EntityMapper.toData(existing.get());
        }
        if (!payable(booking)) { throw new PaymentConflictException("Бронь недоступна к оплате или срок оплаты истёк"); }
        var owner = payments.user(payments.pet(booking.getPetId()).getOwnerId()).orElseThrow(NoSuchElementException::new);
        if (owner.getRole() != UserRole.OWNER || owner.getIsBanned()) { throw new PaymentConflictException("Оплата для этого владельца недоступна"); }
        if (payments.hasBlockingPayment(booking.getBookingId())) { throw new PaymentConflictException("У брони уже есть активный или успешный платёж"); }
        var payment = new Payment();
        payment.setBookingId(booking.getBookingId()); payment.setAmount(booking.getTotalAmount()); payment.setIdemKey(request.idemKey);
        payments.insert(payment);
        var result = bank.charge(request.cardNumber, request.expiry, request.cvv, payment.getAmount());
        if (result.succeeded()) {
            payment.setProviderPaymentId(result.providerPaymentId());
            transition(payment, PaymentEvent.CREATED);
            payment.setPaidAt(payments.now());
            transition(payment, PaymentEvent.SUCCEED);
        } else { transition(payment, PaymentEvent.FAIL); }
        // flush запускает trg_confirm_booking_after_payment в этой же транзакции.
        return EntityMapper.toData(payments.refresh(payment));
    }

    public PaymentData get(UserPrincipal principal, int id) {
        positive(id);
        var actor = actor(principal);
        var payment = payments.find(id).orElseThrow(NoSuchElementException::new);
        requireAccess(actor, payments.booking(payment.getBookingId()).orElseThrow(NoSuchElementException::new));
        return EntityMapper.toData(payment);
    }

    public List<PaymentData> list(UserPrincipal principal, int bookingId, PaymentStatus status, int limit, int offset) {
        positive(bookingId);
        if (limit < 1 || limit > 100 || offset < 0) { throw new IllegalArgumentException("Invalid pagination"); }
        requireAccess(actor(principal), payments.booking(bookingId).orElseThrow(NoSuchElementException::new));
        return payments.list(bookingId, status, limit, offset).stream().map(EntityMapper::toData).toList();
    }

    /** Отмена атомарна с транзакцией Booking; ошибка обработчика откатывает обе операции. */
    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void bookingClosed(BookingPaymentCancellation event) {
        if (event.bookingId() != null) {
            payments.lockBooking(event.bookingId()).ifPresent(this::cancelPayments);
        } else {
            for (int id : payments.cancellationBookingIds()) { payments.lockBooking(id).ifPresent(this::cancelPayments); }
        }
    }

    private void cancelPayments(Booking booking) {
        boolean closed = booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.EXPIRED
                || (booking.getStatus() == BookingStatus.AWAITING_PAYMENT && !booking.getTimePay().isAfter(payments.now()));
        for (var payment : payments.lockActivePayments(booking.getBookingId())) {
            if (closed && payment.getStatus() != PaymentStatus.CANCEL_REQUESTED) { transition(payment, PaymentEvent.REQUEST_CANCEL); }
            if (payment.getStatus() == PaymentStatus.CANCEL_REQUESTED && bank.cancel(payment.getProviderPaymentId())) {
                transition(payment, PaymentEvent.CANCEL);
            }
        }
    }

    private boolean payable(Booking booking) {
        return booking.getStatus() == BookingStatus.AWAITING_PAYMENT && booking.getTimePay().isAfter(payments.now());
    }
    private void transition(Payment payment, PaymentEvent event) {
        payment.setStatus(states.target(payment.getStatus(), event)); payments.flush();
    }
    private User actor(UserPrincipal principal) {
        if (principal == null) { throw new SecurityException("Authentication required"); }
        return payments.user(principal.userId()).orElseThrow(() -> new SecurityException("User not found"));
    }
    private void requireAccess(User actor, Booking booking) {
        if (actor.getRole() == UserRole.STAFF || actor.getRole() == UserRole.ADMIN) { return; }
        if (actor.getRole() != UserRole.OWNER || !actor.getUserId().equals(payments.pet(booking.getPetId()).getOwnerId())) {
            throw new SecurityException("No access to this booking's payments");
        }
    }
    private void positive(int value) { if (value <= 0) { throw new IllegalArgumentException("ID must be positive"); } }
}
