import java.time.*;
import java.util.*;

// Runnable subset of ADR-001; local printouts simulate delivery, not real emails.
public class ObserverDemo {
    public static void main(String[] args) {
        Instant now = Instant.parse("2026-12-10T12:00:00Z");
        Instant checkIn = now.plus(Duration.ofDays(14));
        Booking booking = new Booking("B-101", checkIn, 20000, 10000);
        ConfirmationEmail confirmation = new ConfirmationEmail("guest@example.test");
        booking.subscribe(confirmation);
        booking.subscribe(confirmation); // A set prevents duplicate registration.
        List<BookingStatus> observed = new ArrayList<>();
        BookingObserver history = (id, status) -> observed.add(status);
        booking.subscribe(history);
        CancellationEmail cancelled = new CancellationEmail("guest@example.test");
        booking.subscribe(cancelled);
        // Declined payment and expired hold must not produce success events.
        check(!booking.confirm(new Payment(20000, false), new RoomHold(now.plusSeconds(60)), now));
        check(!booking.confirm(new Payment(20000, true), new RoomHold(now), now));
        check(!booking.confirm(new Payment(19999, true), new RoomHold(now.plusSeconds(60)), now));
        check(observed.isEmpty());
        check(booking.confirm(new Payment(20000, true), new RoomHold(now.plusSeconds(60)), now));
        check(!booking.confirm(new Payment(20000, true), new RoomHold(now.plusSeconds(60)), now));
        check(confirmation.sentCount == 1 && observed.equals(List.of(BookingStatus.CONFIRMED)));
        booking.unsubscribe(history);
        // Owner cancellation one day too late or without a reason is rejected.
        check(booking.cancel(" ", now, CancelledBy.OWNER) == null);
        check(booking.cancel("Maintenance", now.plus(Duration.ofDays(1)), CancelledBy.OWNER) == null);
        // Exactly 14 days is eligible for a full refund.
        Cancellation result = booking.cancel("Maintenance", now, CancelledBy.OWNER);
        check(result != null && result.calculateRefund().amount() == 20000);
        check(booking.cancel("Maintenance", now, CancelledBy.OWNER) == null);
        check(cancelled.sentCount == 1 && confirmation.sentCount == 1);
        check(result.reason().equals("Maintenance") && observed.size() == 1);
        System.out.println("Owner refund at 14 days: " + result.calculateRefund().amount() + " cents.");
        checkGuestRefund(Duration.ofHours(48), 20000);
        checkGuestRefund(Duration.ofHours(48).minusSeconds(1), 10000);
        System.out.println("Guest refund at 48 hours: 20000 cents. One second later: 10000 cents.");
        System.out.println("All Observer checks passed.");
    }
    static void checkGuestRefund(Duration remaining, int expected) {
        Instant now = Instant.parse("2026-12-10T12:00:00Z");
        Booking b = new Booking("G-1", now.plus(remaining), 20000, 10000);
        check(b.confirm(new Payment(20000, true), new RoomHold(now.plusSeconds(30)), now));
        Cancellation c = b.cancel("Travel plans changed", now, CancelledBy.GUEST);
        check(c != null && c.calculateRefund().amount() == expected);
    }
    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected booking result");
    }
}
enum BookingStatus { PENDING, CONFIRMED, CANCELLED }
enum CancelledBy { GUEST, OWNER }
record Payment(int amount, boolean successful) {}
record RoomHold(Instant expiresAt) {
    boolean isActive(Instant now) { return now.isBefore(expiresAt); }
}

// Observer interface from the class diagram.
interface BookingObserver {
    void onBookingChanged(String bookingId, BookingStatus status);
}

// Subject: only successful state transitions notify the registered observers.
class Booking {
    private final String bookingId;
    private final Instant checkIn;
    private final int agreedTotal;
    private final int firstNightPrice;
    private final Set<BookingObserver> observers = new LinkedHashSet<>();
    private BookingStatus status = BookingStatus.PENDING;
    private int paidAmount;

    Booking(String bookingId, Instant checkIn, int agreedTotal, int firstNightPrice) {
        if (agreedTotal <= 0 || firstNightPrice < 0 || firstNightPrice > agreedTotal)
            throw new IllegalArgumentException("Invalid price in cents");
        this.bookingId = Objects.requireNonNull(bookingId);
        this.checkIn = Objects.requireNonNull(checkIn);
        this.agreedTotal = agreedTotal;
        this.firstNightPrice = firstNightPrice;
    }

    public void subscribe(BookingObserver observer) { observers.add(Objects.requireNonNull(observer)); }
    public void unsubscribe(BookingObserver observer) { observers.remove(observer); }
    private void notifyObservers() {
        for (BookingObserver observer : List.copyOf(observers)) {
            observer.onBookingChanged(bookingId, status);
        }
    }

    public boolean confirm(Payment payment, RoomHold hold, Instant now) {
        if (status != BookingStatus.PENDING || !payment.successful()
                || payment.amount() != agreedTotal || !hold.isActive(now)) return false;
        paidAmount = payment.amount();
        status = BookingStatus.CONFIRMED;
        notifyObservers();
        return true;
    }

    public Cancellation cancel(String reason, Instant now, CancelledBy who) {
        if (status != BookingStatus.CONFIRMED) return null;
        if (!Cancellation.isEligible(checkIn, now, who, reason)) return null;
        Cancellation cancellation = new Cancellation(checkIn, now, who, reason, firstNightPrice, paidAmount);
        status = BookingStatus.CANCELLED;
        notifyObservers();
        return cancellation;
    }
}

// Small domain helpers to make a rejected cancellation test realistic.
record Cancellation(Instant checkIn, Instant cancelledAt, CancelledBy cancelledBy, String reason,
                    int firstNightPrice, int paidAmount) {
    public static boolean isEligible(Instant checkIn, Instant time, CancelledBy who, String reason) {
        if (who == CancelledBy.OWNER) {
            return reason != null && !reason.isBlank()
                && Duration.between(time, checkIn).compareTo(Duration.ofDays(14)) >= 0;
        }
        return who == CancelledBy.GUEST;
    }
    public int calculateFee() {
        if (cancelledBy == CancelledBy.OWNER
                || Duration.between(cancelledAt, checkIn).compareTo(Duration.ofHours(48)) >= 0) return 0;
        return firstNightPrice;
    }
    public Refund calculateRefund() { return new Refund(paidAmount - calculateFee()); }
}
record Refund(int amount) {}

// Concrete observers: each handles only the status relevant to its notice.
class ConfirmationEmail implements BookingObserver {
    private final String recipientEmail;
    int sentCount;
    ConfirmationEmail(String email) { recipientEmail = email; }
    public void onBookingChanged(String id, BookingStatus status) {
        if (status == BookingStatus.CONFIRMED) {
            sentCount++;
            System.out.println("Confirmation: " + id + " -> " + recipientEmail);
        }
    }
}
class CancellationEmail implements BookingObserver {
    private final String recipientEmail;
    int sentCount;
    CancellationEmail(String email) { recipientEmail = email; }
    public void onBookingChanged(String id, BookingStatus status) {
        if (status == BookingStatus.CANCELLED) {
            sentCount++;
            System.out.println("Cancellation: " + id + " -> " + recipientEmail);
        }
    }
}
