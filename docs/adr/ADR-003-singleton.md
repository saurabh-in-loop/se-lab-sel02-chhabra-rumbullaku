# ADR-003 — Singleton Pattern

**Status:** Rejected
**Date:** 2026-12-09
**Implemented by:** Not applicable

## Context

Multiple customers may attempt to book the same available travel option at the same time.

A possible solution would be to use a Singleton booking manager to ensure that only one instance of the booking manager exists.

## Decision

We decided not to use the Singleton pattern to solve concurrent booking problems.

Having only one instance of a booking manager does not guarantee that availability checks and booking operations are performed atomically.

Instead, concurrency should be handled using appropriate synchronization or database transactions.

## Alternatives considered

- Using a Singleton booking manager.
- Synchronizing the availability check and booking operation.
- Using database transactions to prevent conflicting bookings.

Synchronization or database transactions address the actual concurrency problem more directly.

## Consequences

- Unnecessary global state is avoided.
- Booking components remain easier to test.
- The system is not restricted to a single booking manager instance.
- Concurrency control must be implemented separately.
- Additional care is required to prevent double bookings.
