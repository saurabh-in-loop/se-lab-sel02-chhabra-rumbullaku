# ADR-002 — Decorator Pattern

**Status:** Accepted
**Date:** 2026-12-09
**Implemented by:** Not yet implemented

## Context

Customers need to search for available travel options. Some customers also require wheelchair-accessible options.

Adding every possible search filter directly to the main search class would make the class more complex and difficult to extend.

## Decision

We decided to use the Decorator pattern for optional search filters.

The basic search functionality remains unchanged. A wheelchair-accessibility decorator wraps the search component and filters its results.

Additional decorators can be introduced if more search filters are required in the future.

## Alternatives considered

- Adding all search filters directly to the search class.
- Creating subclasses for different combinations of search filters.

The first alternative increases the complexity of the search class. The second alternative could result in too many subclasses when multiple filters are combined.

## Consequences

- The basic search functionality remains independent of optional filters.
- Search filters can be combined dynamically.
- New filters can be added without modifying the existing search component.
- Additional classes and interfaces are required.
- Multiple decorators may make debugging more difficult.
