USE cafe_reviews_db;

LOAD DATA LOCAL INFILE 'C:/Users/Coding Girl SHY/Desktop/personal_project/sosang/Jeonbuk_Jeonju City_Urban Park Inform_20250210.csv'
INTO TABLE park_inform
CHARACTER SET utf8
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"' 
LINES TERMINATED BY '\n'
IGNORE 1 LINES
(park_id, park_name, park_type, road_address, jibun_address, latitude, longitude, park_area, facility_sports, facility_playground, facility_convenience, facility_culture, facility_etc, designation_date, managing_agency, phone_number, data_reference_date);
