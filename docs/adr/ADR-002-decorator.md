# ADR-002 — Wrap room matching with the accessibility filter

**Status** — Accepted  
**Implemented by** — Saurabh Chhabra

## Context

UC-01 asks for rooms matching destination, dates and guest count (FR-05), with an optional wheelchair-accessibility filter (FR-06). In Lab 2, `SearchCriteria.matches(room)` already evaluates candidates, `Room` knows its accessibility and capacity, and `Room.isAvailable()` checks dates against bookings and active holds. The accessibility flag changes one part of the search and can be combined with the other criteria.

## Decision

Introduce `RoomMatcher` as the **Component**, with `matches(room): Boolean`. Existing `SearchCriteria` becomes the **ConcreteComponent**. Its basic match checks the destination, capacity and availability for the requested dates. The search setup passes the `wheelchairRequired` option to `configure()`.

`RoomFilterDecorator` is the **Decorator**. It implements `RoomMatcher`, holds one wrapped matcher and declares an abstract `matches(room)` method. The concrete filter delegates to the wrapped matcher. `WheelchairAccessibleFilter` is the **ConcreteDecorator**. It accepts a room only when the wrapped matcher accepts it and the room is wheelchair-accessible. `Room.wheelchairAccessible()` exposes the existing accessibility flag. When the option is selected, the setup wraps the base matcher once. With the option cleared, it passes the base matcher directly. Both paths use the same search loop.

A result is a snapshot. Pressing Pay still calls the existing hold operation, which rechecks the room before reserving it (FR-08, FR-26).

## Alternatives considered

A single conditional in `SearchCriteria.matches()` is the shortest solution today. It would put each additional optional filter into that same method. A subclass for each combination would duplicate the base checks as options accumulate.

## Consequences

If a maximum nightly price filter is requested later, add one `MaximumPriceFilter` class and register it where the search options are assembled. The search loop, `SearchCriteria.matches()` and `WheelchairAccessibleFilter` stay the same. The cost today is an interface and wrapper classes for one optional filter, plus one more method call to follow when debugging. Test each wrapper with rooms that match and fail the base criteria.

## Demo scope

In `exercises/decorator/DecoratorDemo.java`, `configure()` returns the unmodified matcher or wraps it once. Both choices use `search(rooms, matcher)`. For the Hamburg request, the base search returns rooms 101 and 102. Accessibility removes 102. A separate check verifies that stays ending on check-in or starting on check-out do not block the room. The demo models occupied intervals in memory and leaves the hold operation to the wider hotel design.
