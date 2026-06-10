# ADR 0004 - Single PostgreSQL instance, schema-per-concern

## Status
Accepted (revisit before production)

## Context
Strict database-per-service is the microservices ideal, but triples the
infra cost of a portfolio project.

## Decision
One PostgreSQL instance; each service owns its tables and never reads another
service's tables directly (communication happens via REST or events).
Ownership boundaries are enforced by convention and documented here.

## Consequences
- Cheap to run locally and on Azure free tiers.
- The logical boundary is preserved, so a physical split later is mechanical.
- This trade-off is explicit interview material: knowing *when not to* apply
  a pattern is part of architecture.
