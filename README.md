# SentinelRoute: Intelligent Geospatial Tracking Backend

SentinelRoute is a high-performance, distributed geospatial monitoring backend engineered to handle continuous location telemetry streams, compute route anomalies in real-time, and manage active, safety-critical notification loops.

## 🏗️ System Architecture



* **Geospatial Ingestion Layer:** Uses Redis (`GEOSEARCH` and atomic primitives) to cache real-time vehicle coordinates with minimal disk I/O contention.
* **Asynchronous Anomaly Processing:** Leverages RabbitMQ to handle math-heavy route deviation and path checking asynchronously, isolating web execution threads from traffic surges.
* **Persistent Historical Ledger:** Manages user trip audits, geofences, and historical paths via PostgreSQL, utilizing strict UTC timestamp patterns.

## 🚀 Technical Stack
* **Core Backend:** Java 17 LTS, Spring Boot, Hibernate
* **Data & Caching:** Redis 7.2 (Alpine), PostgreSQL 16 (Alpine)
* **Message Broker:** RabbitMQ 3.13 (Management Platform)
* **DevOps & CI/CD:** Docker, Docker Compose, Jenkins

## 🛠️ Infrastructure Startup

To spin up the backing data layers locally, navigate to the `devops/` directory and run:

```bash
docker compose up -d
```

## Verify your services are active:
| Service    | Protocol / Interface       | Local Address                                                           | Credentials                        |
| ---------- | -------------------------- | ----------------------------------------------------------------------- | ---------------------------------- |
| PostgreSQL | Database Engine connection | [localhost:5433](http://localhost:5433?utm_source=chatgpt.com)          | sentinel_admin / sentinel_password |
| Redis      | In-Memory Spatial Store    | [localhost:6380](http://localhost:6380?utm_source=chatgpt.com)          | None (Default Alpine Dev Config)   |
| RabbitMQ   | Management UI Dashboard    | [http://localhost:15672](http://localhost:15672?utm_source=chatgpt.com) | sentinel_guest / sentinel_guest    |
