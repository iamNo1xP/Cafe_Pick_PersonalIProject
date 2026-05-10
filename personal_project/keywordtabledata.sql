USE cafe_reviews_db;

-- 1) 최상위 카테고리
INSERT INTO keyword (name, parent_id) VALUES
('음식', NULL),
('프랜차이즈', NULL),
('분위기', NULL),
('컨셉', NULL);

INSERT IGNORE INTO keyword (name, parent_id)
SELECT '맛', id
  FROM (SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '디자인', id FROM (
  SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
) AS tmp;

-- 3) '맛'의 자식
INSERT INTO keyword (name, parent_id)
SELECT '디저트', id FROM (
  SELECT id FROM keyword
   WHERE name='맛'
     AND parent_id = (
       SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
     )
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '음료',   id FROM (
  SELECT id FROM keyword
   WHERE name='맛'
     AND parent_id = (
       SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
     )
) AS tmp;

-- 4) '디저트'의 자식
INSERT INTO keyword (name, parent_id)
SELECT '케이크', id FROM (
  SELECT id FROM keyword
   WHERE name='디저트'
     AND parent_id = (
       SELECT id FROM keyword
        WHERE name='맛'
          AND parent_id = (
            SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
          )
     )
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '쿠키',   id FROM (
  SELECT id FROM keyword
   WHERE name='디저트'
     AND parent_id = (
       SELECT id FROM keyword
        WHERE name='맛'
          AND parent_id = (
            SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
          )
     )
) AS tmp;

-- 6) '디자인'의 자식
INSERT INTO keyword (name, parent_id)
SELECT '귀여움', id FROM (
  SELECT id FROM keyword
   WHERE name='디자인'
     AND parent_id = (
       SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
     )
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '특이함', id FROM (
  SELECT id FROM keyword
   WHERE name='디자인'
     AND parent_id = (
       SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
     )
) AS tmp;

-- 5) '음료'의 자식
INSERT INTO keyword (name, parent_id)
SELECT '커피',   id FROM (
  SELECT id FROM keyword
   WHERE name='음료'
     AND parent_id = (
       SELECT id FROM keyword
        WHERE name='맛'
          AND parent_id = (
            SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
          )
     )
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '스무디', id FROM (
  SELECT id FROM keyword
   WHERE name='음료'
     AND parent_id = (
       SELECT id FROM keyword
        WHERE name='맛'
          AND parent_id = (
            SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
          )
     )
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '에이드', id FROM (
  SELECT id FROM keyword
   WHERE name='음료'
     AND parent_id = (
       SELECT id FROM keyword
        WHERE name='맛'
          AND parent_id = (
            SELECT id FROM keyword WHERE name='음식' AND parent_id IS NULL
          )
     )
) AS tmp;

-- 7) '프랜차이즈'의 자식
INSERT INTO keyword (name, parent_id)
SELECT '빽다방',  id FROM (
  SELECT id FROM keyword WHERE name='프랜차이즈' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '메가',    id FROM (
  SELECT id FROM keyword WHERE name='프랜차이즈' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '스타벅스',id FROM (
  SELECT id FROM keyword WHERE name='프랜차이즈' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '이디야',  id FROM (
  SELECT id FROM keyword WHERE name='프랜차이즈' AND parent_id IS NULL
) AS tmp;

-- 8) '분위기'의 자식
INSERT INTO keyword (name, parent_id)
SELECT '휴식',    id FROM (
  SELECT id FROM keyword WHERE name='분위기' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '조용함',  id FROM (
  SELECT id FROM keyword WHERE name='분위기' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT 'lofi',    id FROM (
  SELECT id FROM keyword WHERE name='분위기' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '밝음',    id FROM (
  SELECT id FROM keyword WHERE name='분위기' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '어두움',  id FROM (
  SELECT id FROM keyword WHERE name='분위기' AND parent_id IS NULL
) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '활동적임',id FROM (
  SELECT id FROM keyword WHERE name='분위기' AND parent_id IS NULL
) AS tmp;

-- 9) '컨셉'의 자식
INSERT INTO keyword (name, parent_id)
SELECT '음악감상',id FROM (
  SELECT id FROM keyword WHERE name='컨셉' AND parent_id IS NULL) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '미술감상',id FROM (
  SELECT id FROM keyword WHERE name='컨셉' AND parent_id IS NULL) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '보드게임',id FROM (
  SELECT id FROM keyword WHERE name='컨셉' AND parent_id IS NULL) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '룸',      id FROM (
  SELECT id FROM keyword WHERE name='컨셉' AND parent_id IS NULL) AS tmp;
INSERT INTO keyword (name, parent_id)
SELECT '동물',    id FROM (
  SELECT id FROM keyword WHERE name='컨셉' AND parent_id IS NULL) AS tmp;