USE cafe_reviews_db;

CREATE TABLE IF NOT EXISTS keyword (
  id         INT             AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(100)    NOT NULL,
  parent_id  INT             NULL,
  UNIQUE KEY uq_keyword      (name, parent_id),
  FOREIGN KEY (parent_id)    REFERENCES keyword(id)
    ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET = utf8mb4;
