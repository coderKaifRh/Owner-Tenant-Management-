# Changelog

All notable changes to the **PropSphere** project will be documented in this file.

## [Unreleased]

### Audit Follow-up
- Require production bootstrap admin passwords to be at least 12 characters, use at least three character types, and reject common values, placeholders, and the admin username.
- Correct setup and architecture documentation to match the Spring Boot 4 / Spring Security 7 stack, MySQL 8.4, and Flyway-owned schema creation.
- Correct the API reference for root login, form login parameters, and CSRF-protected POST logout.
- Allow the container to bind to managed hosting platforms' assigned `PORT` while retaining the local and Compose `SERVER_PORT` setting.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.0.6] - 2026-12-11

### Secrets Hygiene, Dockerfile Early Validation & Shared PasswordPolicy
- **Removed Demo Passwords from `README.md`:** Kept the live demo URL while keeping demo credentials out-of-band (never committed in docs).
- **Clarified `.env.example` Scope:** Documented that `DB_HOST` applies to non-Docker runs (`docker-compose` uses `db`) and `useSSL=false` in `DB_JDBC_PARAMS` applies only to bundled in-network/local databases.
- **Hardened `Project/Dockerfile`:** Added early `maven-lockfile:validate` right after `dependency:go-offline` and simplified `HEALTHCHECK` to `${SERVER_PORT:-8081}`.
- **Shared `PasswordPolicy` Component:** Extracted `com.tak.web.service.PasswordPolicy` to centralize password strength and placeholder guards across `AdminBootstrapConfig`, `UserService.register`, and `UserService.changePassword`.
- **Compact Dependency Lockfile:** Regenerated `Project/lockfile.json` (`lockfileVersion=2`, `reduced=true`, `includeMavenPlugins=false`) for faster builds and cleaner repository footprint.

## [1.0.5] - 2026-12-03

### Database Access Hardening, Single-Source Migrations & N+1 Elimination
- **Single-Source Schema Ownership (Zero Drift)**:
  - Removed the duplicate `./database/schema.sql` initdb mount from `docker-compose.yml` so Flyway (`classpath:db/migration`) exclusively owns database creation and upgrades from an empty MySQL 8.4 database (`database/schema.sql` retained as a documented reference snapshot aligned with V1–V2).
- **Flyway V2 Migration (`V2__add_fk_indexes_and_constraints.sql`)**:
  - Added missing explicit foreign key index `idx_tickets_flat` on `maintenance_tickets(flat_id)` alongside query indexes (`idx_flats_search`, `idx_lease_status`, `idx_transport_moving_date`).
  - Changed `flats(owner_id)` and `transport_bookings(user_id)` foreign keys to explicit `ON DELETE RESTRICT` constraints so only `flat_images(flat_id)` retains `ON DELETE CASCADE`.
- **N+1 Prevention (`@EntityGraph`) & SQL-Level Pagination**:
  - Added lazy `@ManyToOne User owner` mapping and `FetchType.LAZY` `images` association in `Flat`, paired with `@EntityGraph(attributePaths = {"images", "owner"})` batch hydration and scalar-ID pagination across `FlatRepository`, `FlatService`, `TenantController`, `OwnerController`, and `AdminController`.
- **IDOR-Safe Repository & Service Scoping**:
  - Switched non-admin lookups/mutations in `FlatService`, `LeaseService`, `MaintenanceService`, and `TransportService` to directly execute owner/participant-scoped repository queries (`findByFlatIdAndOwnerId`, `deleteByFlatIdAndOwnerId`, `findByLeaseIdAndTenantId`, `findByLeaseIdAndOwnerId`, `findByTicketIdAndOwnerId`, `findByIdAndUserId`, `existsByFlatIdAndTenantIdAndStatusIgnoreCase`), flushing DB deletes before removing local image files.

## [1.0.4] - 2026-12-03

### Zero-CVE Upgrade & Deep Security Hardening
- **Spring Boot 4.2.0 Upgrade (0 Known CVEs Verified via OSV.dev)**:
  - Upgraded `spring-boot-starter-parent` to **`4.2.0`** (`Spring Framework 7.1.0`, `Spring Security 7.2.0`, `Tomcat 11.0.27`, `Jackson 3.1.8 / 2.21.8`, `Log4j 2.26.1`, `Hibernate 7.4.15.Final`, `Flyway 12.11.0`).
  - Replaced legacy `flyway-core` with `spring-boot-starter-flyway` and updated `DaoAuthenticationProvider` constructor wiring in `SecurityConfig`.
  - Regenerated `Project/lockfile.json` (`maven-lockfile` `5.19.1`) and validated all transitive dependencies against `api.osv.dev`.
- **Upload, Validation & Integrity Hardening**:
  - Added binary magic-byte header verification (`JPG`/`JPEG`, `PNG`, `WebP`) inside `FileStorageService` to block extension/MIME spoofing.
  - Added strict enum/status whitelisting in `MaintenanceService` (`OPEN`, `IN_PROGRESS`, `RESOLVED`; priority `LOW`–`EMERGENCY`) and `TransportService` (`PENDING`–`CANCELLED`).
  - Removed unused legacy `findByUsernameAndPasswordAndRole` query method from `UserRepository`.
  - Added `DataIntegrityViolationException` (`409 Conflict`) handling in `GlobalExceptionHandler` to match `ON DELETE RESTRICT` foreign keys gracefully.
  - Added automated security/upload unit tests (`AdminBootstrapConfigTest`, `FileStorageServiceTest`) alongside existing service suites.

## [1.0.3] - 2026-12-01

### Platform Upgrades, Migrations & Hardening
- **Framework & LTS Stack Upgrades**:
  - Upgraded `spring-boot-starter-parent` from `3.4.13` to **`3.5.16`** (Spring Security `6.5`, latest Spring Framework and embedded Tomcat security patches).
  - Upgraded container base images from `eclipse-temurin:21.0.6_7` to **`eclipse-temurin:21.0.13_9-jdk-jammy` / `jre-jammy`** and MySQL from `8.0.41` to **`mysql:8.4.13` LTS**.
  - Bound `io.github.chains-project:maven-lockfile` `validate` goal directly to the Maven `verify` lifecycle phase and regenerated `Project/lockfile.json`.
- **Database Migrations & Validation**:
  - Added Flyway (`flyway-core` & `flyway-mysql`) with `Project/src/main/resources/db/migration/V1__init_schema.sql` aligned 1:1 with `database/schema.sql` and JPA entities under `hibernate.ddl-auto=validate`.
- **Configuration, Localization & Container Ops**:
  - Added `messages.properties` and injected `MessageSource` in `AuthController` for externalized, localizable authentication/validation messages.
  - Externalized `DB_JDBC_PARAMS` and added fail-fast `${VAR:?set in .env}` checks in `docker-compose.yml` for required secrets (`MYSQL_ROOT_PASSWORD`, `DB_PASSWORD`, `DEFAULT_ADMIN_PASSWORD`).
  - Added tunable `JAVA_OPTS` via shell-form `ENTRYPOINT` in `Project/Dockerfile` and copied `lockfile.json` into the builder stage.
  - Replaced deprecated `AntPathRequestMatcher` with native request matcher in `SecurityConfig` and synchronized `AGENTS.md` (Bootstrap 5.3.3 stack & layout tree).

## [1.0.2] - 2026-12-01

### Security, Dependencies & Architecture Refinement
- **Dependency & CVE Remediation**:
  - Upgraded `spring-boot-starter-parent` from `3.4.3` to **`3.4.13`** (incorporating Spring Framework `6.2.15`, Spring Security `6.4.13`, and Tomcat `10.1` security patches).
  - Enforced `dependencyConvergence` via `maven-enforcer-plugin` `3.5.0` and committed cryptographic dependency lockfile `Project/lockfile.json` (`maven-lockfile` `5.19.1`) locking 212 transitive dependencies.
  - Added Subresource Integrity (`sha384-...`) `integrity` and `crossorigin="anonymous"` attributes to all Bootstrap 5.3.3 and Bootstrap Icons 1.11.3 CDN assets; removed unverified external Google Fonts CDN references.
- **Service Layer & Thin Controller Refactoring**:
  - Created `LeaseService`, `MaintenanceService`, and `AdminBootstrapService`; moved business logic and record ownership checks (`findByFlatIdAndOwnerId`, `findByLeaseIdAndTenantId`, `findByLeaseIdAndOwnerId`, `findByTicketIdAndOwnerId`, `findByIdAndUserId`) out of controllers into services.
  - Externalized platform settings into `PropSphereProperties` (`@ConfigurationProperties`) and removed all literal fallback database passwords from `application.properties` (enabled `spring.config.import=optional:file:.env[.properties]`).
- **UI & Build Hygiene**:
  - Extracted shared design tokens and auth/error styles to `static/css/propsphere.css` and shared Thymeleaf fragments (`templates/fragments/layout.html`).
  - Pinned deterministic `<finalName>propsphere-app</finalName>` in `pom.xml` and updated `Project/Dockerfile` `COPY` and dynamic `SERVER_PORT` `HEALTHCHECK`.
  - Removed host database port exposure from `docker-compose.yml` so MySQL remains strictly isolated on `propsphere-net`.
  - Fixed relative links in `README.md`, consolidated `.env.example` to a single canonical root file, and expanded JUnit 5 coverage (`UserServiceTest`, `FlatServiceTest`, `LeaseAndMaintenanceServiceTest`, `TransportServiceTest`).

## [1.0.1] - 2026-12-01

### Security & Hardening
- **Access Control & Privilege Escalation Mitigation**:
  - Implemented strict role whitelisting in `UserService.register`: self-signup is strictly restricted to `Tenant` or `Owner`. Registration requests for `Admin` are actively rejected with an exception.
  - Removed client-supplied role parameter validation during login: authenticated role is now derived strictly from the database.
  - Implemented session fixation protection: session ID rotation via `request.changeSessionId()` on successful authentication.
  - Sanitized HTTP session storage: removed raw password hash columns from session attributes.
  - Secured logout flow: configured Spring Security logout with session invalidation, cookie clearing, and CSRF protection.
- **Credential & Secret Decoupling**:
  - Extracted SuperAdmin bootstrap from controllers into a dedicated `AdminBootstrapConfig` runner reading from `DEFAULT_ADMIN_*` environment variables.
  - Added `mustChangePassword` flag on user entity to enforce password rotation when default credentials are used.
  - Removed all hardcoded database credentials from `docker-compose.yml`, interpolating strictly from untracked `.env` files via `${MYSQL_ROOT_PASSWORD}` and `${DB_PASSWORD}`.
  - Cleaned all hardcoded credential hint pills from `login.html`.
- **Database & Integrity Rules**:
  - Replaced blanket `CASCADE` rules on financial agreements (`lease_agreements`) and `maintenance_tickets` with `ON DELETE RESTRICT` to protect audit trails and legal data integrity.
  - Pinned production `hibernate.ddl-auto` setting to `validate` in production compose profiles, designating `database/schema.sql` as the single source of truth.
  - Removed demo seed data from production container initialization paths (`seed.sql` designated for optional local staging only).
- **Build Reproducibility & Container Hardening**:
  - Pinned Docker base images: `eclipse-temurin:21.0.6_7-jdk-jammy`, `eclipse-temurin:21.0.6_7-jre-jammy`, and `mysql:8.0.41`.
  - Added curl installation in Dockerfile runtime stage to ensure container healthcheck probes succeed reliably.
  - Added `.dockerignore` to prevent uploading build artifacts, source caches, or sensitive `.env` files to the Docker daemon.
  - Added Maven Enforcer plugin (`maven-enforcer-plugin` 3.5.0) in `pom.xml` enforcing JDK 21+ and banning duplicate POM dependencies.
  - Guarded application browser auto-launch against headless server/container execution via `GraphicsEnvironment.isHeadless()`.
- **Live Demo Route Optimization**:
  - Configured root route `GET /` to return HTTP 200 OK directly rendering the login portal without 302 redirects.

## [1.0.0] - 2026-12-01

### Added
- **Core SaaS Architecture**: Initial commercial release of PropSphere Global PropTech SaaS platform.
- **Enterprise Spring Security 6 Integration**:
  - Role-based authorization for `ADMIN`, `OWNER`, and `TENANT`.
  - BCrypt password encryption with automatic upgrade for legacy credentials.
  - Multi-attribute authentication supporting username or email lookup.
  - SuperAdmin auto-bootstrap on initial launch (`admin` / `admin`).
- **Property Owner Portal**:
  - Property listing management (Available vs Rented toggling, deletion).
  - Multi-image photo gallery upload with local/container file storage service.
  - Property moderation queue status tracking (`PENDING_APPROVAL`, `APPROVED`, `REJECTED`).
  - Maintenance ticket review and status resolution workflow.
- **Tenant Experience**:
  - Instant property search with location, maximum rent budget, and minimum area filters.
  - Advance and security deposit estimation calculator.
  - High-resolution photo galleries with responsive image carousels.
  - Digital lease agreement generation with instant electronic signing.
  - Maintenance ticket submission with priority levels (`LOW`, `MEDIUM`, `HIGH`, `EMERGENCY`).
- **SuperAdmin Command Center**:
  - Platform analytics: total registered users, listings, gross rental volume, and commission earnings.
  - 1-click international country preset engine (US, UK, UAE, Canada, Australia, Germany, Saudi Arabia, Singapore, India, Bangladesh).
  - White-label agency settings customizer (Agency name, currency, symbol, area unit, support email).
  - Regional location directory management (add, toggle active, delete cities).
  - Listing moderation interface with approval, rejection feedback, and featured badges.
  - User governance with role management and account deletion.
- **Commercial Relocation Moving Engine**:
  - Dynamic moving fare calculation algorithm based on vehicle size, helpers, and transit distance.
  - End-to-end relocation booking portal with unique tracking reference generation.
  - Admin fleet dispatch management with status updating and logistics partner assignment.
- **Internationalization & Validation**:
  - Google `libphonenumber` integration for E.164 worldwide phone number validation.
  - Multi-currency service supporting USD, GBP, EUR, AED, CAD, AUD, SAR, BDT, and INR.
  - Dual area measurement metrics (`sqft` and `sqm`).
- **DevOps & Packaging**:
  - Production multi-stage Docker build with Eclipse Temurin JDK 21 and lightweight JRE runtime.
  - Pre-configured `docker-compose.yml` orchestrating MySQL 8 and web application with health checks.
  - Clean standalone database DDL (`database/schema.sql`) and rich demo seed data (`database/seed.sql`).
  - Comprehensive documentation suite: `README.md`, `HowToSetup.md`, `AGENTS.md`, `CHANGELOG.md`, `LICENSE-NOTE.md`, `docs/API.md`, and `docs/ERD.md`.
