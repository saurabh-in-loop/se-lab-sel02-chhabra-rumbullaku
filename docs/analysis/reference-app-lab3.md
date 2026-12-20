# Reference App — Design Patterns (Lab 3)

## 1. The conditional

StayHub uses `BookingService.move()` in `src/main/java/com/stayhub/service/BookingService.java` (lines 131–147). After `current.canMoveTo(target)` succeeds, the service changes the status and chooses the timestamp to record.

```java
switch (target) {
    case CONFIRMED -> booking.setConfirmedAt(now);
    case CHECKED_IN -> booking.setCheckedInAt(now);
    case CHECKED_OUT -> booking.setCheckedOutAt(now);
    case CANCELLED -> booking.setCancelledAt(now);
    default -> { }
}
```

The service then adds a `BookingEvent` and saves the booking. In an isolated check of all 25 status pairs, five transitions set one timestamp and added one event each. The 20 rejected pairs produced neither effect.

## 2. Proposed refactoring with Observer

Keep the transition rules in `BookingStatus.allowedNext()` and `canMoveTo()` (`src/main/java/com/stayhub/domain/BookingStatus.java`, lines 41–52). Use **Observer** for what follows a valid change. As the subject, `BookingService` looks up the observers registered for the target status and passes each a `BookingChange` containing the booking, both statuses, time, actor, title and detail.

![BookingService notifies TransitionObserver implementations TimestampObserver and HistoryObserver by target status.](stayhub-observer.png)

For example, register a `TimestampObserver` with `Booking::setCheckedInAt` for `CHECKED_IN`. Bind the other targets to their setters in the same way. Register `HistoryObserver` for every accepted transition. Both observers run synchronously inside the transaction before the save. An invalid transition triggers neither.

## 3. What becomes easier, and at what cost

An `ArrivalCounter` can subscribe to `CHECKED_IN` without changing `move()` or the timestamp code. The registrations now determine which actions run. A missing registration could silently drop a timestamp, so tests must check each target. If timestamps were the only effect, the switch would be simpler.

## 4. One more structural problem

`BookingService.request()` (lines 58–64) checks both the minimum guest count and capacity. `changeDates()` (lines 305–318) repeats only the upper bound. With an available two-person room, both methods accepted one or two guests and rejected three. Only the edit accepted zero adults and zero children on a `REQUESTED` booking. Both methods should call a shared `validateGuestCount(room, adults, children)` before changing the booking.


