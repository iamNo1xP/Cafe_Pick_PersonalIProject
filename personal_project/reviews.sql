CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,   -- 리뷰 자체id
    place_id VARCHAR(255),			    -- 장소id
    author_name VARCHAR(255),		   -- 리뷰 작성자 이름
    rating DOUBLE,					  -- 사용자 별점
    original_text TEXT, 			 -- 원본 리뷰
    translated_text TEXT 			-- 한국어 번역 리뷰
);
