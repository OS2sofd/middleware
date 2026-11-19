CREATE TABLE revisions (
  id            BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  tts           DATETIME

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE employments_aud (
  id                        BIGINT NOT NULL,
  rev                       BIGINT NOT NULL,
  revtype                   TINYINT,
  cvr                       VARCHAR(8),
  employee_id               VARCHAR(255),
  los_id                    VARCHAR(255),
  start_date                DATE,
  stop_date                 DATE,
  employment_terms          VARCHAR(255),
  employment_terms_text     VARCHAR(255),
  position_name             VARCHAR(255),
  position_id               VARCHAR(255),
  manager                   BOOLEAN,
  cpr                       VARCHAR(10),
  firstname                 VARCHAR(255),
  surname                   VARCHAR(255),
  working_hours_numerator   DOUBLE(5,3),
  working_hours_denominator DOUBLE(5,3),
  user_id                   VARCHAR(255),
  pay_grade                 VARCHAR(255),

  PRIMARY KEY pk_empl_aud (id, rev),
  FOREIGN KEY fk_rempl_aud_rev (rev) REFERENCES revisions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
