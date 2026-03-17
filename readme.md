# People Manager – Modern Java Fullstack Study Project

## 🎯 Objective

This project is a **modern full-stack learning platform** designed to update and deepen knowledge in the current Java ecosystem and modern web development practices.

The goal is to build a **realistic enterprise-style application** using modern architecture, tools, and development practices widely adopted in the industry.

The system will simulate a **People Management application** with authentication, role-based authorization, integrations, caching, multiple databases, reporting, and containerized infrastructure.

This project is intentionally designed as a **learning roadmap**, evolving in stages from foundational features to advanced architectural patterns.

---

# 🧠 Learning Goals

This project will cover the following modern development topics:

* Modern Java (Java 21)
* Spring Boot ecosystem
* REST API development
* Secure authentication with JWT
* Relational and NoSQL databases
* Caching strategies
* External API integrations (REST and SOAP)
* Frontend development with React
* Reporting and data export
* Docker-based infrastructure
* Automated testing with real databases
* Clean architecture practices

---

# 🏗 System Overview

The application consists of:

* **React Frontend**
* **Spring Boot Backend API**
* **PostgreSQL relational database**
* **MongoDB for logs and auditing**
* **Redis for caching and session-related data**

The backend also demonstrates integration with:

* External **REST services**
* External **SOAP services**

---

# 🧩 High-Level Architecture

```
React Frontend
       │
       ▼
Spring Boot API (Java 21)
       │
 ┌─────┼───────────────┐
 │     │               │
 ▼     ▼               ▼
PostgreSQL          Redis          MongoDB
(Main Data)         (Cache)        (Logs/Audit)
       │
       ▼
External REST APIs
       │
       ▼
External SOAP Services
```

---

# 🧰 Technology Stack

## Backend

* Java 21
* Spring Boot 3
* Spring Security
* Spring Data JPA
* Spring Data MongoDB
* PostgreSQL
* Redis
* MongoDB
* Flyway (database migrations)
* MapStruct (DTO mapping)
* OpenAPI / Swagger
* WebClient (REST integrations)
* SOAP Client
* Maven

---

## Frontend

* React
* Vite
* TypeScript
* React Router
* Axios
* React Query (data caching)
* Material UI or TailwindCSS
* Recharts (dashboard charts)

---

## Infrastructure

* Docker
* Docker Compose
* Testcontainers (integration tests)

---

# 📦 Databases Usage Strategy

## PostgreSQL

Stores the **core relational data**:

* Users
* Roles
* People

Example tables:

```
users
roles
user_roles
people
```

---

## Redis

Used for **high-speed in-memory operations**:

* API caching
* Authentication token blacklist
* Temporary data storage

Example:

```
cache:people:list
jwt:blacklist
```

---

## MongoDB

Used for **non-relational document storage**:

* Audit logs
* System logs
* Activity history

Example document:

```json
{
  "user": "admin",
  "action": "UPDATE_PERSON",
  "entityId": 12,
  "timestamp": "2026-03-16T10:22:11"
}
```

---

# 🔐 Authentication & Authorization

Security will be implemented using **JWT tokens**.

## Roles

```
ROLE_USER
ROLE_ADMIN
```

### Permissions

| Action        | USER | ADMIN |
| ------------- | ---- | ----- |
| View people   | ✔    | ✔     |
| Create people | ✖    | ✔     |
| Edit people   | ✖    | ✔     |
| Delete people | ✖    | ✔     |

---

# 🌐 External Integrations

The backend will demonstrate integration with external services.

## REST Integration

Example usage:

* Address lookup by postal code
* External API consumption

Technologies:

```
Spring WebClient
```

---

## SOAP Integration

Demonstrates legacy system integration.

Technologies:

```
JAX-WS / Spring SOAP Client
```

---

# 📊 Reporting

The system will support several reporting approaches.

### Excel Export

Generated using:

```
Apache POI
```

Example endpoint:

```
GET /api/reports/people/excel
```

---

### PDF Export

Generated using:

```
OpenPDF
```

---

### Dashboard (Frontend)

Displayed using charts:

```
Recharts
```

Example dashboard metrics:

* Total users
* Total people
* Recent activity
* System statistics

---

# 🧱 Backend Project Structure

```
people-api
│
├── controller
├── service
├── repository
├── entity
├── dto
├── mapper
├── security
├── config
├── integration
├── cache
├── audit
├── exception
└── util
```

---

# ⚛ Frontend Project Structure

```
people-ui
│
├── src
│   ├── pages
│   ├── components
│   ├── services
│   ├── hooks
│   ├── auth
│   ├── layouts
│   ├── routes
│   └── utils
```

---

# 🐳 Infrastructure (Docker)

Services that will run using Docker:

```
postgres
redis
mongodb
backend
frontend
```

Example architecture:

```
Docker Network
 │
 ├── postgres
 ├── redis
 ├── mongodb
 ├── people-api
 └── people-ui
```

---

# 🧪 Testing Strategy

The project will include modern testing approaches.

### Unit Tests

```
JUnit
Mockito
```

### Integration Tests

Using:

```
Testcontainers
```

Real containers will be started for:

* PostgreSQL
* MongoDB
* Redis

---

# 📚 Learning Roadmap

## Phase 1 — Foundation

* Spring Boot setup
* PostgreSQL configuration
* Flyway migrations
* CRUD People API

---

## Phase 2 — Security

* Spring Security
* JWT authentication
* Role-based access control

---

## Phase 3 — Frontend

* React project
* Login page
* Navigation layout
* People management screen

---

## Phase 4 — Caching

* Redis integration
* Cache people queries

---

## Phase 5 — NoSQL

* MongoDB integration
* Audit logging

---

## Phase 6 — Integrations

* REST API consumption
* SOAP service integration

---

## Phase 7 — Best Practices

* DTO pattern
* MapStruct
* Global exception handling
* Validation

---

## Phase 8 — Infrastructure

* Docker
* Docker Compose

---

## Phase 9 — Testing

* Integration tests
* Testcontainers

---

## Phase 10 — Observability (Advanced)

* Metrics
* Health checks
* Structured logging

---

# 🚀 Expected Final Outcome

At the end of the project you will have a **modern enterprise-style full stack application** using:

* Java 21
* Spring Boot
* React
* PostgreSQL
* MongoDB
* Redis
* Docker
* Modern security patterns
* External integrations
* Reporting
* Automated testing

This project can serve as:

* A **learning platform**
* A **portfolio project**
* A **professional application template**

---

# 👨‍💻 Author

Learning project focused on **modern Java ecosystem practices and full-stack architecture evolution**.
