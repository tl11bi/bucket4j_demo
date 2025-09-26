# Demo API — Bucket4j Local Throttling

Opinionated Spring Boot demo that enforces per-user request throttling using Bucket4j in local (in-process) mode configured via `application.yml`.

## What it shows

- Header-keyed rate limits (default `X-User-Id`)
- Canonical rule: 2 requests per minute per distinct header value
- Paths protected by config (default `/api/**`)
- Local in-memory storage (Caffeine via Spring Cache)
- Standard 429 responses with informative headers from the starter
- Actuator metrics enabled for quick inspection

## Endpoints

- `GET /api/ping` → `pong`
- `GET /api/data` → JSON payload

## How throttling works (local mode)

The `bucket4j-spring-boot-starter` provides a servlet filter configured via YAML. In this demo it:

- Builds a key from the `X-User-Id` header (configurable)
- Falls back to a configurable key when the header is missing (e.g., `ANON`)
- Caps each key to 2 requests per 1 minute
- Emits standard headers (remaining tokens, reset time)

Optionally, you can require the header to be present and block requests lacking it before they reach the rate limiter. Toggle this via `demo.rate-limit.require-header=true`.

## Local vs. distributed

- Local/in-process: each app instance holds its own buckets in-memory (Caffeine). Simple, no external deps, but per-node drift in multi-instance deployments.
- Distributed: for production/multi-instance, move Bucket4j to a shared backend (e.g., Redis, Hazelcast) so tokens are consistent across nodes. This demo stays local for clarity.

## Try it

```bash
mvn -q -f demo_api/pom.xml spring-boot:run
```

In another terminal:

```bash
curl -i localhost:8080/api/ping -H "X-User-Id: alice"
curl -i localhost:8080/api/ping -H "X-User-Id: alice"   # allowed (2/2)
curl -i localhost:8080/api/ping -H "X-User-Id: alice"   # 429

curl -i localhost:8080/api/ping -H "X-User-Id: bob"     # allowed (separate key)
```

Actuator metrics:

```bash
curl localhost:8080/actuator/metrics
```

## Configuration

Relevant YAML (see `src/main/resources/application.yml`):

- `demo.rate-limit.header-name`: header used as the key (default `X-User-Id`)
- `demo.rate-limit.require-header`: block requests missing the header (default `false`)
- `demo.rate-limit.fallback-key`: key used when header missing and not required (default `ANON`)
- `demo.rate-limit.missing-header-status`: status code when header is required but missing (default `401`)
- `demo.rate-limit.protected-paths`: paths checked for header presence
- `bucket4j.filters[0].url`: which requests are rate-limited (regex)
- `bucket4j.filters[0].rate-limits[0].bandwidths`: capacity/time window (2 per minute by default)

You can change the header name, protected URL patterns, and the limit values without touching Java code.

## Notes on annotations

This demo intentionally configures limits via YAML. If you prefer method-level annotations like `@RateLimit`, you can implement a small Spring AOP aspect that reads limit policies from config and uses Bucket4j core — but the official starter focuses on filter-based, configuration-driven setup, which is what we demonstrate here.

