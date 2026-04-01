# Apex Core Banking Engine 🏦

### High-Performance, Distributed Financial Ledger
A robust, enterprise-grade banking backend built with a "Security-First" mindset, mimicking the standards of Canada's Big Five financial institutions.

---

## 🚀 Tech Stack
- **Language:** Java 25 (Preview Features enabled)
- **Framework:** Spring Boot 4.0.5
- **Database:** PostgreSQL (with ACID compliance)
- **Security:** Spring Security, JWT, Argon2 Password Hashing
- **DevOps:** Docker, Docker Compose, GitHub Actions (CI/CD)
- **Testing:** JUnit 5, Mockito, Postman

## 🏗 Architecture Features
- **Clean Architecture:** Strict separation of Concerns (Controller -> Service -> Repository -> Entity).
- **Auditability:** Automated JPA Auditing for every transaction and user change.
- **Optimistic Locking:** Prevention of "Lost Updates" and race conditions using `@Version`.
- **Global Scale:** Multi-currency support (CAD/USD/EUR) using high-precision `BigDecimal` arithmetic.

## 📈 Project Status
- [x] Project Initialization & Skeleton
- [ ] Domain Modeling (In Progress)
- [ ] Security & JWT Authentication
- [ ] Core Transaction Engine (Pending/Success Logic)
- [ ] Multi-Currency Conversion Service
- [ ] Dockerization & Deployment

## 🛠 Setup & Installation
(To be updated)
