# Q9 — Proposed security architecture

This is an academic proof of concept, not a production banking system. Use fictitious data only.

## Identity and authorization

- OpenID Connect / OAuth 2.0 with Keycloak as identity provider; Authorization Code + PKCE for Angular.
- Gateway validates JWT signature, issuer, audience and expiry; each microservice independently validates access tokens.
- Enforce least privilege: beneficiary read/write, transfer read/create/execute and assistant read-only scopes. Enforce ownership and separate approval of transfers at the service level, not just the UI.
- Protect MCP endpoints with service credentials, enforce user-scoped access on every tool, and expose only query tools. Validate and minimize/redact data sent to the LLM; never send real RIBs or credentials. Treat LLM outputs as untrusted.

## Communications and data

- HTTPS at the edge, mTLS between services, Axon transport TLS and authentication. Keep Eureka, Config, H2 and MCP internal. Restrict Actuator to operators.
- Store secrets outside Git (environment variables for demo, vault or managed secrets in production); rotate exposed keys. Encrypt databases and event-store volumes; restrict backup and log access.
- Validate inputs, add rate limiting and audit command execution with correlation IDs. Implement transaction authorization, real balance checks, idempotency and reconciliation before any production use.

## Current implementation vs proposal

Implemented: separate read-only MCP tools, API key supplied externally, loopback-only published Docker ports, H2 console disabled in Compose. No JWT, Keycloak, mTLS, real balance management or production-grade authorization is implemented yet. The UI and APIs are unauthenticated in the demo.
