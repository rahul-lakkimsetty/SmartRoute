# SmartRoute - Architecture Decision Log & Product Memory

This document tracks key product decisions, architectural choices, and technical trade-offs agreed upon during the product discovery process. It will serve as our guide during implementation.

---

## 1. Core API & Integration Model
* **Decision:** Mirror the OpenAI Chat Completions API format (`/v1/chat/completions`).
* **Why:** This makes SmartRoute a **drop-in proxy**. Client applications can switch to SmartRoute by simply changing their API base URL, requiring zero code changes in their codebase.
* **Scope Constraint:** For the MVP, we will only support **non-streaming** requests (waiting for the full response and returning it all at once) to keep execution threads simple and reliable. Streaming (Server-Sent Events) is postponed for post-MVP.

## 2. Configuration Model
* **Decision:** **Static Configuration** (loaded from a YAML file at startup, e.g., `gateway-config.yaml`).
* **Why:** Avoids the complexity of CRUD APIs, database synchronization, and concurrent hot-swapping during active requests. 
* **Design Detail:** We will design the config interfaces to be decoupled. In the future, we can swap in a dynamic DB/Redis-backed loader without modifying the core routing engine logic.

## 3. Downstream API Integration & Testing
* **Decision:** Use a **Mock Provider** (simulated local server) for local development and testing.
* **Why:** Keeps the project 100% free to build, test, and run. It also allows us to simulate network timeouts and HTTP 500 errors on demand to verify our gateway's resiliency logic. Real API keys can be configured at the end for demonstration.

## 4. Routing Strategies
* **Decision:** Support **Tier-Based Routing** based on client-requested Service Level Objectives (SLOs):
  1. `economy-tier` (routes to the cheapest available model/provider).
  2. `speed-tier` (routes to the provider with the lowest dynamic response time).
  3. `premium-tier` (routes to the highest accuracy model, using latency/cost as fallback criteria).

## 5. Storage Strategy (In-Memory First, Redis Later)
* **Decision:** Start with **In-Memory** data structures for the MVP, but design the code using Java interfaces so we can easily swap in **Redis** via Docker Compose later.
* **Why:** This guarantees a working MVP within week 1-2 without being blocked by Docker/Redis setup. In week 2-3, we can migrate to Redis. This interface-driven migration is a fantastic talking point for interviews, demonstrating decoupled architecture.

## 6. Security & Authentication
* **Decision:** **Static API Keys** configured in YAML (e.g., `gateway-config.yaml`) and verified using a Spring Boot `Filter` (Filter middleware).
* **Why:** Simpler to write (under 40 lines of code), highly secure for an MVP, and avoids the overhead of database schema setups or OAuth providers.

## 7. Observability & Benchmarking
* **Decision:** Standardized metrics collection via **Spring Boot Actuator** and **Micrometer**, exported to **Prometheus**, and visualized in **Grafana**. Performance and concurrency verification will be load-tested using **k6** scripts.
* **Why:** Instantly gives the project a "production-ready" look and allows us to verify rate limiting, latency routing, and circuit breaker behavior under simulated heavy load.

## 8. Package Structure (Hexagonal Architecture / Ports & Adapters)
* **Decision:** Organize files into a core package containing business logic and interfaces (`core.domain`, `core.ports`, `core.service`), and an adapters package for external details (`adapters.inbound`, `adapters.outbound`, `adapters.config`).
* **Why:** Ensures our core routing engine is completely isolated from framework and database dependencies. It allows us to swap in Redis without changing any core logic, providing clean SOLID design.

## 9. HTTP Client Choice (Spring 6 RestClient)
* **Decision:** Use Spring Boot 3's synchronous **`RestClient`** rather than the reactive `WebClient`.
* **Why:** Synchronous code (one request per thread) is significantly easier to write, read, and debug. Reactive programming (`WebClient`/WebFlux) introduces unnecessary complexity (Mono/Flux streams) that would endanger our 2-3 week timeline.

## 10. Timeout Segmentation (Connection vs. Read Timeouts)
* **Decision:** Configure separate connection and read timeouts on the HTTP client:
  * **Connection Timeout:** Set short (e.g., 1 second) to detect crashed or unreachable servers instantly.
  * **Read Timeout:** Set longer (e.g., 15–30 seconds) to allow the LLM to complete generation without being cut off prematurely.
* **Why:** Solves the problem of hanging connections while avoiding false-failure retries during slow AI text generation.

## 11. Latency Tracker Algorithm
* **Decision:** Use a **Sliding Window (Simple Moving Average)** to track the last 50-100 request durations per provider.
* **Why:** It accurately represents recent performance (ignoring historical anomalies) and is highly intuitive to explain in an interview. We will use thread-safe data structures to manage the fixed-size queue in-memory.

## 12. Core Services & Interfaces Design
* **Decision:** The application core will revolve around the `RoutingEngine`, which delegates tasks to injected Port interfaces (`RateLimiter`, `LatencyTracker`, `ProviderClient`) and ranks providers using the `RoutingStrategy` interface (`CostRoutingStrategy`, `LatencyRoutingStrategy`).
* **Why:** Adheres to the Single Responsibility Principle and Open-Closed Principle. The RoutingEngine only coordinates the flow (check rate limit -> rank candidates -> try/retry/failover -> return), making it highly testable and robust.
