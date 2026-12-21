# ADR-001 — Send guest booking notices with Observer

**Status** — Accepted  
**Implemented by** — Luka Rumbullaku

## Context

In UC-01 (Book a Room), the guest receives confirmation after payment succeeds during an active room hold (FR-08, FR-09). In UC-03 (Cancel a Booking), guests receive a cancellation notice. An eligible owner cancellation must notify the guest automatically (FR-21, FR-28). In Lab 2, both transitions pass through `Booking`. Putting email calls inside `confirm()` and `cancel()` would make that class responsible for both the reservation and message delivery.

## Decision

`Booking` is the **Subject**. It keeps a set of subscribers and exposes `subscribe()` and `unsubscribe()`. The **Observer** interface is `BookingObserver`, with one callback, `onBookingChanged(bookingId, status)`.

The two **ConcreteObservers** are `ConfirmationEmail` and `CancellationEmail`. The workflow registers both for the booking's guest before the first notification and restores the subscriptions when loading a booking for cancellation. A confirmed booking is saved only after payment succeeds and the hold passes its final check. Each sends only on its matching status. After a successful transition, `Booking.notifyObservers()` passes the booking ID and the new status to each subscriber. A declined payment, expired hold, rejected cancellation or repeated request with no state change produces no success notice.

Eligibility, refund calculation and requesting the refund stay with the booking, cancellation and refund workflow. A cancellation notice may confirm that the stay was cancelled even while a refund is pending.

## Alternatives considered

Direct calls from `Booking` to an email sender are shorter for a single message type. They would put delivery choices inside both state-changing methods. Polling bookings for status changes would also work, but would add delay and require tracking which changes had already been seen.

## Consequences

Adding an in-app cancellation notice takes one new `BookingObserver` and one registration at checkout. Neither `Booking` nor the existing email observers needs an edit. Registration and delivery failures now need attention. Record a failed delivery for retry using the booking, status and recipient so that retrying an email does not repeat the cancellation or the refund. The demo checks callbacks with an in-memory recorder.

## Demo scope

In `exercises/observer/ObserverDemo.java`, `Booking.confirm(payment, hold, now)` accepts a successful payment for exactly the agreed total before the hold expires. `Booking.cancel(reason, now, who)` returns a cancellation only for an eligible request. The cancellation keeps the initiator, reason, time, first-night price and paid amount. The demo uses integer cents and fixed instants. It checks duplicate subscriptions and transitions, unsubscription, the 14-day owner threshold and the 48-hour guest threshold. Persistence, delivery retries and external refunds are outside this demo.
