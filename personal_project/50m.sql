SELECT
  s.store_id,
  s.store_name,     -- 카페명
  s.branch_name,    -- 지점명 
  s.latitude,
  s.longitude,
  ST_Distance_Sphere(
    POINT(u.longitude, u.latitude),
    POINT(s.longitude,  s.latitude)
  ) AS dist_meters
FROM user_locations u
CROSS JOIN cafe_store_information s
WHERE u.user_id = 1
  AND ST_Distance_Sphere(
        POINT(u.longitude, u.latitude),
        POINT(s.longitude,  s.latitude)
      ) <= 200;            -- 50미터 이내
