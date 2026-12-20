# AGENTS.md - Developer & AI Assistant Guide for PropSphere

This document provides architectural standards, conventions, folder maps, and development workflows for AI coding assistants (Google Antigravity, Claude, Copilot) and human developers extending or maintaining the **PropSphere** codebase.

---

## 1. System Architecture & Tech Stack

PropSphere is a monolithic Spring Boot 4 enterprise application utilizing a clean Model-View-Controller (MVC) architecture with layered separation of concerns:

- **Language & Runtime**: Java 21 LTS (Eclipse Temurin)
- **Framework**: Spring Boot 4.2.0
- **Security & RBAC**: Spring Security 7.2 with BCrypt password hashing & session fixation protection
- **ORM & Data Access**: Spring Data JPA with Hibernate Core 7.4 & Flyway Migrations
- **Database Engine**: MySQL 8.4 LTS / MariaDB 10.5+ (InnoDB, UTF-8 MB4)
- **View Layer**: Thymeleaf 3.1 with HTML5, CSS3, Bootstrap 5.3.3 (CDN with SRI hashes), Bootstrap Icons 1.11.3, and Vanilla JavaScript
- **Phone Validation**: Google `libphonenumber` 8.13.52 (E.164 compliance)
- **Build System**: Apache Maven 3.9 (Maven Wrapper included)
- **Containerization**: Multi-stage Docker & Docker Compose v2

---

## 2. Directory & Package Structure

```
tak-web/
├── .env.example                       # Canonical global environment variable template
├── docker-compose.yml                 # Multi-container orchestration (App + MySQL 8.4 LTS)
├── README.md                          # Product presentation & marketplace overview
├── HowToSetup.md                      # Deployment guide (Docker, VPS, Local)
├── AGENTS.md                          # This architecture and guidelines file
├── CHANGELOG.md                       # Version history starting from 1.0.0
├── LICENSE-NOTE.md                    # Commercial software licensing terms
├── database/
│   ├── schema.sql                     # Documented SQL reference snapshot (Flyway owns schema)
│   └── seed.sql                       # Optional local/staging demo dataset
├── docs/
│   ├── API.md                         # Detailed route & endpoint reference
│   └── ERD.md                         # Mermaid ER diagram & database specifications
└── Project/                           # Application source root
    ├── pom.xml                        # Pinned Maven dependencies, Enforcer & Lockfile validation
    ├── lockfile.json                  # Cryptographic dependency lockfile (maven-lockfile)
    ├── Dockerfile                     # Pinned Eclipse Temurin 21.0.13 LTS container build spec
    ├── mvnw / mvnw.cmd                # Zero-install Maven wrapper
    ├── uploads/                       # Persistent user media storage
    └── src/
        ├── main/
        │   ├── java/com/tak/web/
        │   │   ├── TakWebApplication.java         # Application entry point & headless-guarded launch
        │   │   ├── config/
        │   │   │   ├── AdminBootstrapConfig.java  # Prod password guard & bootstrap runner
        │   │   │   ├── PropSphereProperties.java  # @ConfigurationProperties environment bindings
        │   │   │   ├── SecurityConfig.java        # Spring Security 7 filter chain, CSRF & RBAC
        │   │   │   └── WebConfig.java             # Static resource handler for /uploads/**
        │   │   ├── controller/
        │   │   │   ├── AdminController.java       # Thin admin governance routes (@PreAuthorize)
        │   │   │   ├── AuthController.java        # Signup, root login view, password rotation
        │   │   │   ├── GlobalExceptionHandler.java# Centralized 400/403/404/405/500 error mapping
        │   │   │   ├── LeaseController.java       # Thin lease preview & signing endpoints
        │   │   │   ├── MaintenanceController.java # Thin maintenance ticket endpoints
        │   │   │   ├── OwnerController.java       # Thin landlord property management routes
        │   │   │   ├── TenantController.java      # Property search, filtering, deposit calculator
        │   │   │   └── TransportController.java   # Thin relocation fare & booking endpoints
        │   │   ├── model/
        │   │   │   ├── AgencySettings.java        # White-label branding & commission singleton
        │   │   │   ├── Flat.java                  # Property entity (currency, specs, moderation)
        │   │   │   ├── FlatImage.java             # High-res photo gallery paths
        │   │   │   ├── LeaseAgreement.java        # Binding digital contracts & deposits
        │   │   │   ├── MaintenanceTicket.java     # Repair tickets & priority states
        │   │   │   ├── SupportedLocation.java     # Regional city & state directory
        │   │   │   ├── TransportBooking.java      # Moving logistics orders & fleet partners
        │   │   │   └── User.java                  # User accounts, roles, and contacts
        │   │   ├── repository/                    # Spring Data JPA Repository interfaces
        │   │   │   ├── AgencySettingsRepository.java
        │   │   │   ├── FlatRepository.java
        │   │   │   ├── LeaseAgreementRepository.java
        │   │   │   ├── MaintenanceTicketRepository.java
        │   │   │   ├── SupportedLocationRepository.java
        │   │   │   ├── TransportBookingRepository.java
        │   │   │   └── UserRepository.java
        │   │   └── service/                       # Business logic & ownership validation services
        │   │       ├── AdminBootstrapService.java # SuperAdmin seeding logic
        │   │       ├── AgencySettingsService.java # Settings singleton caching & updates
        │   │       ├── CurrencyService.java       # Multi-currency formatting & symbols
        │   │       ├── FileStorageService.java    # Sanitized media uploads & mime verification
        │   │       ├── FlatService.java           # Property ownership checks & CRUD operations
        │   │       ├── LeaseService.java          # Lease participant scoping & digital signing
        │   │       ├── LocationService.java       # Country presets & active location queries
        │   │       ├── LoginAttemptService.java   # Brute-force & login throttling protection
        │   │       ├── MaintenanceService.java    # Ticket ownership & status transitions
        │   │       ├── PasswordPolicy.java        # Shared password strength & placeholder rules
        │   │       ├── PhoneValidatorService.java # Google libphonenumber E.164 parsing
        │   │       ├── TransportService.java      # Relocation fare pricing & booking ownership
        │   │       └── UserService.java           # BCrypt auth, registration & role whitelist
        │   └── resources/
        │       ├── application.properties         # Externalized config (no hardcoded passwords)
        │       ├── messages.properties            # Localized user-facing auth/validation strings
        │       ├── db/migration/
        │       │   ├── V1__init_schema.sql                # Flyway V1 initial schema migration
        │       │   └── V2__add_fk_indexes_and_constraints.sql # Flyway V2 FK indexes & ON DELETE RESTRICT
        │       ├── static/css/propsphere.css      # Shared design tokens & UI styles
        │       └── templates/                     # Thymeleaf HTML views
        │           ├── fragments/layout.html      # Shared SRI head, scripts & POST logout fragments
        │           ├── admin-dashboard.html       # SuperAdmin management command center
        │           ├── change-password.html       # Mandatory first-login password rotation
        │           ├── error.html                 # User-friendly error & recovery page
        │           ├── lease-agreement.html       # Legal digital lease signing preview
        │           ├── login.html                 # High-converting branded sign-in portal
        │           ├── owner-dashboard.html       # Landlord property management dashboard
        │           ├── results.html               # Filtered search results with galleries
        │           ├── signup.html                # Multi-role customer registration portal
        │           ├── tenant-search.html         # Tenant home, active leases & quick search
        │           └── transport.html             # Relocation logistics hub & booking form
        └── test/                                  # JUnit 5 service & security test suite
```

---

## 3. Security & Coding Conventions

### Authentication & Authorization
1. **Role Checking**: Never rely solely on UI-level hiding. Every mutating controller endpoint (`@PostMapping`, `@PutMapping`, `@DeleteMapping`) MUST explicitly verify user permissions:
   - SuperAdmin endpoints: Verify `user.isAdmin()` AND enforce `@PreAuthorize` or `.requestMatchers("/admin/**").hasRole("ADMIN")`.
   - Owner endpoints: Check `flat.getOwnerId().equals(user.getUserId()) || user.isAdmin()`.
   - Tenant endpoints: Verify user ownership of active lease before filing maintenance tickets.
2. **Password Security**: Never store raw passwords. Always encode using `PasswordEncoder` (`BCryptPasswordEncoder`).
3. **Spring Security Authentication & CSRF**: Authentication (`POST /login`) and logout (`POST /logout`) are managed natively by Spring Security's `DaoAuthenticationProvider` and `LogoutFilter` with CSRF protection enabled, session fixation rotation (`changeSessionId`), and login attempt throttling (`LoginAttemptService`).

### Validation & Defensive Programming
1. **Phone Numbers**: Always validate phone numbers via `PhoneValidatorService` before persisting. Store in standardized E.164 format.
2. **File Uploads**: All photo uploads must be sanitized via `FileStorageService`. Restrict file extensions to approved image MIME types (`.jpg`, `.jpeg`, `.png`, `.webp`).
3. **Numeric Bounds**: Always validate positive integers/doubles for rent, size, bedroom, and washroom inputs to prevent negative numerical attacks.

### Template & View Guidelines
1. **No External CDN Dependencies for Core Logic**: Styles and scripts should be bundled or run with graceful fallbacks.
2. **Currency & Unit Consistency**: Always use `CurrencyService` to format prices (`currencyService.format(amount, currencyCode)`). Never hardcode currency symbols in templates.
3. **Responsive Design**: Use the existing Bootstrap grid and responsive utilities; keep complex data tables horizontally scrollable on small screens.

---

## 4. Development & Build Commands

All build commands should be executed from within the `Project/` folder using the included Maven wrapper:

### Compile Source Files
```bash
cd Project
./mvnw clean compile
```

### Run Unit & Integration Tests
```bash
cd Project
./mvnw test
```

### Run Local Development Server
```bash
cd Project
./mvnw spring-boot:run
```

### Package Production JAR
```bash
cd Project
./mvnw clean package -DskipTests
```

### Build & Run via Docker Compose (From Repository Root)
```bash
docker-compose up -d --build
```

---

## 5. Adding New Features (Agent Checklist)

When implementing a new feature in PropSphere:
1. **Model**: Create JPA entity in `com.tak.web.model` with proper JPA annotations and relationships. Update `database/schema.sql` and `database/seed.sql` accordingly.
2. **Repository**: Create corresponding Spring Data JPA repository interface in `com.tak.web.repository`.
3. **Service**: Implement business logic and validations in `com.tak.web.service`.
4. **Security**: Update `SecurityConfig.java` if new route prefixes are introduced.
5. **Controller**: Add endpoints in `com.tak.web.controller` with role checks on all mutating methods.
6. **Thymeleaf Template**: Design view in `src/main/resources/templates` matching PropSphere design tokens.
7. **Documentation**: Update `docs/API.md`, `docs/ERD.md`, and `CHANGELOG.md`.
