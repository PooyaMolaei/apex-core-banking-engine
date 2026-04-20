# Enterprise Core Banking Ledger API

A high-performance, containerized RESTful API simulating a core banking ledger. This engine processes secure, transactional money movements while maintaining strict ACID compliance, cryptographic security, and paginated historical records.

## 🏗️ Tech Stack
* **Language:** Java 21 LTS
* **Framework:** Spring Boot 3.2+
* **Database:** PostgreSQL (Production) / H2 (Testing)
* **Security:** Spring Security, stateless JWT (JSON Web Tokens), BCrypt Hashing
* **Infrastructure:** Docker, Docker Compose
* **CI/CD:** GitHub Actions

## 🧠 Architectural Decisions (The "Why")

As a software engineer bridging the gap between scalable systems and clean architecture, I made several design choices:

1. **Multi-Stage Docker Builds over Native Packaging:** Rather than running the application locally on bare metal, the API and database are fully containerized using `docker-compose`. I utilized a multi-stage `Dockerfile` (separating the Maven build environment from the JRE runtime) to keep the final production image lightweight and secure.
2. **Stateless JWT over Session Cookies:** To ensure the API is fully scalable and ready for a Microservices environment, I bypassed traditional Spring Session cookies. I implemented a custom `JwtAuthenticationFilter` to validate cryptographically signed tokens, allowing the server to remain completely stateless.
3. **Java Records for DTOs:** To prevent mass-assignment vulnerabilities and ensure immutability at the controller layer, all data entering the application is mapped to Java Records. This reduces boilerplate and enforces strict data integrity before hitting the business logic.
4. **Custom JPQL & Pagination:** Financial ledgers grow exponentially. Instead of pulling full entity lists into JVM memory, I implemented Spring Data Pagination alongside explicit `LEFT JOIN` JPQL queries to ensure the database only returns exactly what the client needs, avoiding Hibernate N+1 query traps.
5. **Separation of Test & Production Data Contexts:** The application intelligently switches database contexts. Production uses a persistent PostgreSQL container, while the automated CI/CD test suite spins up a temporary, in-memory H2 database to execute isolated, fast unit tests without requiring external database provisioning.

## 🗺️ Roadmap & Future Architecture (In Progress)

This engine is actively being scaled to simulate a modern, globally distributed banking environment. Upcoming architectural upgrades include:

* **[In Progress] Cloud Infrastructure:** Migrating the Dockerized containers from local environments to a fully managed cloud provider (AWS/GCP) using managed PostgreSQL databases.
* **[In Progress] OAuth2 Social Identity:** Transitioning from standalone JWT authentication to an OAuth2/OIDC delegated authorization flow (Google/GitHub integration).
* **[Planned] Spring AI Intelligence Layer:** Integrating LLMs via Spring AI to act as an asynchronous Fraud Detection service, analyzing transaction vectors for suspicious activity.
* **[Planned] Microservice Decomposition:** Breaking the monolith into dedicated `IdentityService`, `LedgerService`, and `NotificationService` components communicating via Apache Kafka.

## 🚀 Getting Started

### Prerequisites
* Docker and Docker Compose installed on your machine.

### Installation & Execution
1. Clone the repository:
   ```bash
   git clone https://github.com/PooyaMolaei/apex-core-banking-engine.git
   cd apex-core-banking-engine