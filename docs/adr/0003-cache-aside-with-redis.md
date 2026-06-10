# ADR 0003 - Cache-aside with Redis for hot reads

## Status
Accepted

## Context
"Latest value of an indicator" is by far the most frequent query and the data changes
at most a few times per day.

## Decision
Cache-aside in the indicators-service via Spring Cache + Redis with a 10-minute TTL.
History queries (ranged) go straight to PostgreSQL.

## Consequences
- The hot path rarely touches the database.
- Stale window is bounded by the TTL; acceptable for daily/monthly series.
- Chosen over read-through/write-through to keep the cache an optimization,
  not a dependency: if Redis is down the API still works.
