# ADR-002 — Wrap room matching with the accessibility filter

**Status** — Accepted  
**Implemented by** — Saurabh Chhabra

## Context

UC-01 asks for rooms matching destination, dates and guest count (FR-05), with an optional wheelchair-accessibility filter (FR-06). In Lab 2, `SearchCriteria.matches(room)` already evaluates candidates, `Room` knows its accessibility and capacity, and `Room.isAvailable()` checks dates against bookings and active holds. The accessibility flag changes one part of the search and can be combined with the other criteria.

## Decision

Introduce `RoomMatcher` as the **Component**, with `matches(room): Boolean`. Existing `SearchCriteria` becomes the **ConcreteComponent**. Its basic match checks the destination, capacity and availability for the requested dates. The search setup reads the existing `wheelchairRequired` option.

`RoomFilterDecorator` is the **Decorator**. It implements `RoomMatcher`, holds one wrapped matcher and delegates to it. `WheelchairAccessibleFilter` is the **ConcreteDecorator**. It accepts a room only when the wrapped matcher accepts it and the room is wheelchair-accessible. Add a read-only query on `Room` for its existing accessibility flag. When the option is selected, the setup wraps the base matcher once. With the option cleared, it passes the base matcher directly. Both paths use the same search loop.

A result is a snapshot. Pressing Pay still calls the existing hold operation, which rechecks the room before reserving it (FR-08, FR-26).

## Alternatives considered

A single conditional in `SearchCriteria.matches()` is the shortest solution today. It would put each additional optional filter into that same method. A subclass for each combination would duplicate the base checks as options accumulate.

## Consequences

If a maximum nightly price filter is requested later, add one `MaximumPriceFilter` class and register it where the search options are assembled. The search loop, `SearchCriteria.matches()` and `WheelchairAccessibleFilter` stay the same. The cost today is an interface and wrapper classes for one optional filter, plus one more method call to follow when debugging. Test each wrapper with rooms that match and fail the base criteria.
