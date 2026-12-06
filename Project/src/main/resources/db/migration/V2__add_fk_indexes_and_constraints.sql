-- ========================================================
-- PropSphere - Flyway Migration (V2)
-- 1. Ensures explicit indexes on every FK & search column
-- 2. Enforces ON DELETE RESTRICT on property/booking FKs
--    (only flat_images retains ON DELETE CASCADE)
-- ========================================================

-- 1. Add missing explicit FK index idx_tickets_flat on maintenance_tickets(flat_id)
SET @idx_tickets_flat_exists := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'maintenance_tickets'
      AND INDEX_NAME = 'idx_tickets_flat'
);
SET @sql_idx_tickets_flat := IF(@idx_tickets_flat_exists = 0,
    'CREATE INDEX idx_tickets_flat ON maintenance_tickets (flat_id)',
    'SELECT 1');
PREPARE stmt_idx_tickets_flat FROM @sql_idx_tickets_flat;
EXECUTE stmt_idx_tickets_flat;
DEALLOCATE PREPARE stmt_idx_tickets_flat;

-- 2. Add composite search & filtering indexes
SET @idx_flats_search_exists := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'flats'
      AND INDEX_NAME = 'idx_flats_search'
);
SET @sql_idx_flats_search := IF(@idx_flats_search_exists = 0,
    'CREATE INDEX idx_flats_search ON flats (status, approval_status, featured, rent)',
    'SELECT 1');
PREPARE stmt_idx_flats_search FROM @sql_idx_flats_search;
EXECUTE stmt_idx_flats_search;
DEALLOCATE PREPARE stmt_idx_flats_search;

SET @idx_lease_status_exists := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'lease_agreements'
      AND INDEX_NAME = 'idx_lease_status'
);
SET @sql_idx_lease_status := IF(@idx_lease_status_exists = 0,
    'CREATE INDEX idx_lease_status ON lease_agreements (status)',
    'SELECT 1');
PREPARE stmt_idx_lease_status FROM @sql_idx_lease_status;
EXECUTE stmt_idx_lease_status;
DEALLOCATE PREPARE stmt_idx_lease_status;

SET @idx_transport_date_exists := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'transport_bookings'
      AND INDEX_NAME = 'idx_transport_moving_date'
);
SET @sql_idx_transport_date := IF(@idx_transport_date_exists = 0,
    'CREATE INDEX idx_transport_moving_date ON transport_bookings (moving_date)',
    'SELECT 1');
PREPARE stmt_idx_transport_date FROM @sql_idx_transport_date;
EXECUTE stmt_idx_transport_date;
DEALLOCATE PREPARE stmt_idx_transport_date;

-- 3. Replace flats.owner_id FK (was ON DELETE CASCADE) with ON DELETE RESTRICT
SET @fk_flats_owner := (
    SELECT kcu.CONSTRAINT_NAME
    FROM information_schema.KEY_COLUMN_USAGE kcu
    WHERE kcu.TABLE_SCHEMA = DATABASE()
      AND kcu.TABLE_NAME = 'flats'
      AND kcu.COLUMN_NAME = 'owner_id'
      AND kcu.REFERENCED_TABLE_NAME = 'users'
    LIMIT 1
);
SET @sql_drop_fk_flats_owner := IF(@fk_flats_owner IS NOT NULL,
    CONCAT('ALTER TABLE flats DROP FOREIGN KEY `', @fk_flats_owner, '`'),
    'SELECT 1');
PREPARE stmt_drop_fk_flats_owner FROM @sql_drop_fk_flats_owner;
EXECUTE stmt_drop_fk_flats_owner;
DEALLOCATE PREPARE stmt_drop_fk_flats_owner;

ALTER TABLE flats
    ADD CONSTRAINT fk_flats_owner FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE RESTRICT;

-- 4. Replace transport_bookings.user_id FK (was ON DELETE SET NULL) with ON DELETE RESTRICT
SET @fk_transport_user := (
    SELECT kcu.CONSTRAINT_NAME
    FROM information_schema.KEY_COLUMN_USAGE kcu
    WHERE kcu.TABLE_SCHEMA = DATABASE()
      AND kcu.TABLE_NAME = 'transport_bookings'
      AND kcu.COLUMN_NAME = 'user_id'
      AND kcu.REFERENCED_TABLE_NAME = 'users'
    LIMIT 1
);
SET @sql_drop_fk_transport_user := IF(@fk_transport_user IS NOT NULL,
    CONCAT('ALTER TABLE transport_bookings DROP FOREIGN KEY `', @fk_transport_user, '`'),
    'SELECT 1');
PREPARE stmt_drop_fk_transport_user FROM @sql_drop_fk_transport_user;
EXECUTE stmt_drop_fk_transport_user;
DEALLOCATE PREPARE stmt_drop_fk_transport_user;

ALTER TABLE transport_bookings
    ADD CONSTRAINT fk_transport_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT;
