-- ========================================================
-- PropSphere - Flyway Initial Migration (V1)
-- Aligns 1:1 with database/schema.sql and JPA Entities
-- ========================================================

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    phone VARCHAR(50),
    email VARCHAR(100),
    full_name VARCHAR(150),
    must_change_password BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_username (username),
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS flats (
    flat_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id INT NOT NULL,
    title VARCHAR(255),
    location VARCHAR(150) NOT NULL,
    rent DOUBLE NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    size INT NOT NULL,
    area_unit VARCHAR(10) DEFAULT 'sqft',
    bedroom INT NOT NULL,
    washroom INT NOT NULL,
    status VARCHAR(30) DEFAULT 'Available',
    approval_status VARCHAR(30) DEFAULT 'APPROVED',
    rejection_reason VARCHAR(255),
    featured BOOLEAN DEFAULT FALSE,
    description VARCHAR(1500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_flats_owner (owner_id),
    INDEX idx_flats_location (location),
    INDEX idx_flats_status (status),
    INDEX idx_flats_approval (approval_status),
    INDEX idx_flats_featured (featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS flat_images (
    image_id INT AUTO_INCREMENT PRIMARY KEY,
    flat_id INT NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    FOREIGN KEY (flat_id) REFERENCES flats(flat_id) ON DELETE CASCADE,
    INDEX idx_flat_images_flat (flat_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS lease_agreements (
    lease_id INT AUTO_INCREMENT PRIMARY KEY,
    flat_id INT NOT NULL,
    tenant_id INT NOT NULL,
    owner_id INT NOT NULL,
    start_date DATE,
    end_date DATE,
    monthly_rent DOUBLE NOT NULL,
    security_deposit DOUBLE,
    currency VARCHAR(10) DEFAULT 'USD',
    status VARCHAR(30) DEFAULT 'ACTIVE',
    tenant_signed BOOLEAN DEFAULT TRUE,
    owner_signed BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (flat_id) REFERENCES flats(flat_id) ON DELETE RESTRICT,
    FOREIGN KEY (tenant_id) REFERENCES users(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE RESTRICT,
    INDEX idx_lease_tenant (tenant_id),
    INDEX idx_lease_owner (owner_id),
    INDEX idx_lease_flat (flat_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS maintenance_tickets (
    ticket_id INT AUTO_INCREMENT PRIMARY KEY,
    flat_id INT NOT NULL,
    tenant_id INT NOT NULL,
    owner_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    priority VARCHAR(30) DEFAULT 'MEDIUM',
    status VARCHAR(30) DEFAULT 'OPEN',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (flat_id) REFERENCES flats(flat_id) ON DELETE RESTRICT,
    FOREIGN KEY (tenant_id) REFERENCES users(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE RESTRICT,
    INDEX idx_tickets_tenant (tenant_id),
    INDEX idx_tickets_owner (owner_id),
    INDEX idx_tickets_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS agency_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    agency_name VARCHAR(150) DEFAULT 'PropSphere Global',
    country VARCHAR(100) DEFAULT 'United States',
    commission_percentage DOUBLE DEFAULT 5.0,
    default_currency VARCHAR(10) DEFAULT 'USD',
    currency_symbol VARCHAR(10) DEFAULT '$',
    area_unit VARCHAR(10) DEFAULT 'sqft',
    support_email VARCHAR(100) DEFAULT 'support@propsphere.com',
    transport_base_small DOUBLE DEFAULT 50.0,
    transport_base_medium DOUBLE DEFAULT 100.0,
    transport_base_large DOUBLE DEFAULT 180.0,
    transport_worker_rate DOUBLE DEFAULT 25.0,
    transport_per_km_rate DOUBLE DEFAULT 2.0,
    transport_commission_percentage DOUBLE DEFAULT 10.0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS supported_locations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    city_name VARCHAR(100) NOT NULL,
    state_or_region VARCHAR(100),
    country VARCHAR(100) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    INDEX idx_locations_country (country),
    INDEX idx_locations_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS transport_bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    customer_name VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(50) NOT NULL,
    customer_email VARCHAR(100),
    pickup_address VARCHAR(500) NOT NULL,
    destination_address VARCHAR(500) NOT NULL,
    moving_date DATE NOT NULL,
    moving_time_slot VARCHAR(100) NOT NULL,
    truck_size VARCHAR(50) NOT NULL,
    workers_count INT NOT NULL DEFAULT 2,
    estimated_distance_km DOUBLE DEFAULT 10.0,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    total_cost DOUBLE NOT NULL DEFAULT 0.0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    assigned_partner VARCHAR(150),
    special_instructions VARCHAR(1000),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_transport_user (user_id),
    INDEX idx_transport_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
