USE cafe_reviews_db;

CREATE TABLE park_inform (
	park_id VARCHAR(50) PRIMARY KEY,
    park_name VARCHAR(255),
	park_type VARCHAR(50),
    road_address VARCHAR(255),
    jibun_address VARCHAR(255), 
    latitude DOUBLE,
    longitude DOUBLE,
	park_area DOUBLE,
    facility_sports VARCHAR(255),
    facility_playground VARCHAR(255),
    facility_convenience VARCHAR(255),
    facility_culture VARCHAR(255),
    facility_etc VARCHAR(255),
    designation_date DATE,
    managing_agency VARCHAR(255),
    phone_number VARCHAR(50),
    data_reference_date DATE    
	);