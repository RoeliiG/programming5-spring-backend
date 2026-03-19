-- 1. INSERT AGENTS
INSERT INTO agents (name, hire_date, years_experience, rating, agent_type, active, photo_url) VALUES
                                                                                                  ('Sarah Mitchell',  '2018-03-15', 7,  4.8, 'SALES',       TRUE,  'https://randomuser.me/api/portraits/women/44.jpg'),
                                                                                                  ('Michael Chen',    '2015-06-20', 10, 4.9, 'RENTAL',      TRUE,  'https://randomuser.me/api/portraits/men/32.jpg'),
                                                                                                  ('Emma Rodriguez',  '2020-01-10', 5,  4.6, 'SALES',       TRUE,  'https://randomuser.me/api/portraits/women/68.jpg'),
                                                                                                  ('Andu',            '2012-09-05', 13, 4.7, 'COMMERCIAL',  TRUE,  'https://i.imgur.com/TUtoKOP.jpeg'),
                                                                                                  ('Lisa Anderson',   '2019-11-22', 6,  4.5, 'RENTAL',      FALSE, 'https://randomuser.me/api/portraits/women/12.jpg'),
                                                                                                  ('Roeli',           '2010-04-03', 15, 4.4, 'COMMERCIAL',  TRUE,  'https://i.imgur.com/90C1B79.jpeg'),
                                                                                                  ('Hannah Müller',   '2021-07-19', 3,  4.2, 'SALES',       TRUE,  'https://randomuser.me/api/portraits/women/19.jpg'),
                                                                                                  ('Jakub Nowak',     '2016-02-11', 9,  4.1, 'RENTAL',      TRUE,  'https://randomuser.me/api/portraits/men/71.jpg'),
                                                                                                  ('Olivia Brown',    '2017-09-28', 8,  4.9, 'SALES',       TRUE,  'https://randomuser.me/api/portraits/women/5.jpg'),
                                                                                                  ('Tom Janssens',    '2013-12-02', 11, 4.3, 'COMMERCIAL',  FALSE, 'https://randomuser.me/api/portraits/men/4.jpg');

-- 2. INSERT BUYERS
INSERT INTO buyers (name, birth_date, total_purchases, avg_spending, buyer_type, is_subscribed_to_newsletter, profile_pic_url) VALUES
                                                                                                                                   ('John Williams',         '1985-04-12', 2,  350000.0,  'INDIVIDUAL', TRUE,  'https://randomuser.me/api/portraits/men/45.jpg'),
                                                                                                                                   ('TechCorp Industries',   '2010-01-01', 5,  750000.0,  'COMPANY',    FALSE, 'https://logo.clearbit.com/techcrunch.com'),
                                                                                                                                   ('Maria Garcia',          '1978-08-23', 8,  450000.0,  'INVESTOR',   TRUE,  'https://randomuser.me/api/portraits/women/65.jpg'),
                                                                                                                                   ('Robert Johnson',        '1990-11-30', 1,  280000.0,  'INDIVIDUAL', FALSE, 'https://randomuser.me/api/portraits/men/14.jpg'),
                                                                                                                                   ('Investment Group LLC',  '2005-05-15', 12, 920000.0,  'INVESTOR',   TRUE,  'https://logo.clearbit.com/blackrock.com'),
                                                                                                                                   ('GreenFuture BV',        '2012-09-01', 4,  650000.0,  'COMPANY',    TRUE,  'https://logo.clearbit.com/greenpeace.org'),
                                                                                                                                   ('Sophie Dubois',         '1989-02-05', 3,  310000.0,  'INDIVIDUAL', TRUE,  'https://randomuser.me/api/portraits/women/33.jpg'),
                                                                                                                                   ('Global Invest SA',      '2008-06-18', 10, 1100000.0, 'INVESTOR',   TRUE,  'https://logo.clearbit.com/goldmansachs.com'),
                                                                                                                                   ('Ahmed Hassan',          '1982-10-09', 2,  390000.0,  'INDIVIDUAL', FALSE, 'https://randomuser.me/api/portraits/men/29.jpg'),
                                                                                                                                   ('City Offices NV',       '2014-03-21', 6,  800000.0,  'COMPANY',    TRUE,  'https://logo.clearbit.com/wework.com');

-- 3. INSERT STANDARD PROPERTIES
INSERT INTO properties (title, listing_date, price, size_sqm, property_type, available, image_url, property_class) VALUES
                                                                                                                       ('Modern Loft Downtown',         '2024-01-15', 425000.0,  95,  'APARTMENT',  TRUE,  'https://cf.bstatic.com/xdata/images/hotel/max1024x768/296610626.jpg', 'STANDARD'),
                                                                                                                       ('Cozy Suburban House',          '2023-12-05', 380000.0,  150, 'HOUSE',      FALSE, 'https://store24h7.com/wp-content/uploads/2024/02/1200-a46b9c4149d0.jpg', 'STANDARD'),
                                                                                                                       ('Downtown Office Space',        '2024-03-10', 850000.0,  200, 'COMMERCIAL', TRUE,  'https://www.etftrends.com/wp-content/uploads/2020/06/Downtown-Office-Space-Could-Make-a-Pivot-to-the-Suburbs.jpg', 'STANDARD'),
                                                                                                                       ('Penthouse Suite Central',      '2024-01-25', 675000.0,  180, 'APARTMENT',  TRUE,  'https://images.squarespace-cdn.com/content/v1/62f51dbb1409b849ecb45713/1673542757646-8URDVKS4A3FH5BZHI1QR/221219_EJ_CPT_PH_0032_HIGH_RES.jpg', 'STANDARD'),
                                                                                                                       ('Family House with Garden',     '2023-11-18', 520000.0,  210, 'HOUSE',      FALSE, 'https://us.images.westend61.de/0000473286pw/one-family-house-with-garden-RBF001899.jpg', 'STANDARD'),
                                                                                                                       ('Riverside Apartment',          '2023-09-30', 395000.0,  85,  'APARTMENT',  TRUE,  'https://images.pexels.com/photos/279719/pexels-photo-279719.jpeg', 'STANDARD'),
                                                                                                                       ('Industrial Warehouse Complex', '2022-06-12', 950000.0,  900, 'COMMERCIAL', TRUE,  'https://static.wixstatic.com/media/5cabaf_8b705027090642f08946ac3d2812d154~mv2.jpg', 'STANDARD'),
                                                                                                                       ('Country-side Farmhouse',       '2023-04-03', 310000.0,  240, 'HOUSE',      TRUE,  'https://images.pexels.com/photos/259588/pexels-photo-259588.jpeg', 'STANDARD'),
                                                                                                                       ('City Center Retail Space',     '2024-03-03', 780000.0,  160, 'COMMERCIAL', TRUE,  'https://images.pexels.com/photos/264507/pexels-photo-264507.jpeg', 'STANDARD'),
                                                                                                                       ('Seaside Studio Apartment',     '2023-08-17', 260000.0,  55,  'APARTMENT',  TRUE,  'https://images.pexels.com/photos/439391/pexels-photo-439391.jpeg', 'STANDARD');

-- 4. INSERT LUXURY PROPERTIES (With extra columns)
INSERT INTO properties (title, listing_date, price, size_sqm, property_type, available, image_url, property_class,
                        has_pool, has_spa, has_gym, concierge_service, view_type, num_parking_spots) VALUES
                                                                                                         ('Luxury Beachfront Villa',      '2024-02-20', 1250000.0, 320, 'VILLA',      TRUE,  'https://croatianvillas.itravelsoftware.com/fotografije_itravel/4871/41826_636584572872994861_375_260.jpg',
                                                                                                          'LUXURY', TRUE, TRUE, TRUE, TRUE, 'Ocean View', 4),
                                                                                                         ('Mountain View Chalet',         '2022-12-01', 690000.0,  190, 'VILLA',      FALSE, 'https://images.pexels.com/photos/753626/pexels-photo-753626.jpeg',
                                                                                                          'LUXURY', FALSE, TRUE, TRUE, FALSE, 'Mountain View', 3),
                                                                                                         ('Presidential Penthouse Suite', '2024-04-01', 2500000.0, 450, 'PENTHOUSE',  TRUE,  'https://images.pexels.com/photos/1457842/pexels-photo-1457842.jpeg',
                                                                                                          'LUXURY', TRUE, TRUE, TRUE, TRUE, 'City Skyline', 6);

-- 5. LINK AGENTS & PROPERTIES (Dynamic Linking)
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Modern Loft Downtown' AND a.name = 'Sarah Mitchell';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Modern Loft Downtown' AND a.name = 'Hannah Müller';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Luxury Beachfront Villa' AND a.name = 'Michael Chen';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Luxury Beachfront Villa' AND a.name = 'Andu';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Cozy Suburban House' AND a.name = 'Emma Rodriguez';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Downtown Office Space' AND a.name = 'Andu';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Penthouse Suite Central' AND a.name = 'Olivia Brown';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Family House with Garden' AND a.name = 'Lisa Anderson';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Riverside Apartment' AND a.name = 'Sarah Mitchell';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Industrial Warehouse Complex' AND a.name = 'Roeli';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Country-side Farmhouse' AND a.name = 'Jakub Nowak';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'City Center Retail Space' AND a.name = 'Tom Janssens';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Seaside Studio Apartment' AND a.name = 'Hannah Müller';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Mountain View Chalet' AND a.name = 'Roeli';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Presidential Penthouse Suite' AND a.name = 'Olivia Brown';
INSERT INTO property_agent (property_id, agent_id) SELECT p.id, a.id FROM properties p, agents a WHERE p.title = 'Presidential Penthouse Suite' AND a.name = 'Andu';

-- 6. LINK BUYERS & PROPERTIES (Dynamic Linking)
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Modern Loft Downtown' AND b.name = 'John Williams';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Modern Loft Downtown' AND b.name = 'Sophie Dubois';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Luxury Beachfront Villa' AND b.name = 'Maria Garcia';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Luxury Beachfront Villa' AND b.name = 'Global Invest SA';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Cozy Suburban House' AND b.name = 'Robert Johnson';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Downtown Office Space' AND b.name = 'TechCorp Industries';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Penthouse Suite Central' AND b.name = 'Maria Garcia';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Family House with Garden' AND b.name = 'Investment Group LLC';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Riverside Apartment' AND b.name = 'John Williams';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Industrial Warehouse Complex' AND b.name = 'Global Invest SA';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Country-side Farmhouse' AND b.name = 'Ahmed Hassan';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'City Center Retail Space' AND b.name = 'City Offices NV';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Seaside Studio Apartment' AND b.name = 'Sophie Dubois';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Mountain View Chalet' AND b.name = 'Investment Group LLC';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Presidential Penthouse Suite' AND b.name = 'Global Invest SA';
INSERT INTO property_buyer (property_id, buyer_id) SELECT p.id, b.id FROM properties p, buyers b WHERE p.title = 'Presidential Penthouse Suite' AND b.name = 'Investment Group LLC';




-- 7. INSERT APP USERS
-- ADMIN user: no agent or buyer link (pure admin account)
INSERT INTO app_users (username, password, role, agent_id, buyer_id) VALUES
    ('admin', '$2a$12$99qEqV.MX55mbrUapGcBaOe7vRAGqhiAbV4bcTtbFbQko4ic/U9ku', 'ADMIN', NULL, NULL);

-- AGENT users: linked to their Agent row via subquery
INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'sarah.mitchell', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', a.id, NULL
FROM agents a WHERE a.name = 'Sarah Mitchell';

INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'michael.chen', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', a.id, NULL
FROM agents a WHERE a.name = 'Michael Chen';

INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'emma.rodriguez', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', a.id, NULL
FROM agents a WHERE a.name = 'Emma Rodriguez';

INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'andu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', a.id, NULL
FROM agents a WHERE a.name = 'Andu';

INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'roeli', '$2a$12$kgKxKOIob/n.zQXxVatBU.yPinwZF86HFGH9x/UVKrRrCwx/.8yxe', 'AGENT', a.id, NULL
FROM agents a WHERE a.name = 'Roeli';

INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'olivia.brown', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'AGENT', a.id, NULL
FROM agents a WHERE a.name = 'Olivia Brown';

-- BUYER users: linked to their Buyer row via subquery
INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'john.williams', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'BUYER', NULL, b.id
FROM buyers b WHERE b.name = 'John Williams';

INSERT INTO app_users (username, password, role, agent_id, buyer_id)
SELECT 'maria.garcia', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'BUYER', NULL, b.id
FROM buyers b WHERE b.name = 'Maria Garcia';


-- 8. ASSIGN PROPERTY OWNERS (set owner_id to matching agent user, fall back to admin)
UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'sarah.mitchell')
WHERE title = 'Modern Loft Downtown';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'emma.rodriguez')
WHERE title = 'Cozy Suburban House';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'andu')
WHERE title = 'Downtown Office Space';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'olivia.brown')
WHERE title = 'Penthouse Suite Central';

-- Lisa Anderson has no app user — assign to admin
UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'admin')
WHERE title = 'Family House with Garden';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'sarah.mitchell')
WHERE title = 'Riverside Apartment';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'roeli')
WHERE title = 'Industrial Warehouse Complex';

-- Jakub Nowak has no app user — assign to admin
UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'admin')
WHERE title = 'Country-side Farmhouse';

-- Tom Janssens has no app user — assign to admin
UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'admin')
WHERE title = 'City Center Retail Space';

-- Hannah Müller has no app user — assign to admin
UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'admin')
WHERE title = 'Seaside Studio Apartment';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'michael.chen')
WHERE title = 'Luxury Beachfront Villa';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'roeli')
WHERE title = 'Mountain View Chalet';

UPDATE properties SET owner_id = (SELECT u.id FROM app_users u WHERE u.username = 'olivia.brown')
WHERE title = 'Presidential Penthouse Suite';
