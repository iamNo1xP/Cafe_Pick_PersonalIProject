USE cafe_reviews_db;

DROP TABLE IF EXISTS cafe_store_information;

CREATE TABLE cafe_store_information LIKE store_info;

INSERT INTO cafe_store_information
SELECT *
FROM store_info
WHERE small_category_name = '카페';
