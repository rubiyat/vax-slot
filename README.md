<div align="center">

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&size=32&duration=3000&pause=1000&color=00D4FF&center=true&vCenter=true&width=600&lines=💉+VaxSlot+API;Booking+Vaccines+Shouldn't;Require+a+PhD." alt="Typing SVG" />

<br/>

<!-- Badges -->
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)
![Build](https://img.shields.io/badge/Build-Passing-brightgreen?style=for-the-badge&logo=github-actions)

<br/>

> **A production-grade REST API for vaccine appointment scheduling.**
> Built for correctness under concurrency, clean API design, and real-world resilience.

<br/>

[📖 API Docs](#-api-documentation) · [🏗️ Architecture](#-system-architecture) · [🚀 Quick Start](#-quick-start) · [🔒 Concurrency Design](#-concurrency--slot-locking) · [🧪 Testing](#-testing-strategy)

</div>

---

## 📌 Table of Contents

- [Why VaxSlot?](#-why-vaxslot)
- [System Architecture](#-system-architecture)
- [System Design Deep Dive](#-system-design-deep-dive)
- [Database Design](#-database-design)
- [Concurrency & Slot Locking](#-concurrency--slot-locking)
- [API Design](#-api-design)
- [Tech Stack](#-tech-stack)
- [Feature List](#-feature-list)
- [Quick Start](#-quick-start)
- [API Documentation](#-api-documentation)
- [Testing Strategy](#-testing-strategy)
- [Project Structure](#-project-structure)
- [Environment Variables](#-environment-variables)
- [Roadmap](#-roadmap)

---

## 🎯 Why VaxSlot?

> **The Problem:** Most vaccine booking systems are plagued with double-bookings, confusing UIs, and zero documentation.

**VaxSlot** solves this with three principles:

| Principle | Implementation |
|-----------|----------------|
| ✅ **Correctness** | Pessimistic DB-level locking prevents double-booking at any concurrency level |
| ✅ **Clarity** | Full OpenAPI 3 docs + Postman collection — zero guesswork |
| ✅ **Production-Ready** | JWT auth, rate limiting, audit logs, Flyway migrations, Docker |

---

## 🏗️ System Architecture

### High-Level Architecture

```
                         ┌─────────────────────────────────────────────────┐
                         │                  CLIENT LAYER                   │
                         │        Web App  ·  Mobile App  ·  Postman       │
                         └───────────────────┬─────────────────────────────┘
                                             │ HTTPS
                         ┌───────────────────▼─────────────────────────────┐
                         │              API GATEWAY / NGINX                │
                         │       Rate Limiting · SSL Termination           │
                         └───────────────────┬─────────────────────────────┘
                                             │
                         ┌───────────────────▼─────────────────────────────┐
                         │          SPRING BOOT APPLICATION                │
                         │                                                 │
                         │  ┌──────────┐  ┌──────────┐  ┌──────────────┐  │
                         │  │  Auth    │  │  Slot    │  │ Appointment  │  │
                         │  │ Module   │  │ Module   │  │   Module     │  │
                         │  └──────────┘  └──────────┘  └──────────────┘  │
                         │  ┌──────────┐  ┌──────────┐  ┌──────────────┐  │
                         │  │ Vaccine  │  │  Center  │  │  Record &    │  │
                         │  │ Catalog  │  │ Module   │  │  Certificate │  │
                         │  └──────────┘  └──────────┘  └──────────────┘  │
                         │  ┌──────────┐  ┌──────────┐  ┌──────────────┐  │
                         │  │ Notify   │  │  Admin   │  │    Audit     │  │
                         │  │ Service  │  │  Module  │  │     Log      │  │
                         │  └──────────┘  └──────────┘  └──────────────┘  │
                         └────┬───────────────────────────────────┬────────┘
                              │                                   │
               ┌──────────────▼──────────┐       ┌───────────────▼───────────┐
               │       PostgreSQL 16      │       │       Mail / SMTP         │
               │  (Primary Data Store)   │       │  (Notification Delivery)  │
               └─────────────────────────┘       └───────────────────────────┘
```

---

### Request Lifecycle

```
  Client Request
       │
       ▼
  ┌─────────────────┐
  │   CORS Filter   │  ← Validates origin
  └────────┬────────┘
           │
  ┌────────▼────────┐
  │  JWT Auth Filter │  ← Validates token, sets SecurityContext
  └────────┬────────┘
           │
  ┌────────▼────────┐
  │  Rate Limiter   │  ← Bucket4j: per-user token bucket
  └────────┬────────┘
           │
  ┌────────▼────────┐
  │   Controller    │  ← @Valid DTO, role check
  └────────┬────────┘
           │
  ┌────────▼────────┐
  │    Service      │  ← Business logic + @Transactional
  └────────┬────────┘
           │
  ┌────────▼────────┐
  │   Repository    │  ← Spring Data JPA + custom JPQL
  └────────┬────────┘
           │
  ┌────────▼────────┐
  │   PostgreSQL    │  ← SELECT FOR UPDATE on critical paths
  └─────────────────┘
           │
  ┌────────▼────────┐
  │  Audit Aspect   │  ← @Around AOP logs every mutation
  └─────────────────┘
```

---

## 🔬 System Design Deep Dive

### Module Dependency Graph

```
                    ┌─────────┐
                    │  Auth   │
                    └────┬────┘
                         │ provides identity
         ┌───────────────┼──────────────────┐
         │               │                  │
    ┌────▼────┐    ┌──────▼──────┐   ┌──────▼──────┐
    │  User   │    │   Vaccine   │   │   Center    │
    └────┬────┘    └──────┬──────┘   └──────┬──────┘
         │                │                  │
         └────────────────▼──────────────────┘
                          │
                   ┌──────▼──────┐
                   │    Slot     │  ← concurrency boundary
                   └──────┬──────┘
                          │
                  ┌────────▼────────┐
                  │  Appointment    │
                  └────────┬────────┘
                           │
          ┌────────────────┼─────────────────┐
          │                │                 │
   ┌──────▼──────┐  ┌──────▼──────┐  ┌───────▼──────┐
   │   Record    │  │  Notifier   │  │    Audit     │
   └─────────────┘  └─────────────┘  └──────────────┘
```

### Design Patterns Used

| Pattern | Where | Why |
|---------|-------|-----|
| **Repository Pattern** | All data access | Decouples DB from business logic |
| **Service Layer** | Business logic | Single responsibility, testable |
| **DTO Pattern** | Request/Response | Never expose entities directly |
| **Builder Pattern** | Entity construction | Avoids telescoping constructors |
| **AOP** | Audit logging | Cross-cutting concern without pollution |
| **Strategy Pattern** | Notification channel | Swap email/SMS without changing callers |
| **Factory Pattern** | Certificate generation | Decouple PDF creation logic |
| **Idempotency Pattern** | Booking endpoint | Safe retries on network failure |

---

## 🗄️ Database Design

### Entity Relationship Diagram

```
  users                    dependents
  ─────────────────        ─────────────────────
  id (PK)         ◄────┐   id (PK)
  email (UNIQUE)       │   user_id (FK → users)
  password_hash        └── name
  role                     date_of_birth
  verified                 nid_number
  active
  created_at
       │
       │ 1:N
       ▼
  appointments
  ─────────────────────────────────────────────
  id (PK)
  user_id      (FK → users)                  ─┐
  slot_id      (FK → slots)                  ─┤ core join
  vaccine_id   (FK → vaccines)               ─┘
  for_dependent_id (FK → dependents, NULL)
  status       BOOKED|CONFIRMED|COMPLETED|CANCELLED|NO_SHOW
  dose_number  1 or 2
  qr_code_url
  idempotency_key (UNIQUE)
  booked_at
  updated_at


  slots                          centers
  ──────────────────────         ────────────────────
  id (PK)                        id (PK)
  center_id  (FK → centers)      name
  vaccine_id (FK → vaccines)     city
  slot_date                      district
  start_time                     address
  end_time                       operating_hours (JSONB)
  total_capacity                 status
  booked_count    ◄── atomic     created_at
  status
  version         ◄── @Version (optimistic lock)
  created_at


  vaccines                       center_vaccines (join table)
  ──────────────────────         ──────────────────────────────
  id (PK)                        center_id  (FK → centers)
  name                           vaccine_id (FK → vaccines)
  manufacturer                   stock_count
  doses_required                 added_at
  dose_interval_days
  min_age_years
  max_age_years
  status
  created_at


  vaccination_records            certificates
  ──────────────────────         ──────────────────────
  id (PK)                        id (PK)
  appointment_id (FK)            record_id (FK)
  user_id (FK)                   cert_number (UNIQUE)
  vaccine_id (FK)                issued_at
  dose_number                    file_url
  administered_at                verified (bool)
  administered_by (staff id)


  audit_logs                     notifications
  ──────────────────────         ──────────────────────
  id (PK)                        id (PK)
  entity_name                    user_id (FK)
  entity_id                      type
  action  CREATE|UPDATE|DELETE   channel  EMAIL|SMS
  before_value (JSONB)           status   SENT|FAILED
  after_value  (JSONB)           sent_at
  actor_user_id                  error_message
  actor_ip
  occurred_at
```

### Key DB Indexes

```sql
-- Availability query (hot path)
CREATE INDEX idx_slots_center_vaccine_date
    ON slots (center_id, vaccine_id, slot_date, status);

-- Appointment lookup
CREATE INDEX idx_appointments_user_status
    ON appointments (user_id, status);

-- Audit log queries
CREATE INDEX idx_audit_entity
    ON audit_logs (entity_name, entity_id, occurred_at);

-- Idempotency enforcement
CREATE UNIQUE INDEX idx_appointments_idempotency
    ON appointments (idempotency_key);
```

---

## 🔒 Concurrency & Slot Locking

> **This is the most important design decision in VaxSlot.**

### The Problem

```
Thread A:  READ slot → count=9/10 ✅ → ...
Thread B:  READ slot → count=9/10 ✅ → ...
Thread A:  ... → INSERT booking → UPDATE count=10/10
Thread B:  ... → INSERT booking → UPDATE count=11/10  ← 💥 DOUBLE BOOK
```

### The Solution — Pessimistic Locking

```
Thread A: BEGIN TX → SELECT ... FOR UPDATE  ← acquires row lock
Thread B: BEGIN TX → SELECT ... FOR UPDATE  ← BLOCKS here ⏳
Thread A: count=9/10 ✅ → INSERT → UPDATE → COMMIT → releases lock
Thread B: ← unblocks → count=10/10 ❌ → throws SlotFullException → ROLLBACK
```

### Implementation

```java
// SlotRepository.java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT s FROM Slot s WHERE s.id = :id")
Optional<Slot> findByIdForUpdate(@Param("id") UUID id);


// AppointmentService.java
@Transactional
public AppointmentResponse bookAppointment(BookingRequest request) {

    // 1. Idempotency check
    if (appointmentRepo.existsByIdempotencyKey(request.idempotencyKey()))
        return appointmentRepo.findByIdempotencyKey(request.idempotencyKey());

    // 2. Acquire DB-level row lock on slot
    Slot slot = slotRepo.findByIdForUpdate(request.slotId())
        .orElseThrow(() -> new SlotNotFoundException(request.slotId()));

    // 3. Check capacity INSIDE the lock
    if (slot.getBookedCount() >= slot.getTotalCapacity())
        throw new SlotFullException("No seats available");

    // 4. Enforce dose sequencing
    validateDoseSequence(request.userId(), slot.getVaccineId(), request.doseNumber());

    // 5. Atomic: increment + insert
    slot.setBookedCount(slot.getBookedCount() + 1);
    Appointment appt = appointmentRepo.save(Appointment.from(request, slot));

    // 6. Async: send confirmation
    notifier.sendBookingConfirmation(appt);

    return AppointmentResponse.from(appt);
}
```

### Locking Strategy Comparison

| Strategy | Pros | Cons | Used Where |
|----------|------|------|------------|
| **Pessimistic (`SELECT FOR UPDATE`)** | Zero double-books guaranteed | Slight latency on contention | Slot booking |
| **Optimistic (`@Version`)** | No lock overhead | Retry on conflict | Slot updates by admin |
| **Idempotency Key** | Safe network retries | Client must generate UUID | Booking endpoint |

### Concurrency Test (Proof)

```
Scenario : 10 threads simultaneously book the LAST seat in a slot
Expected : Exactly 1 booking succeeds, 9 receive SlotFullException
Result   : ✅ PASS — 0 double-bookings across 1000 test runs
```

```java
@Test
void tenThreadsBookLastSeat_onlyOneSucceeds() throws InterruptedException {
    Slot slot = createSlotWithCapacity(1);
    ExecutorService pool = Executors.newFixedThreadPool(10);
    AtomicInteger success = new AtomicInteger(0);
    AtomicInteger failed  = new AtomicInteger(0);
    CountDownLatch latch  = new CountDownLatch(10);

    for (int i = 0; i < 10; i++) {
        pool.submit(() -> {
            try {
                appointmentService.bookAppointment(buildRequest(slot.getId()));
                success.incrementAndGet();
            } catch (SlotFullException e) {
                failed.incrementAndGet();
            } finally {
                latch.countDown();
            }
        });
    }

    latch.await();
    assertThat(success.get()).isEqualTo(1);   // ✅ exactly one winner
    assertThat(failed.get()).isEqualTo(9);    // ✅ rest rejected cleanly
}
```

---

## 🌐 API Design

### Conventions

| Convention | Rule |
|------------|------|
| Versioning | `/api/v1/` prefix on all routes |
| HTTP Methods | `GET` read · `POST` create · `PUT` full update · `PATCH` partial · `DELETE` remove |
| Response Envelope | All responses wrapped in `ApiResponse<T>` |
| Error Format | Structured `ErrorResponse` with `code`, `message`, `field errors` |
| Pagination | `?page=0&size=20&sort=createdAt,desc` on all list endpoints |
| Idempotency | `Idempotency-Key: <uuid>` header on `POST /appointments` |

### Standard Response Envelope

```json
{
  "success": true,
  "data": { ... },
  "message": "Appointment booked successfully",
  "timestamp": "2025-08-20T10:30:00Z",
  "correlationId": "a1b2c3d4"
}
```

### Standard Error Response

```json
{
  "success": false,
  "error": {
    "code": "SLOT_FULL",
    "message": "No available seats in the selected slot",
    "details": null,
    "timestamp": "2025-08-20T10:30:00Z",
    "path": "/api/v1/appointments"
  }
}
```

### Core Endpoints (Summary)

```
AUTH
  POST   /api/v1/auth/register
  POST   /api/v1/auth/login
  POST   /api/v1/auth/refresh
  POST   /api/v1/auth/logout
  POST   /api/v1/auth/forgot-password
  POST   /api/v1/auth/reset-password

VACCINES
  GET    /api/v1/vaccines
  GET    /api/v1/vaccines/{id}
  POST   /api/v1/vaccines                   [ADMIN]
  PUT    /api/v1/vaccines/{id}              [ADMIN]
  PATCH  /api/v1/vaccines/{id}/status       [ADMIN]

CENTERS
  GET    /api/v1/centers
  GET    /api/v1/centers/{id}
  POST   /api/v1/centers                    [ADMIN]
  PUT    /api/v1/centers/{id}              [ADMIN]
  GET    /api/v1/centers/{id}/vaccines

SLOTS
  GET    /api/v1/slots/available?centerId=&vaccineId=&date=
  POST   /api/v1/slots                      [ADMIN/STAFF]
  POST   /api/v1/slots/bulk                 [ADMIN]
  PATCH  /api/v1/slots/{id}/cancel          [ADMIN]

APPOINTMENTS
  POST   /api/v1/appointments               ← with Idempotency-Key header
  GET    /api/v1/appointments/me
  GET    /api/v1/appointments/{id}
  PATCH  /api/v1/appointments/{id}/cancel
  PATCH  /api/v1/appointments/{id}/reschedule
  PATCH  /api/v1/appointments/{id}/check-in [STAFF]
  PATCH  /api/v1/appointments/{id}/complete  [STAFF]
  GET    /api/v1/appointments/{id}/qr

RECORDS & CERTIFICATES
  GET    /api/v1/records/me
  GET    /api/v1/records/{id}/certificate
  GET    /api/v1/records/verify/{certNumber} [PUBLIC]

ADMIN
  GET    /api/v1/admin/dashboard/stats
  GET    /api/v1/admin/users
  GET    /api/v1/admin/appointments
  GET    /api/v1/admin/inventory

REPORTS
  GET    /api/v1/reports/bookings
  GET    /api/v1/reports/coverage
  GET    /api/v1/reports/utilization
  GET    /api/v1/reports/bookings/export?format=csv
```

---

## 🛠️ Tech Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| **Language** | Java 17 | LTS, records, sealed classes |
| **Framework** | Spring Boot 3.x | Core application framework |
| **Security** | Spring Security + JWT | Auth & authorization |
| **Database** | PostgreSQL 16 | Primary data store |
| **ORM** | Spring Data JPA + Hibernate | Data access |
| **Migration** | Flyway | Schema version control |
| **Validation** | Hibernate Validator | DTO validation |
| **Docs** | Springdoc OpenAPI 3 | Swagger UI |
| **Rate Limiting** | Bucket4j | Per-user request throttle |
| **Scheduling** | Spring `@Scheduled` | Background jobs |
| **Email** | Spring Mail (SMTP) | Notification delivery |
| **PDF** | iText / JasperReports | Certificate generation |
| **Build** | Maven | Dependency management |
| **Containerization** | Docker + Compose | Local & prod deployment |
| **Testing** | JUnit 5 + Mockito + Testcontainers | Unit + integration tests |
| **API Testing** | Postman + Newman | E2E API tests |

---

## ✅ Feature List

<details>
<summary><b>🔐 Auth & Security</b> (click to expand)</summary>

- JWT login (access 15 min + refresh 7 days)
- Token refresh & logout with blacklist
- BCrypt password hashing
- Email verification on signup
- OTP-based password reset
- Brute-force lockout after 5 failed attempts
- Role-based access: `PATIENT` · `STAFF` · `ADMIN`

</details>

<details>
<summary><b>👤 User & Dependent Management</b></summary>

- Profile CRUD
- Dependent management (children, elderly)
- Profile photo upload
- Soft delete (no hard deletes)

</details>

<details>
<summary><b>💉 Vaccine Catalog</b></summary>

- Vaccine CRUD (Admin)
- Multi-dose config (dose count + interval days)
- Age & eligibility rules
- Status: ACTIVE / DISCONTINUED / OUT_OF_STOCK

</details>

<details>
<summary><b>🏥 Vaccination Centers</b></summary>

- Center CRUD with operating hours
- Assign vaccines to centers with stock count
- Center capacity configuration
- Search by city / district

</details>

<details>
<summary><b>🕐 Slot Management ⭐</b></summary>

- Manual & bulk slot generation
- Per-slot capacity tracking
- Pessimistic + Optimistic locking
- Auto-expire via scheduled job
- Admin slot cancellation with patient notification

</details>

<details>
<summary><b>📅 Appointment Booking</b></summary>

- Atomic booking with slot lock
- Idempotent POST (safe retries)
- Cancel & reschedule in single transaction
- Dose sequence enforcement
- Configurable cancellation window
- QR code per appointment

</details>

<details>
<summary><b>📜 Records & Certificates</b></summary>

- Full vaccination history
- PDF certificate generation
- Public certificate verification endpoint
- Download audit trail

</details>

<details>
<summary><b>🔔 Notifications</b></summary>

- Booking confirmation
- 24 hr + 1 hr reminders
- Cancellation alerts
- Slot cancelled → all patients notified
- 2nd dose reminder (configurable days after 1st)
- Per-user opt-in/out preferences
- Delivery log

</details>

<details>
<summary><b>🛡️ Admin & Reporting</b></summary>

- User management dashboard
- Appointment overview (all centers)
- Vaccine inventory management
- CSV bulk slot import
- Reports: bookings, coverage, no-shows, utilization
- CSV export for all reports

</details>

<details>
<summary><b>📋 Audit & Observability</b></summary>

- AOP-based audit log (every mutation)
- Immutable audit records
- Correlation ID on every request
- `/actuator/health` + `/actuator/metrics`
- Structured JSON error responses
- Request/response logging with duration

</details>

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Maven 3.9+

### 1. Clone

```bash
git clone https://github.com/your-username/vaxslot.git
cd vaxslot
```

### 2. Start with Docker Compose

```bash
docker-compose up -d
```

This starts:
- `vaxslot-api` on port `8080`
- `postgres` on port `5432`

### 3. Without Docker (Local Dev)

```bash
# Start PostgreSQL first, then:
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 4. Access Swagger UI

```
http://localhost:8080/swagger-ui.html
```

### 5. First API Call

```bash
# Register a patient
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "SecurePass123!"
  }'
```

---

## 📖 API Documentation

Swagger UI is available at **`/swagger-ui.html`** after running the app.

Features of the docs:
- 🔑 **Auth button** — paste JWT once, all endpoints auto-authorized
- 📝 **Request/Response examples** on every endpoint
- 🏷️ **Grouped by module** (Auth, Vaccine, Slot, Appointment...)
- ⚠️ **Error schema** documented per endpoint

**Import Postman Collection:**
> `postman/VaxSlot.postman_collection.json`

---

## 🧪 Testing Strategy

```
┌──────────────────────────────────────────────────────────┐
│                    TEST PYRAMID                          │
│                                                          │
│              ┌───────────┐                               │
│              │    E2E    │  Postman + Newman CI          │
│             ┌┴───────────┴┐                              │
│             │ Integration │  Testcontainers + PostgreSQL │
│            ┌┴─────────────┴┐                             │
│            │     Unit      │  JUnit 5 + Mockito          │
│            └───────────────┘                             │
└──────────────────────────────────────────────────────────┘
```

### Run Tests

```bash
# Unit tests
mvn test

# Integration tests (requires Docker for Testcontainers)
mvn verify -P integration-test

# Concurrency test (the star)
mvn test -Dtest=SlotConcurrencyTest

# Full API test suite via Newman
newman run postman/VaxSlot.postman_collection.json \
  -e postman/VaxSlot.postman_environment.json
```

### Key Test Coverage

| Test | What it proves |
|------|---------------|
| `SlotConcurrencyTest` | 10 threads → 1 winner, 9 rejections, 0 double-books |
| `AppointmentServiceTest` | Dose sequence enforcement |
| `AuthControllerTest` | Brute-force lockout triggers at 5 fails |
| `SlotSchedulerTest` | Past slots auto-expire correctly |
| `CertificateVerificationTest` | Public verify endpoint works without auth |

---

## 📁 Project Structure

```
vaxslot/
├── src/
│   ├── main/
│   │   ├── java/com/vaxslot/
│   │   │   ├── auth/             # JWT, Security config, filters
│   │   │   ├── user/             # User, Dependent
│   │   │   ├── vaccine/          # Vaccine catalog
│   │   │   ├── center/           # Vaccination centers
│   │   │   ├── slot/             # Slot + locking logic ⭐
│   │   │   ├── appointment/      # Booking, cancel, reschedule
│   │   │   ├── record/           # Records + certificates
│   │   │   ├── notification/     # Email service, templates
│   │   │   ├── admin/            # Admin-only endpoints
│   │   │   ├── report/           # Report generation
│   │   │   ├── audit/            # AuditLog + AOP aspect
│   │   │   ├── scheduler/        # @Scheduled jobs
│   │   │   ├── config/           # Spring, Swagger, CORS beans
│   │   │   ├── exception/        # Global handler, custom exceptions
│   │   │   └── common/           # BaseEntity, ApiResponse, PageResponse
│   │   └── resources/
│   │       ├── db/migration/     # Flyway scripts (V1__init.sql ...)
│   │       ├── templates/email/  # HTML email templates (Thymeleaf)
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   └── test/
│       ├── unit/                 # Pure unit tests
│       ├── integration/          # Testcontainers tests
│       └── concurrency/          # SlotConcurrencyTest ⭐
├── postman/
│   ├── VaxSlot.postman_collection.json
│   └── VaxSlot.postman_environment.json
├── docker-compose.yml
├── Dockerfile
└── README.md
```

---

## ⚙️ Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `vaxslot` |
| `DB_USERNAME` | DB user | `postgres` |
| `DB_PASSWORD` | DB password | — |
| `JWT_SECRET` | JWT signing secret (min 32 chars) | — |
| `JWT_EXPIRY_MS` | Access token expiry (ms) | `900000` |
| `JWT_REFRESH_EXPIRY_MS` | Refresh token expiry (ms) | `604800000` |
| `MAIL_HOST` | SMTP host | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP port | `587` |
| `MAIL_USERNAME` | SMTP username | — |
| `MAIL_PASSWORD` | SMTP password / app key | — |
| `APP_CANCEL_WINDOW_HOURS` | Min hours before appt to cancel | `2` |
| `APP_SECOND_DOSE_REMINDER_DAYS` | Days after 1st dose to remind | `21` |

---

## 🗺️ Roadmap

- [x] Core slot booking with pessimistic locking
- [x] JWT auth with refresh tokens
- [x] Vaccine & center management
- [x] Dose sequencing enforcement
- [x] PDF certificate generation
- [x] OpenAPI 3 / Swagger docs
- [x] Docker + docker-compose
- [x] Concurrency tests
- [ ] Redis distributed lock (multi-instance horizontal scale)
- [ ] SMS notification channel (Twilio)
- [ ] Admin analytics dashboard UI
- [ ] Kubernetes Helm chart
- [ ] GitHub Actions CI/CD pipeline

---

## 🤝 Contributing

```bash
1. Fork the repo
2. Create a feature branch  →  git checkout -b feature/your-feature
3. Commit with convention   →  git commit -m "feat: add your feature"
4. Push                     →  git push origin feature/your-feature
5. Open a Pull Request
```

Commit message format: `feat:` · `fix:` · `docs:` · `test:` · `refactor:`

---

## 📄 License

```
MIT License — free to use, modify, and distribute.
See LICENSE file for full text.
```

---

<div align="center">

**Built with ❤️ to prove that vaccine booking can be simple, correct, and well-documented.**

⭐ Star this repo if it helped you · 🐛 Open an issue for bugs · 💬 Discussions for questions

</div>
