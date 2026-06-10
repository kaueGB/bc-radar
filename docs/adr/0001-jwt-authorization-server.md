# ADR 0001 - Dedicated auth service issuing JWTs (RS256 + JWKS)

## Status
Accepted

## Context
All BC Radar APIs need authentication. Options considered: (a) session-based auth at the
gateway, (b) a full OAuth2/OIDC server (Spring Authorization Server / Keycloak / Entra ID),
(c) a lightweight authorization service that issues RS256-signed JWTs and publishes its
public key via a JWKS endpoint.

## Decision
Option (c). The auth-service signs tokens with an RSA private key and exposes
`/.well-known/jwks.json`. Every other service is a standard Spring OAuth2 *resource server*
that validates tokens offline against the JWKS - no shared secrets, no network call per
request, no coupling between services and the user store.

## Consequences
- Services only depend on the JWKS URI; the auth-service can later be swapped for
  Microsoft Entra ID or Spring Authorization Server without touching resource servers.
- Asymmetric signing (RS256) means the private key never leaves the auth-service.
- Browser-based flows (authorization code + PKCE) are out of scope; this is an API-first
  portfolio. The migration path is documented and is a deliberate talking point.
