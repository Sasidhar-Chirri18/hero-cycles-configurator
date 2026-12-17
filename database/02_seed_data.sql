-- ============================================================================
-- Hero Cycles - Seed Data
-- Default Credentials (for local testing):
--   Admin:       admin / Admin@123
--   Salesperson: sales1 / Sales@123
--   Salesperson: sales2 / Sales@123
-- Note: Backend startup also ensures valid BCrypt hashes for these accounts.
-- ============================================================================

USE hero_cycles_db;

-- 1. USERS
INSERT INTO users (id, username, email, password_hash, full_name, role, active) VALUES
(1, 'admin', 'admin@herocycles.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5rO7Y9Q7X4x9R5l1nX1f1eJ4k5k7mXe', 'Rajesh Sharma (Pricing Admin)', 'ADMIN', TRUE),
(2, 'sales1', 'priya.verma@herocycles.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5rO7Y9Q7X4x9R5l1nX1f1eJ4k5k7mXe', 'Priya Verma (Senior Sales)', 'SALESPERSON', TRUE),
(3, 'sales2', 'amit.kumar@herocycles.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO5rO7Y9Q7X4x9R5l1nX1f1eJ4k5k7mXe', 'Amit Kumar (Dealer Sales)', 'SALESPERSON', TRUE);

-- 2. COMPONENTS (All 7 Categories + Realistic Compatibility Specs)
INSERT INTO components (id, component_code, name, component_type, description, compatibility_spec, current_price, status) VALUES
-- FRAMES
(1,  'FRM-STL-26', 'Steel Frame',                 'FRAME',     'Heavy-duty TIG-welded high-tensile steel frame for daily & commuter bicycles.', 'DISC_OR_RIM', 2200.00, 'ACTIVE'),
(2,  'FRM-ALU-27', 'Alloy Mountain Frame 27.5"',  'FRAME',     'Lightweight 6061 aluminum alloy MTB frame with internal cable routing.',      'DISC_ONLY',   4250.00, 'ACTIVE'),
(3,  'FRM-CRB-29', 'Carbon Pro Road Frame',       'FRAME',     'Aerodynamic carbon-composite racing frame for high-performance builds.',       'DISC_ONLY',   9800.00, 'ACTIVE'),
(4,  'FRM-CLB-24', 'Classic City Step-Through',   'FRAME',     'Ergonomic step-through steel frame built for comfortable urban rides.',       'RIM_ONLY',    1950.00, 'INACTIVE'),

-- GEAR SETS
(5,  'GER-021-SH', '21-Speed Gear',               'GEAR_SET',  'Precision 3x7 Shimano-compatible drivetrain with rapid-fire shifters.',        'UNIVERSAL',   1700.00, 'ACTIVE'),
(6,  'GER-007-SH', '7-Speed Tourney Gear Set',    'GEAR_SET',  'Reliable 7-speed rear derailleur kit ideal for city and hybrid cycles.',      'UNIVERSAL',   1150.00, 'ACTIVE'),
(7,  'GER-001-SS', 'Single-Speed Drivetrain',     'GEAR_SET',  'Low-maintenance heavy-duty single-speed freewheel and chain assembly.',       'UNIVERSAL',    650.00, 'ACTIVE'),
(8,  'GER-027-PR', '27-Speed Deore Pro Set',      'GEAR_SET',  'High-torque 3x9 mountain drivetrain with hollowtech crankset.',              'UNIVERSAL',   3450.00, 'ACTIVE'),

-- TYRES
(9,  'TYR-PRM-26', 'Premium Tyre',                'TYRES',     'Puncture-resistant nylon compound all-terrain commuter tyre pair.',            'UNIVERSAL',    230.00, 'ACTIVE'),
(10, 'TYR-MTB-27', 'Knobby MTB Grip Tyre Pair',   'TYRES',     'Deep-tread off-road mountain bike tyres with reinforced sidewalls.',           'UNIVERSAL',    890.00, 'ACTIVE'),
(11, 'TYR-SLK-29', 'Road Slick Kevlar Tyre Pair', 'TYRES',     'Low rolling-resistance Kevlar-belted road racing tyres.',                    'UNIVERSAL',   1450.00, 'ACTIVE'),

-- BRAKES
(12, 'BRK-DSC-01', 'Disc Brake',                  'BRAKES',    'Dual mechanical 160mm stainless steel rotor disc brake assembly.',            'DISC',         550.00, 'ACTIVE'),
(13, 'BRK-HYD-02', 'Hydraulic Disc Brake Pro',    'BRAKES',    'Mineral-oil hydraulic disc brakes with precision modulation.',                 'DISC',        1650.00, 'ACTIVE'),
(14, 'BRK-VBR-01', 'Alloy V-Brake Set',           'BRAKES',    'Lightweight linear-pull alloy rim brake calipers with dual-compound pads.',    'RIM',          380.00, 'ACTIVE'),

-- HANDLEBARS
(15, 'HND-RIS-01', 'Ergonomic Riser Handlebar',   'HANDLEBAR', '640mm alloy riser bar with anti-slip rubberized grips.',                      'UNIVERSAL',    490.00, 'ACTIVE'),
(16, 'HND-DRP-02', 'Aero Drop Handlebar',         'HANDLEBAR', '420mm compact alloy drop bar with cushioned EVA handlebar tape.',            'UNIVERSAL',    920.00, 'ACTIVE'),

-- SEATS
(17, 'SAT-COM-01', 'Gel Comfort Saddle',          'SEAT',      'Dual-density memory gel saddle with shock-absorbing elastomer springs.',       'UNIVERSAL',    420.00, 'ACTIVE'),
(18, 'SAT-RAC-02', 'Pro Racing Narrow Saddle',    'SEAT',      'Ventilated ergonomic racing saddle with chromoly rails.',                    'UNIVERSAL',    780.00, 'ACTIVE'),

-- ACCESSORIES
(19, 'ACC-LED-01', 'USB Rechargeable LED Light',  'ACCESSORY', '350-lumen front headlight + rear safety strobe with IPX5 waterproofing.',      'UNIVERSAL',    350.00, 'ACTIVE'),
(20, 'ACC-MUD-01', 'Full-Coverage Mudguard Set',  'ACCESSORY', 'Shatterproof polycarbonate front and rear mudguards with stay rods.',          'UNIVERSAL',    280.00, 'ACTIVE'),
(21, 'ACC-LCK-01', 'Heavy-Duty Braided Cable Lock','ACCESSORY','12mm coiled steel cable lock with dust cover and 2 laser-cut keys.',          'UNIVERSAL',    310.00, 'ACTIVE');

-- 3. PRICE HISTORY (Includes historical closed entries + current active entries)
INSERT INTO price_history (component_id, price, effective_from, effective_to, changed_by, change_reason) VALUES
-- Component 1: Steel Frame (Historical ₹2,000 -> Current ₹2,200)
(1, 2000.00, '2026-01-01 09:00:00', '2026-06-01 09:00:00', 1, 'Initial Q1 2026 catalog pricing'),
(1, 2200.00, '2026-06-01 09:00:00', NULL,                  1, 'Raw steel tube supplier adjustment'),

-- Component 2: Alloy Mountain Frame (Historical ₹4,000 -> Current ₹4,250)
(2, 4000.00, '2026-01-01 09:00:00', '2026-07-15 10:30:00', 1, 'Initial Q1 2026 catalog pricing'),
(2, 4250.00, '2026-07-15 10:30:00', NULL,                  1, 'Mid-year aluminum alloy revision'),

(3,  9800.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(4,  1950.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),

-- Component 5: 21-Speed Gear (Historical ₹1,550 -> Current ₹1,700)
(5, 1550.00, '2026-01-01 09:00:00', '2026-05-10 14:00:00', 1, 'Initial Q1 2026 catalog pricing'),
(5, 1700.00, '2026-05-10 14:00:00', NULL,                  1, 'Import tariff & cassette cost update'),

(6,  1150.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(7,   650.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(8,  3450.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),

-- Component 9: Premium Tyre (Historical ₹210 -> Current ₹230)
(9,  210.00, '2026-01-01 09:00:00', '2026-04-20 11:00:00', 1, 'Initial Q1 2026 catalog pricing'),
(9,  230.00, '2026-04-20 11:00:00', NULL,                  1, 'Rubber compound cost increase'),

(10,  890.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(11, 1450.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(12,  550.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(13, 1650.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(14,  380.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(15,  490.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(16,  920.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(17,  420.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(18,  780.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(19,  350.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(20,  280.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing'),
(21,  310.00, '2026-01-01 09:00:00', NULL, 1, 'Initial catalog pricing');

-- 4. SAMPLE SAVED BICYCLE CONFIGURATIONS
-- Config 1: Historical build created in Q1 2026 retaining OLD prices (₹2,000 + ₹1,550 + ₹210 + ₹550 = ₹4,310)
INSERT INTO bicycle_configurations (id, config_code, configuration_name, created_by, total_price, notes, created_at) VALUES
(1, 'HC-CFG-2026-0001', 'Hero Ranger Commuter Q1 Edition', 2, 4310.00, 'Historical Q1 quote demonstrating preserved original prices even after June price hike.', '2026-03-15 11:20:00'),
-- Config 2: Current build matching prompt example (₹2,200 + ₹1,700 + ₹230 + ₹550 = ₹4,680)
(2, 'HC-CFG-2026-0002', 'Hero Sprint Urban Disc 21S',      2, 4680.00, 'Standard 21-speed disc brake commuter build.', '2026-08-10 15:45:00'),
-- Config 3: Trail Pro build by sales2 (₹4,250 + ₹3,450 + ₹890 + ₹1,650 + ₹490 + ₹420 + ₹350 = ₹11,500)
(3, 'HC-CFG-2026-0003', 'Hero Octane Trail Master 27.5"',   3, 11500.00, 'Premium alloy MTB build with hydraulic brakes and LED kit.', '2026-09-02 10:15:00');

-- 5. CONFIGURATION ITEMS (Snapshots)
-- Items for Config 1 (Historical prices: 2000 + 1550 + 210 + 550 = 4310)
INSERT INTO configuration_items (configuration_id, component_id, price_history_id, component_name_snapshot, component_type_snapshot, unit_price, quantity, line_total) VALUES
(1, 1,  1,  'Steel Frame',   'FRAME',    2000.00, 1, 2000.00),
(1, 5,  7,  '21-Speed Gear', 'GEAR_SET', 1550.00, 1, 1550.00),
(1, 9,  12, 'Premium Tyre',  'TYRES',     210.00, 1,  210.00),
(1, 12, 16, 'Disc Brake',    'BRAKES',    550.00, 1,  550.00);

-- Items for Config 2 (Current prices: 2200 + 1700 + 230 + 550 = 4680)
INSERT INTO configuration_items (configuration_id, component_id, price_history_id, component_name_snapshot, component_type_snapshot, unit_price, quantity, line_total) VALUES
(2, 1,  2,  'Steel Frame',   'FRAME',    2200.00, 1, 2200.00),
(2, 5,  8,  '21-Speed Gear', 'GEAR_SET', 1700.00, 1, 1700.00),
(2, 9,  13, 'Premium Tyre',  'TYRES',     230.00, 1,  230.00),
(2, 12, 16, 'Disc Brake',    'BRAKES',    550.00, 1,  550.00);

-- Items for Config 3 (4250 + 3450 + 890 + 1650 + 490 + 420 + 350 = 11500)
INSERT INTO configuration_items (configuration_id, component_id, price_history_id, component_name_snapshot, component_type_snapshot, unit_price, quantity, line_total) VALUES
(3, 2,  4,  'Alloy Mountain Frame 27.5"', 'FRAME',     4250.00, 1, 4250.00),
(3, 8,  11, '27-Speed Deore Pro Set',     'GEAR_SET',  3450.00, 1, 3450.00),
(3, 10, 14, 'Knobby MTB Grip Tyre Pair',  'TYRES',      890.00, 1,  890.00),
(3, 13, 17, 'Hydraulic Disc Brake Pro',   'BRAKES',    1650.00, 1, 1650.00),
(3, 15, 19, 'Ergonomic Riser Handlebar',  'HANDLEBAR',  490.00, 1,  490.00),
(3, 17, 21, 'Gel Comfort Saddle',         'SEAT',       420.00, 1,  420.00),
(3, 19, 23, 'USB Rechargeable LED Light', 'ACCESSORY',  350.00, 1,  350.00);
