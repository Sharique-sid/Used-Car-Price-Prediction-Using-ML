-- Seed canonical brand/model catalog with a practical starter set.

INSERT INTO brands (canonical_name, active) VALUES ('Maruti', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Hyundai', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Honda', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Toyota', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Tata', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Mahindra', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Kia', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Renault', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Skoda', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Volkswagen', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('BMW', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Audi', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Mercedes', TRUE);
INSERT INTO brands (canonical_name, active) VALUES ('Land Rover', TRUE);

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Swift', TRUE FROM brands WHERE canonical_name = 'Maruti';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Baleno', TRUE FROM brands WHERE canonical_name = 'Maruti';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Wagon R', TRUE FROM brands WHERE canonical_name = 'Maruti';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Swift Dzire', TRUE FROM brands WHERE canonical_name = 'Maruti';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Ertiga', TRUE FROM brands WHERE canonical_name = 'Maruti';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'i20', TRUE FROM brands WHERE canonical_name = 'Hyundai';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Creta', TRUE FROM brands WHERE canonical_name = 'Hyundai';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Verna', TRUE FROM brands WHERE canonical_name = 'Hyundai';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'City', TRUE FROM brands WHERE canonical_name = 'Honda';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Amaze', TRUE FROM brands WHERE canonical_name = 'Honda';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Jazz', TRUE FROM brands WHERE canonical_name = 'Honda';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Innova', TRUE FROM brands WHERE canonical_name = 'Toyota';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Fortuner', TRUE FROM brands WHERE canonical_name = 'Toyota';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Glanza', TRUE FROM brands WHERE canonical_name = 'Toyota';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Nexon', TRUE FROM brands WHERE canonical_name = 'Tata';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Punch', TRUE FROM brands WHERE canonical_name = 'Tata';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Harrier', TRUE FROM brands WHERE canonical_name = 'Tata';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'XUV700', TRUE FROM brands WHERE canonical_name = 'Mahindra';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Scorpio', TRUE FROM brands WHERE canonical_name = 'Mahindra';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Thar', TRUE FROM brands WHERE canonical_name = 'Mahindra';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Seltos', TRUE FROM brands WHERE canonical_name = 'Kia';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Sonet', TRUE FROM brands WHERE canonical_name = 'Kia';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Kwid', TRUE FROM brands WHERE canonical_name = 'Renault';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Kiger', TRUE FROM brands WHERE canonical_name = 'Renault';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Slavia', TRUE FROM brands WHERE canonical_name = 'Skoda';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Kushaq', TRUE FROM brands WHERE canonical_name = 'Skoda';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Polo', TRUE FROM brands WHERE canonical_name = 'Volkswagen';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Virtus', TRUE FROM brands WHERE canonical_name = 'Volkswagen';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, '3 Series', TRUE FROM brands WHERE canonical_name = 'BMW';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'X1', TRUE FROM brands WHERE canonical_name = 'BMW';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'A4', TRUE FROM brands WHERE canonical_name = 'Audi';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Q3', TRUE FROM brands WHERE canonical_name = 'Audi';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'C Class', TRUE FROM brands WHERE canonical_name = 'Mercedes';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'E Class', TRUE FROM brands WHERE canonical_name = 'Mercedes';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'GLC', TRUE FROM brands WHERE canonical_name = 'Mercedes';

INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Range Rover', TRUE FROM brands WHERE canonical_name = 'Land Rover';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Discovery', TRUE FROM brands WHERE canonical_name = 'Land Rover';
INSERT INTO models (brand_id, canonical_name, active)
SELECT id, 'Defender', TRUE FROM brands WHERE canonical_name = 'Land Rover';
