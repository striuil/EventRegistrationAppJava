# EventST — Event Management & Registration System

**EventST** is a multi-tier web application built with **Java**, **Spring Boot**, **Spring MVC**, **Spring Security**, **JSP/JSTL**, and **PostgreSQL**. It streamlines how event organizers publish and manage events while giving participants real-time visibility into seat availability, deadline enforcement, and concurrency-safe registration.

---

## Features

### Role-Based Capabilities
* **Visitor (Unauthenticated):**
  * Browse upcoming events and filter by keyword or category.
  * View event details, schedules, and live remaining seat counts.
  * Register a new account or sign in.
* **User (Participant):**
  * One-click event registration with automatic capacity, deadline, and duplicate checks.
  * View confirmed and cancelled registrations in a personal dashboard (`/registrations`).
  * Cancel confirmed registrations to release capacity.
* **Organizer:**
  * Create, edit, and manage owned events (`/organizer/events`, `/events/new`).
  * Soft-cancel (`CANCELLED`) events that already have participants instead of deleting historical records, or hard-delete events with no registrations.
* **Admin:**
  * User and role administration (`/admin/users`) to assign `USER`, `ORGANIZER`, or `ADMIN` roles.

### Enforced Business Rules
* **Capacity & Concurrency Safety (`BR-01`, `NFR-02`):** Uses `@Transactional` boundaries with JPA `PESSIMISTIC_WRITE` locking (`SELECT ... FOR UPDATE`) on event rows during registration to prevent overbooking under simultaneous requests.
* **Duplicate Prevention (`BR-02`):** Prevents a user from holding multiple `CONFIRMED` registrations for the same event via database constraints and service-level validation.
* **Deadline & Start-Time Validation (`BR-03`):** Rejects registrations after `registrationDeadline` or once `startTime` has passed.
* **Non-Destructive Cancellation (`BR-04`):** Events with existing registrations transition to `CANCELLED` rather than being deleted.
* **Ownership & Access Control (`BR-05`, `NFR-04`):** Restricts event edits and cancellations to the owning organizer (or an `ADMIN`) and enforces route-level RBAC and CSRF tokens on all `POST` requests.
* **Schedule & Capacity Integrity (`BR-06`):** Ensures positive capacity (`>= 1`), `endTime > startTime`, and `registrationDeadline <= startTime`.
* **Centralized Error Handling (`NFR-07`):** Maps domain exceptions (`ResourceNotFoundException`, `BusinessRuleException`) and HTTP errors (`400`, `403`, `404`, `500`) to styled JSP error views without exposing stack traces.

---

## Tech Stack

* **Backend:** Java 17+, Spring Boot, Spring MVC, Spring Security, Spring Data JPA (Hibernate)
* **Frontend:** JSP, JSTL (`jakarta.tags.core`), CSS
* **Database:** PostgreSQL
* **Build & Testing:** Maven, JUnit 5, Mockito, Spring MVC Test, `@SpringBootTest` Concurrency Testing

---

## Getting Started

### 1. Prerequisites
* **JDK 17** or newer
* **PostgreSQL 14+** running locally (or via Docker)
* **Maven** (or use the included `./mvnw` wrapper)

### 2. Configure PostgreSQL
Create a database in PostgreSQL:

```sql
CREATE DATABASE eventst_db;
```

Update `src/main/resources/application.properties` (or override via environment variables) with your database credentials:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

### 3. Build and Run the Application

```bash
./mvnw spring-boot:run
```

Once started, open `http://localhost:8080` in your browser.

---

## Key Endpoints

| Method | Path | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/login`, `/register` | Public | User authentication & registration |
| `GET` | `/events` | Public | Browse and filter events by keyword/category |
| `GET` | `/events/{id}` | Public | View event details and remaining seats |
| `POST` | `/events/{id}/register` | `USER`, `ORGANIZER`, `ADMIN` | Register for an open event |
| `GET` | `/registrations` | `USER`, `ORGANIZER`, `ADMIN` | View personal registrations |
| `POST` | `/registrations/{id}/cancel` | `USER`, `ORGANIZER`, `ADMIN` | Cancel a confirmed registration |
| `GET` | `/organizer/events` | `ORGANIZER`, `ADMIN` | Manage owned events |
| `GET`/`POST` | `/events/new`, `/events/{id}/edit` | `ORGANIZER`, `ADMIN` | Create or update an event |
| `POST` | `/events/{id}/delete` | `ORGANIZER`, `ADMIN` | Delete or soft-cancel an event |
| `GET`/`POST` | `/admin/users` | `ADMIN` | View users and update assigned roles |
| `GET` | `/api/events` | Public | Read-only JSON listing of events |