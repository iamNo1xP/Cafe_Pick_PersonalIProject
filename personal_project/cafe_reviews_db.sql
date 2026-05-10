CREATE DATABASE IF NOT EXISTS cafe_reviews_db;
USE cafe_reviews_db;

CREATE TABLE IF NOT EXISTS reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    place_id VARCHAR(100),
    author_name VARCHAR(100),
    rating DOUBLE,
    original_text TEXT,
    translated_text TEXT
);