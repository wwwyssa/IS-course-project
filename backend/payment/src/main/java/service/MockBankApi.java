package service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Синхронный mock: не хранит реквизиты, запросы или состояние платежей. */
@Component
public class MockBankApi {
    private final Clock clock;

    public MockBankApi() { this(Clock.systemUTC()); }
    MockBankApi(Clock clock) { this.clock = clock; }

    public Result charge(String cardNumber, String expiry, String cvv, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2) {
            return new Result(null, false, "INVALID_AMOUNT");
        }
        if (!validNumber(cardNumber)) { return new Result(null, false, "INVALID_CARD_NUMBER"); }
        if (!validExpiry(expiry)) { return new Result(null, false, "INVALID_EXPIRY"); }
        if (cvv == null || !cvv.matches("[0-9]{3,4}")) { return new Result(null, false, "INVALID_CVV"); }
        return new Result("mock-" + UUID.randomUUID(), true, null);
    }

    /** В синхронном mock нет незавершённых списаний или внешней операции отмены. */
    public boolean cancel(String providerPaymentId) { return true; }

    private boolean validNumber(String number) {
        if (number == null || !number.matches("[0-9]{13,19}") || number.chars().allMatch(c -> c == '0')) { return false; }
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = number.charAt(i) - '0';
            if (doubleDigit) { digit *= 2; if (digit > 9) { digit -= 9; } }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return sum % 10 == 0;
    }

    private boolean validExpiry(String expiry) {
        if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/[0-9]{2}")) { return false; }
        YearMonth date = YearMonth.of(2000 + Integer.parseInt(expiry.substring(3)), Integer.parseInt(expiry.substring(0, 2)));
        return !date.isBefore(YearMonth.now(clock));
    }

    public record Result(String providerPaymentId, boolean succeeded, String error) {}
}
