# Working Title: SmartRoute

## Purpose

SmartRoute is my first major backend engineering project.

It is primarily being built to strengthen my resume and prepare for Software Engineering placements.

The objective is to build a production-inspired backend system that demonstrates software engineering, backend architecture, object-oriented design and system design.

This is **not** intended to be an AI research project.

---

## Project Idea

Modern AI applications increasingly use multiple LLM providers such as OpenAI, Claude, Gemini, DeepSeek and local models.

Each provider differs in API, latency, reliability, cost and availability. As a result, applications often duplicate infrastructure logic for routing, retries, failover and monitoring.

SmartRoute aims to solve this by acting as a **Policy-Driven AI Gateway**.

Applications communicate with a single REST API while SmartRoute manages provider abstraction, routing, reliability and observability.

Rather than being just another load balancer, the gateway should support configurable routing policies and strategies so applications remain provider-agnostic.

An optional AI assistant may later be added to help developers create routing policies, explain routing decisions or suggest policy improvements, but the core gateway must remain deterministic and fully functional without any LLM.

---

## Inspiration

Inspired by projects such as LiteLLM and OpenRouter.

The goal is **not** to clone them.

Instead, build a smaller, educational, production-inspired system with emphasis on clean architecture, extensibility and backend engineering.

---

## Constraints

- First major personal project.
- Approximately one month available.
- A polished, resume-ready MVP must be completed within the next **2–3 weeks**.
- If placements begin before the full project is complete, the MVP alone should already be worthy of being on my resume and discussing in interviews.
- Additional time can be used to add more advanced capabilities.
- Prioritise simplicity, code quality and engineering decisions over feature count.

Whenever scope becomes too large, recommend reducing scope instead of adding more features.

---

## Preferred Stack

Backend
- Java
- Spring Boot
- Maven

Infrastructure
- Docker Compose
- Redis
- Prometheus
- Grafana

Benchmarking
- k6

---

## Success Criteria

The finished project should:

- Feel like production-inspired infrastructure software.
- Demonstrate good engineering decisions and trade-offs.
- Support 15–20 minutes of software engineering interview discussion.
- Be realistically completable within one month.
- Have clean documentation and architecture.