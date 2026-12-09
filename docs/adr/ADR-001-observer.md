# ADR-001 — Observer Pattern

**Status:** Accepted
**Date:** 2026-12-09
**Implemented by:** Not yet implemented

## Context

When a booking is confirmed or cancelled, the system needs to notify the customer. In the future, other components might also need to react to changes in the booking status.

Directly connecting the booking logic with every notification component would increase coupling between the classes.

## Decision

We decided to use the Observer pattern for booking status changes.

The booking acts as the subject and the notification components act as observers. When the booking status changes, the registered observers are notified.

This separates the booking logic from the notification logic.

## Alternatives considered

- Sending notifications directly from the booking class.
- Using a separate notification service that is called manually whenever a booking changes.

These alternatives would require additional changes to the booking logic whenever new notification components are introduced.

## Consequences

- Reduced coupling between booking and notification components.
- New observers can be added without modifying the booking logic.
- Notification logic can be maintained separately.
- Additional interfaces and observer registration are required.
