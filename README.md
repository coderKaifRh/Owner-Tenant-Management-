# 🌐 PropSphere - Global PropTech & Property SaaS Platform

[![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring_Security-7.2-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)](https://www.thymeleaf.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.4_LTS-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)

---

## 🚀 Live Preview

- **Live Published URL:** https://limits-developing-amendments-communities.trycloudflare.com
- **Demo Access:** Public self-registration for **Tenant** and **Property Owner** accounts is enabled directly on `/signup` (reviewer demo credentials are provided out-of-band during submission review and are never stored in documentation).

---

## 📖 Product Overview

**PropSphere** is an enterprise-grade B2B Property Management & Real Estate Marketplace SaaS platform designed for property management firms, rental agencies, real estate brokers, and proptech entrepreneurs worldwide.

The software connects **Property Owners (Landlords)**, **Tenants**, and **Moving & Relocation Fleets** into a single cohesive platform with built-in digital lease contracts, maintenance issue tracking, multi-currency conversions, and an integrated relocation logistics revenue engine.

### Who It Is For
- **Real Estate Agencies & Brokerages** looking to launch their own branded online rental marketplace.
- **PropTech Entrepreneurs & SaaS Startups** seeking a turnkey, scalable software-as-a-service to sell subscriptions or collect commissions in any country.
- **Property Management Companies** managing multi-unit portfolios, tenant leases, and maintenance workflows across multiple cities or countries.

---

## ✨ Core Feature Highlights

### 🛡️ 1. Multi-Role Authentication & Security
- **Strict Role-Based Access Control (RBAC)** powered by **Spring Security 7**.
- Roles: `SuperAdmin`, `Property Owner (Landlord)`, and `Tenant`.
- Mutating endpoints protected with role-specific authorization rules.
- Password encryption using industry-standard **BCrypt**.
- International phone validation with Google's `libphonenumber` library supporting E.164 formats worldwide.

### 👑 2. SuperAdmin Governance & White-Label Monetization
- **Global Financial Dashboard**: Track gross rental volume, platform commission revenue, and moving logistics earnings in real time.
- **1-Click Country Presets**: Instantly localize the platform for any country (United States, United Kingdom, UAE, Canada, Australia, Germany, Saudi Arabia, Singapore, India, Bangladesh, etc.).
- **Dynamic Currency & Area System**: Automatic formatting for `USD ($)`, `GBP (£)`, `EUR (€)`, `AED (AED)`, `CAD (CA$)`, and area units (`sqft` or `sqm`).
- **Listing Moderation Queue**: Review, approve, or reject landlord property listings with customizable rejection reasons.
- **Regional Locations Manager**: Add, activate, or disable supported metropolitan cities and regions.
- **White-Label Customizer**: Update agency name, brand identity, support contact, and commission rates on the fly without restarting the server.

### 🏡 3. Property Owner & Landlord Portal
- **Listing Management**: Add, update, toggle availability (`Available` vs `Rented`), or delete properties.
- **High-Resolution Photo Gallery**: Multi-image upload with local or containerized volume persistence.
- **Maintenance Ticketing Hub**: Receive tenant maintenance requests, review issue priorities (`LOW`, `MEDIUM`, `HIGH`, `EMERGENCY`), and update progress status.
- **Financial Analytics**: View projected monthly rent collections and agency fee breakdowns.

### 🔍 4. Tenant Discovery & Digital Leases
- **Advanced Property Search**: Instant filtering by city location, maximum rent budget, and minimum square footage.
- **Advance & Deposit Estimator**: Automatic calculation of required security deposit (e.g. 2-month rent reserve).
- **Legally Binding Digital Leases**: Preview and execute digital lease agreements with start dates, end dates, terms, and auto-reservation of properties.
- **Maintenance Reporting**: Submit repair tickets with priority ratings directly to landlords and property managers.

### 🚚 5. Relocation Moving & Fleet Logistics Engine
- **In-House Moving Dispatch**: Complete commercial transport booking module creating a secondary revenue stream for the agency.
- **Instant Moving Fare Calculator**: Pricing algorithm based on truck capacity (**Small Pickup**, **Medium Truck**, **Large Covered Van**), helpers count, and transit distance.
- **Booking Management**: Customers receive a unique tracking reference; SuperAdmins dispatch moving fleet partners and update live delivery statuses.

---

## 🔑 Initial Admin & Demo Accounts

* **SuperAdmin Bootstrap**: Initialized on startup via `DEFAULT_ADMIN_USERNAME` and `DEFAULT_ADMIN_PASSWORD` in `.env` (`AdminBootstrapConfig` aborts startup in `prod` if unset or weak, and `/change-password` enforces password rotation on first login).
* **Optional Demo Dataset** ([`database/seed.sql`](database/seed.sql) — *staging/dev only*): Includes sample Owner (`john_landlord`) and Tenant (`alex_renter`) records. **Remove or rotate all demo accounts prior to production go-live.**

---

## 🏗️ Technology Architecture

```
PropSphere Architecture
├── Presentation Layer: Thymeleaf 3.1 (Shared Layout Fragments + Bootstrap 5.3.3 SRI CDN) + CSS3
├── Application Layer: Spring Boot 4.2.0 Web MVC + Spring Security 7.2 (CSRF + Form Login)
├── Persistence Layer: Spring Data JPA + Hibernate Core 7.4 + Flyway 12 Migrations
├── Database: MySQL 8.4 LTS / MariaDB 10.5+ (InnoDB, UTF-8 MB4)
└── Deployment: Multi-stage Docker (Temurin 21.0.13) + Docker Compose + VPS systemd
```

---

## 🚀 Quick Start Guide

### Option A: 1-Command Docker Deployment (Recommended)
```bash
# 1. Copy environment template and configure strong passwords:
cp .env.example .env

# 2. Launch MySQL 8.4 (schema created by Flyway) & PropSphere app:
docker-compose up -d --build

# 3. (Optional, local/staging demo only) Load sample properties & demo data after Flyway has completed:
docker compose exec -T db sh -c 'mysql -u root -p"$MYSQL_ROOT_PASSWORD" propsphere_db' < database/seed.sql

# Open your browser: http://localhost:8081/
```

### Option B: Local Clean Machine Setup
```bash
# 1. Create an empty MySQL database. Flyway applies the schema on application startup:
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS propsphere_db;"

# 2. Copy canonical environment template and configure DB/admin credentials:
cp .env.example .env

# 3. Build, verify tests, and launch from Project/:
cd Project
./mvnw -B clean verify
./mvnw spring-boot:run

# (On Windows PowerShell):
# cd Project
# .\mvnw.cmd -B clean verify
# .\mvnw.cmd spring-boot:run
```

*For comprehensive VPS production deployment, SSL setup, and environment variables guide, refer to [`HowToSetup.md`](HowToSetup.md).*

---

## 📁 Repository Structure

```
tak-web/
├── README.md               # Product overview, features, technology stack
├── HowToSetup.md           # Step-by-step install guide (Docker + VPS + Local)
├── AGENTS.md               # AI coding assistant & developer guidelines
├── CHANGELOG.md            # Semantic version history starting at 1.0.0
├── LICENSE-NOTE.md         # Commercial software licensing terms
├── .env.example            # Canonical environment variables template
├── docker-compose.yml      # Multi-container production deployment (isolated DB network)
├── database/
│   ├── schema.sql          # Clean DDL creating database & 8 tables from scratch
│   └── seed.sql            # Optional dev/demo dataset (never load in prod)
├── docs/
│   ├── API.md              # Complete route and endpoint documentation
│   └── ERD.md              # Database Entity-Relationship diagram & specs
└── Project/                # Full un-obfuscated Java Spring Boot application
    ├── pom.xml             # Pinned Maven dependencies + Enforcer convergence
    ├── lockfile.json       # Cryptographic dependency lockfile (maven-lockfile)
    ├── Dockerfile          # Pinned multi-stage Eclipse Temurin 21.0.13 build
    ├── mvnw / mvnw.cmd     # Zero-install Maven wrapper
    └── src/                # Spring Boot config, controllers, services, repos, templates & CSS
```

---

## 📜 Licensing

This software is distributed under commercial terms. Please review [`LICENSE-NOTE.md`](LICENSE-NOTE.md) for full terms regarding single-domain usage, white-label client deployment, and redistribution rights.
