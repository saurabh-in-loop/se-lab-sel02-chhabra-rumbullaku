# ADR-003 — Reject a Singleton for room availability

**Status** — Rejected  
**Implemented by** — No implementation planned

## Context

In UC-01 two guests may press Pay for the same room and overlapping dates. FR-08 requires a temporary hold, FR-25 releases an unpaid hold after 30 minutes and FR-26 forbids overlapping confirmed bookings. A single shared availability manager looks attractive because every request could ask it for permission to reserve the room.

## Decision

Reject a process-global `AvailabilityManager.getInstance()`. A single instance still permits two callers to check the room before either creates a hold. Two running copies of the application would each have their own instance.

## Alternatives considered

Keep the availability rule on `Room`, as in Lab 2. At the point where `Room.createHold()` makes its decision, the overlap check and recording the hold must succeed together. In an in-memory demo both steps can use the same per-room lock. With shared storage, coordinate conflicting writes there. `RoomHold` owns expiry. Booking confirmation must recheck and consume the active hold as part of committing the reservation.

## Consequences

Independent tests can build separate rooms, holds and bookings. The implementation must still coordinate genuinely competing writes. To test it, try two overlapping requests on one room and verify that at most one active hold is granted.

## When we would reconsider

A Singleton would fit a different constraint: one process is the sole authority for the inventory, a provider permits exactly one open inventory session in that process, and every booking path must share its lifetime. We could then consider a Singleton for that session. The overlap check and reservation would still need to be atomic.
