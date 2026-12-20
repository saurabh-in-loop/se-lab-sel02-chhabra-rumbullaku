import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

// Runnable subset of ADR-002: search using the same loop with or without a filter.
public class DecoratorDemo {
    public static void main(String[] args) {
        LocalDate start = LocalDate.of(2027, 1, 12);
        LocalDate end = start.plusDays(2);
        List<Room> rooms = List.of(
            new Room("101", "Hamburg", 2, true, List.of()),
            new Room("102", "Hamburg", 2, false, List.of()),
            new Room("103", "Hamburg", 2, true, List.of(new Stay(start, end))),
            new Room("104", "Berlin", 2, true, List.of()),
            new Room("105", "Hamburg", 1, true, List.of())
        );
        RoomMatcher basic = new SearchCriteria("Hamburg", start, end, 2);
        RoomMatcher accessible = configure(basic, true);

        List<String> all = search(rooms, configure(basic, false));
        List<String> filtered = search(rooms, accessible);
        System.out.println("Normal search: " + all);
        System.out.println("Accessible search: " + filtered);
        if (!all.equals(List.of("101", "102")) || !filtered.equals(List.of("101")))
            throw new AssertionError("Unexpected search results");
        Room adjacent = new Room("106", "Hamburg", 2, true,
                List.of(new Stay(start.minusDays(2), start), new Stay(end, end.plusDays(2))));
        if (!accessible.matches(adjacent)) throw new AssertionError("Adjacent stays do not overlap");
        rejectInvalid(start, start, 2);
        rejectInvalid(start, end, 0);
        System.out.println("All Decorator checks passed.");
    }
    static RoomMatcher configure(RoomMatcher basic, boolean wheelchairRequired) {
        return wheelchairRequired ? new WheelchairAccessibleFilter(basic) : basic;
    }
    static void rejectInvalid(LocalDate start, LocalDate end, int count) {
        try {
            new SearchCriteria("Hamburg", start, end, count);
            throw new AssertionError("Invalid criteria accepted");
        } catch (IllegalArgumentException expected) { /* Required behaviour. */ }
    }
    static List<String> search(List<Room> rooms, RoomMatcher matcher) {
        return rooms.stream().filter(matcher::matches).map(Room::roomId).toList();
    }
}

record Stay(LocalDate checkIn, LocalDate checkOut) {}
record Room(String roomId, String destination, int capacity,
            boolean wheelchairAccessible, List<Stay> unavailable) {
    public boolean isAvailable(LocalDate start, LocalDate end) {
        return unavailable.stream().noneMatch(stay ->
            start.isBefore(stay.checkOut()) && end.isAfter(stay.checkIn()));
    }
}

// Component
interface RoomMatcher {
    boolean matches(Room room);
}

// Concrete component: the normal destination, date and capacity checks.
class SearchCriteria implements RoomMatcher {
    private final String destination;
    private final LocalDate checkIn, checkOut;
    private final int guestCount;
    SearchCriteria(String destination, LocalDate checkIn, LocalDate checkOut, int guestCount) {
        this.destination = Objects.requireNonNull(destination);
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guestCount = guestCount;
        if (!validateDates() || !validateGuestCount())
            throw new IllegalArgumentException("Invalid search criteria");
    }
    public boolean validateDates() { return checkOut.isAfter(checkIn); }
    public boolean validateGuestCount() { return guestCount >= 1; }
    public boolean matches(Room room) {
        return destination.equalsIgnoreCase(room.destination())
            && room.capacity() >= guestCount && room.isAvailable(checkIn, checkOut);
    }
}

// Decorator base wraps another component.
abstract class RoomFilterDecorator implements RoomMatcher {
    protected final RoomMatcher wrapped;
    RoomFilterDecorator(RoomMatcher wrapped) { this.wrapped = Objects.requireNonNull(wrapped); }
    public abstract boolean matches(Room room);
}

// Concrete decorator adds one restriction without changing the wrapped matcher.
class WheelchairAccessibleFilter extends RoomFilterDecorator {
    WheelchairAccessibleFilter(RoomMatcher wrapped) { super(wrapped); }
    public boolean matches(Room room) {
        return wrapped.matches(room) && room.wheelchairAccessible();
    }
}
