# ADR 0002 - Async messaging between ingestion and alerts

## Status
Accepted

## Context
When the ingestion service stores a new data point, alert rules must be evaluated.
A direct REST call would couple ingestion to alerts availability and block the
ingestion cycle.

## Decision
Ingestion publishes an `indicator.updated` event to a message broker
(RabbitMQ locally; Azure Service Bus in cloud, behind a Spring profile).
The alerts service consumes asynchronously.

## Consequences
- If alerts-service is down, events queue up; nothing is lost.
- Ingestion latency is independent of alert evaluation cost.
- New consumers (e.g. a websocket push service) can subscribe without changing ingestion.
