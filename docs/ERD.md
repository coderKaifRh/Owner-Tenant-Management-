# PropSphere Entity-Relationship Diagram & Database Reference

This document provides the full structural data architecture for PropSphere, including entity descriptions, relationships, foreign key constraints, indexes, and a Mermaid ER diagram.

---

## 1. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ FLATS : "owns"
    FLATS ||--o{ FLAT_IMAGES : "has galleries"
    USERS ||--o{ LEASE_AGREEMENTS : "leases as tenant"
    FLATS ||--o{ LEASE_AGREEMENTS : "contracted in"
    USERS ||--o{ MAINTENANCE_TICKETS : "files as tenant"
    FLATS ||--o{ MAINTENANCE_TICKETS : "associated with"
    USERS ||--o{ TRANSPORT_BOOKINGS : "books moving service"

    USERS {
        int user_id PK
        string username UK
        string password
        string role "Admin, Owner, Tenant"
        string phone
        string email
        string full_name
        datetime created_at
    }

    FLATS {
        int flat_id PK
        int owner_id FK
        string title
        string location
        double rent
        string currency "USD, GBP, AED, CAD, EUR"
        int size
        string area_unit "sqft, sqm"
        int bedroom
        int washroom
        string status "Available, Rented"
        string approval_status "PENDING_APPROVAL, APPROVED, REJECTED"
        string rejection_reason
        boolean featured
        text description
        datetime created_at
    }

    FLAT_IMAGES {
        int image_id PK
        int flat_id FK
        string image_path
    }

    LEASE_AGREEMENTS {
        int lease_id PK
        int flat_id FK
        int tenant_id FK
        int owner_id FK
        date start_date
        date end_date
        double monthly_rent
        double security_deposit
        string currency
        string status "ACTIVE, TERMINATED, EXPIRED"
        boolean tenant_signed
        boolean owner_signed
        datetime created_at
    }

    MAINTENANCE_TICKETS {
        int ticket_id PK
        int flat_id FK
        int tenant_id FK
        int owner_id FK
        string title
        text description
        string priority "LOW, MEDIUM, HIGH, EMERGENCY"
        string status "OPEN, IN_PROGRESS, RESOLVED"
        datetime created_at
    }

    AGENCY_SETTINGS {
        int id PK
        string agency_name
        string country
        double commission_percentage
        string default_currency
        string currency_symbol
        string area_unit
        string support_email
        double transport_base_small
        double transport_base_medium
        double transport_base_large
        double transport_worker_rate
        double transport_per_km_rate
        double transport_commission_percentage
    }

    SUPPORTED_LOCATIONS {
        int id PK
        string city_name
        string state_or_region
        string country
        boolean active
    }

    TRANSPORT_BOOKINGS {
        int id PK
        int user_id FK
        string customer_name
        string customer_phone
        string customer_email
        string pickup_address
        string destination_address
        date moving_date
        string moving_time_slot
        string truck_size "Small, Medium, Large"
        int workers_count
        double estimated_distance_km
        string currency
        double total_cost
        string status "PENDING, CONFIRMED, ASSIGNED, COMPLETED, CANCELLED"
        string assigned_partner
        text special_instructions
        datetime created_at
    }
```

---

## 2. Table Specifications & Indexes

### `users`
- **Primary Key**: `user_id` (Auto-incrementing integer)
- **Unique Constraint**: `username`
- **Security**: Passwords encrypted with standard BCrypt.
- **Indexes**:
  - `idx_users_username` on `(username)`
  - `idx_users_email` on `(email)`
  - `idx_users_role` on `(role)`

### `flats`
- **Primary Key**: `flat_id` (Auto-incrementing integer)
- **Foreign Key**: `fk_flats_owner` (`owner_id` references `users(user_id)` `ON DELETE RESTRICT`)
- **Indexes**:
  - `idx_flats_owner` on `(owner_id)`
  - `idx_flats_location` on `(location)`
  - `idx_flats_status` on `(status)`
  - `idx_flats_approval` on `(approval_status)`
  - `idx_flats_featured` on `(featured)`
  - `idx_flats_search` on `(status, approval_status, featured, rent)`

### `flat_images`
- **Primary Key**: `image_id` (Auto-incrementing integer)
- **Foreign Key**: `flat_id` references `flats(flat_id)` `ON DELETE CASCADE`
- **Index**: `idx_flat_images_flat` on `(flat_id)`

### `lease_agreements`
- **Primary Key**: `lease_id` (Auto-incrementing integer)
- **Foreign Keys**:
  - `flat_id` references `flats(flat_id)` `ON DELETE RESTRICT`
  - `tenant_id` references `users(user_id)` `ON DELETE RESTRICT`
  - `owner_id` references `users(user_id)` `ON DELETE RESTRICT`
- **Indexes**: `idx_lease_tenant` `(tenant_id)`, `idx_lease_owner` `(owner_id)`, `idx_lease_flat` `(flat_id)`, `idx_lease_status` `(status)`

### `maintenance_tickets`
- **Primary Key**: `ticket_id` (Auto-incrementing integer)
- **Foreign Keys**:
  - `flat_id` references `flats(flat_id)` `ON DELETE RESTRICT`
  - `tenant_id` references `users(user_id)` `ON DELETE RESTRICT`
  - `owner_id` references `users(user_id)` `ON DELETE RESTRICT`
- **Indexes**: `idx_tickets_flat` `(flat_id)`, `idx_tickets_tenant` `(tenant_id)`, `idx_tickets_owner` `(owner_id)`, `idx_tickets_status` `(status)`

### `agency_settings`
- **Primary Key**: `id` (Single-row singleton configuration for global white-label control)

### `supported_locations`
- **Primary Key**: `id` (Auto-incrementing integer)
- **Indexes**: `idx_locations_country` `(country)`, `idx_locations_active` `(active)`

### `transport_bookings`
- **Primary Key**: `id` (Auto-incrementing integer)
- **Foreign Key**: `fk_transport_user` (`user_id` references `users(user_id)` `ON DELETE RESTRICT`)
- **Indexes**: `idx_transport_user` `(user_id)`, `idx_transport_status` `(status)`, `idx_transport_moving_date` `(moving_date)`
