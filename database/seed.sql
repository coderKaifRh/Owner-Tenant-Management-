-- ========================================================
-- PropSphere - Global PropTech & Property SaaS Platform
-- Optional Demo Seed Data Script (Testing & Staging Only)
-- IMPORTANT: DO NOT run this script on a live production database.
-- Demo accounts must be removed or passwords rotated prior to go-live.
-- Compatible with MySQL 8.0+ and MariaDB 10.5+
-- ========================================================

USE propsphere_db;

-- 1. Seed Agency Settings (Monetization & Regional Presets)
DELETE FROM agency_settings;
INSERT INTO agency_settings (
    id, agency_name, country, commission_percentage, 
    default_currency, currency_symbol, area_unit, support_email,
    transport_base_small, transport_base_medium, transport_base_large,
    transport_worker_rate, transport_per_km_rate, transport_commission_percentage
) VALUES (
    1, 'PropSphere Global', 'United States', 5.0,
    'USD', '$', 'sqft', 'support@propsphere.com',
    50.0, 100.0, 180.0,
    25.0, 2.0, 10.0
);

-- 2. Seed Supported Global Locations & Metros
DELETE FROM supported_locations;
INSERT INTO supported_locations (id, city_name, state_or_region, country, active) VALUES
(1, 'New York', 'NY', 'United States', TRUE),
(2, 'Los Angeles', 'CA', 'United States', TRUE),
(3, 'Miami', 'FL', 'United States', TRUE),
(4, 'London', 'Greater London', 'United Kingdom', TRUE),
(5, 'Manchester', 'Greater Manchester', 'United Kingdom', TRUE),
(6, 'Dubai', 'Dubai Marina', 'United Arab Emirates', TRUE),
(7, 'Abu Dhabi', 'Al Reem Island', 'United Arab Emirates', TRUE),
(8, 'Toronto', 'Ontario', 'Canada', TRUE),
(9, 'Vancouver', 'British Columbia', 'Canada', TRUE),
(10, 'Sydney', 'New South Wales', 'Australia', TRUE);

-- 3. Seed Demo Users (Owners & Tenants for local staging/demo ONLY)
-- Note: SuperAdmin is bootstrapped exclusively via AdminBootstrapConfig and .env (never hardcoded here).
-- All seeded demo users MUST be deleted prior to production deployment.
DELETE FROM users WHERE user_id IN (2, 3, 4, 5, 6, 7);
INSERT INTO users (user_id, username, password, role, phone, email, full_name) VALUES
-- Property Owners / Landlords (BCrypt encoded placeholder hashes)
(2, 'john_landlord', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Owner', '+12125550143', 'john@manhattanrealty.com', 'John Henderson'),
(3, 'sarah_properties', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Owner', '+442079460912', 'sarah@londonestates.co.uk', 'Sarah Jenkins'),
(4, 'rashid_invest', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Owner', '+971501234567', 'rashid@dubaiproperties.ae', 'Rashid Al Maktoum'),

-- Tenants
(5, 'alex_renter', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Tenant', '+12025550187', 'alex.renter@example.com', 'Alex Morgan'),
(6, 'elena_tenant', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Tenant', '+442079460888', 'elena.tenant@example.com', 'Elena Rostova'),
(7, 'michael_tenant', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Tenant', '+14165550192', 'michael.t@example.com', 'Michael Chang');

-- 4. Seed Property Listings across Global Markets
DELETE FROM flats;
INSERT INTO flats (
    flat_id, owner_id, title, location, rent, currency, size, area_unit, 
    bedroom, washroom, status, approval_status, rejection_reason, featured, description
) VALUES
-- New York Properties (Owner: John Henderson)
(1, 2, 'Luxury Penthouse with Skyline Views', 'New York', 4800.0, 'USD', 1850, 'sqft', 3, 3, 'Available', 'APPROVED', NULL, TRUE,
'Breathtaking high-floor penthouse located in prime Midtown Manhattan. Floor-to-ceiling panoramic glass windows, designer chef kitchen with Italian marble countertops, private wrap-around terrace, 24/7 white-glove concierge, and state-of-the-art fitness center.'),

(2, 2, 'Modern Industrial Loft with High Ceilings', 'New York', 3200.0, 'USD', 1200, 'sqft', 2, 2, 'Available', 'APPROVED', NULL, TRUE,
'Stylishly restored pre-war warehouse loft in historic DUMBO Brooklyn. Exposes rustic brickwork, 14-foot timber beam ceilings, oversized sun-drenched industrial sash windows, hardwood flooring, and in-unit washer/dryer.'),

(3, 2, 'Central Park View Executive Residence', 'New York', 5500.0, 'USD', 2100, 'sqft', 4, 3, 'Rented', 'APPROVED', NULL, FALSE,
'Direct Central Park unobstructed view residence along Upper West Side. Private elevator access, master suite with spa-grade soaking tub, custom California closets, and private underground valet parking.'),

-- London Properties (Owner: Sarah Jenkins)
(4, 3, 'Victorian Elegance Garden Maisonette', 'London', 3500.0, 'GBP', 1600, 'sqft', 3, 2, 'Available', 'APPROVED', NULL, TRUE,
'Exceptional duplex maisonette located on a serene tree-lined terrace in South Kensington. Features landscaped private south-facing garden, grand period fireplaces, high ornamental cornices, and ultra-modern bespoke kitchen.'),

(5, 3, 'Canary Wharf Waterfront High-Rise Apartment', 'London', 2600.0, 'GBP', 950, 'sqft', 2, 2, 'Available', 'APPROVED', NULL, FALSE,
'Sleek and contemporary dockside apartment moments from Canary Wharf financial center. Private balcony overlooking the Thames, resident wellness spa with hydrotherapy pool, private cinema room, and concierge.'),

-- Dubai Properties (Owner: Rashid Al Maktoum)
(6, 4, 'Ultra-Luxury Marina Tower Skyline Suite', 'Dubai', 12000.0, 'AED', 1450, 'sqft', 2, 2, 'Available', 'APPROVED', NULL, TRUE,
'High-floor luxury residence in Dubai Marina with shimmering marina views. Fully furnished with Italian bespoke decor, smart home automation, infinity rooftop pool, direct marina promenade access, and dedicated parking.'),

(7, 4, 'Palm Jumeirah Signature Waterfront Villa Suite', 'Dubai', 28000.0, 'AED', 3800, 'sqft', 4, 4, 'Available', 'APPROVED', NULL, TRUE,
'Exclusive beachfront haven situated on Palm Jumeirah. Private infinity pool seamlessly meeting the Arabian Gulf, private sandy beach access, marble flooring throughout, maid quarters, and smart security.'),

-- Toronto Property (Owner: John Henderson)
(8, 2, 'Yorkville Boutique Designer Condo', 'Toronto', 2900.0, 'CAD', 850, 'sqft', 1, 1, 'Available', 'APPROVED', NULL, FALSE,
'Sophisticated luxury condo in Toronto upscale Yorkville district. Open-concept living space, European integrated appliances, quartz waterfall island, private balcony, and walking distance to designer boutiques.');

-- 5. Seed Property Gallery Images (High-Resolution Architectural Photos)
DELETE FROM flat_images;
INSERT INTO flat_images (image_id, flat_id, image_path) VALUES
(1, 1, 'https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=1200&q=80'),
(2, 1, 'https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1200&q=80'),
(3, 2, 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1200&q=80'),
(4, 2, 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=1200&q=80'),
(5, 3, 'https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=80'),
(6, 4, 'https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=80'),
(7, 5, 'https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=1200&q=80'),
(8, 6, 'https://images.unsplash.com/photo-1512918728675-ed5a9ecdebfd?auto=format&fit=crop&w=1200&q=80'),
(9, 7, 'https://images.unsplash.com/photo-1613977257363-707ba9348227?auto=format&fit=crop&w=1200&q=80'),
(10, 8, 'https://images.unsplash.com/photo-1502005229762-ee1b2b8ab32f?auto=format&fit=crop&w=1200&q=80');

-- 6. Seed Active Digital Lease Agreements
DELETE FROM lease_agreements;
INSERT INTO lease_agreements (
    lease_id, flat_id, tenant_id, owner_id, 
    start_date, end_date, monthly_rent, security_deposit, 
    currency, status, tenant_signed, owner_signed
) VALUES (
    1, 3, 5, 2,
    CURDATE(), DATE_ADD(CURDATE(), INTERVAL 12 MONTH), 5500.0, 11000.0,
    'USD', 'ACTIVE', TRUE, TRUE
);

-- 7. Seed Maintenance Tickets
DELETE FROM maintenance_tickets;
INSERT INTO maintenance_tickets (
    ticket_id, flat_id, tenant_id, owner_id, 
    title, description, priority, status, created_at
) VALUES 
(1, 3, 5, 2, 'Air Filtration & HVAC Seasonal Check', 'Requesting regular filter replacement and thermostat recalibration for the upcoming season.', 'LOW', 'OPEN', NOW()),
(2, 3, 5, 2, 'Dishwasher Door Latch Adjustment', 'Master kitchen dishwasher door sensor occasionally needs a firm push to start the wash cycle.', 'MEDIUM', 'IN_PROGRESS', DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 8. Seed Transport & Relocation Moving Bookings
DELETE FROM transport_bookings;
INSERT INTO transport_bookings (
    id, user_id, customer_name, customer_phone, customer_email,
    pickup_address, destination_address, moving_date, moving_time_slot,
    truck_size, workers_count, estimated_distance_km, currency, total_cost,
    status, assigned_partner, special_instructions
) VALUES
(1, 5, 'Alex Morgan', '+12025550187', 'alex.renter@example.com',
 '450 West 42nd St, Apt 18B, New York, NY', 'Central Park West, New York, NY',
 DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'Morning (8:00 AM - 12:00 PM)',
 'Medium', 2, 8.5, 'USD', 167.0, 'CONFIRMED', 'MetroRelocate Express Fleet #4',
 'Elevator booking confirmed at origin between 8 AM and 10 AM. Fragile artwork requires blanket packing.'),

(2, 6, 'Elena Rostova', '+442079460888', 'elena.tenant@example.com',
 '12 Bishopsgate, London, UK', 'Canary Wharf High-Rise, London, UK',
 DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'Afternoon (1:00 PM - 5:00 PM)',
 'Small', 2, 6.0, 'GBP', 112.0, 'PENDING', NULL,
 'Key handover at reception desk upon arrival.');
