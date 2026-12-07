# ENSET — Distributed Agentic Banking System

Academic proof of concept by Elghouali Zakariae.

## Architecture

```mermaid
flowchart LR
  UI[Angular] --> GW[Reactive Gateway]
  GW --> B[Beneficiary Service]
  GW --> T[Transfer Service]
  GW --> C[Chatbot Service]
  B --> AX[(Axon Event Store)]
  T --> AX
  B --> HB[(H2 projection)]
  T --> HT[(H2 projection)]
  C -->|MCP SSE read tools| B
  C -->|MCP SSE read tools| T
  C --> AI[OpenAI]
  GW -. discovery .-> E[Eureka]
  B -. registration .-> E
  T -. registration .-> E
  C -. registration .-> E
  CF[Config Server] -. configuration .-> GW
  CF -. configuration .-> B
  CF -. configuration .-> T
  CF -. configuration .-> C
```

Java 21, Spring Boot 3.4.3, Spring Cloud 2024.0.1, Axon 4.11.3, Spring AI 1.0.0, Angular 21.

## Docker quick start

Prerequisites: Docker with Compose v2 and a valid OpenAI API key for conversational requests. Copy .env.example to .env and set the key locally, or set OPENAI_API_KEY in the shell. Never commit it.

```sh
docker compose config --quiet
docker compose build discovery-service frontend
docker compose up -d --no-build --wait --wait-timeout 360
docker compose ps
```

- Frontend: http://localhost:4201
- Gateway: http://localhost:8088
- Eureka: http://localhost:8762
- Axon dashboard: http://localhost:8025

The backend image is built once and shared by six separately running services. Compose publishes alternate loopback ports to avoid clashes with native development. All other services remain internal. Axon volumes are separate from native development data; H2 projections are in-memory.

```sh
python scripts/smoke_test.py
docker compose down
```

The smoke test writes fictitious demo records and checks the gateway, projections, transfer transition, MCP discovery and frontend proxy. Do not use against real data. It does not invoke OpenAI; live chatbot testing requires a valid key. Do not use down -v unless you intend to erase the demo event store.

## Native development

Java 21, Maven 3.9+, Node 24, npm and Axon Server 2024.2.0 (gRPC 8124, dashboard 8024).

Run mvn clean package from the root. Start discovery-service (8761), config-service (8888), beneficiary-service (8081), transfer-service (8082), chat-bot-service (8083), and gateway-service (8080), in that order, using each module's target JAR. Set OPENAI_API_KEY in the chatbot process environment. Start Angular in banking-frontend with npm ci then npx ng serve --port 4200 --proxy-config proxy.conf.json.

## REST through the gateway

| Method | Path | Purpose |
|---|---|---|
| GET | /api/beneficiaries | List beneficiaries |
| POST | /api/beneficiaries | Create: firstName, lastName, rib, type |
| GET | /api/beneficiaries/{id} | Find beneficiary |
| GET | /api/transfers | List transfers |
| POST | /api/transfers | Create: beneficiaryId, sourceRib, amount, description, type |
| GET | /api/transfers/{id} | Find transfer |
| PATCH | /api/transfers/{id}/status | Change status: status |
| GET | /api/chat/tools | Discover read-only MCP tools |
| POST | /api/chat | Ask: message |

CQRS/Event Sourcing: command handlers enforce business rules, events persist in Axon, event handlers populate independent H2 read models. RIB validation and balance checks are simulated; the transfer amount must exceed 100 MAD and the simulated balance is 10,000 MAD. PENDING can transition to EXECUTED, CANCELED or REJECTED; terminal states cannot change. No real debit or beneficiary existence verification is implemented.

## Automated validation

GitHub Actions builds the backend (including aggregate tests) and Angular, deploys a temporary Compose environment, runs the integration smoke test and cleans up. No real OpenAI secret is needed in CI because no LLM calls are made. This is an integration deployment, not production deployment.

See [security proposal](docs/SECURITY.md). Use synthetic records only.
