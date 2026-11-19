CREATE TABLE employments (
  id                        BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  cvr                       VARCHAR(8) NOT NULL,
  employee_id               VARCHAR(255) NOT NULL,
  los_id                    VARCHAR(255) NOT NULL,
  start_date                DATE NOT NULL,
  stop_date                 DATE NULL,
  employment_terms          VARCHAR(255) NOT NULL,
  employment_terms_text     VARCHAR(255) NOT NULL,
  position_name             VARCHAR(255) NOT NULL,
  position_id               VARCHAR(255) NULL,
  manager                   BOOLEAN NOT NULL DEFAULT 0,
  cpr                       VARCHAR(10) NOT NULL,
  firstname                 VARCHAR(255) NOT NULL,
  surname                   VARCHAR(255) NOT NULL,
  working_hours_numerator   DOUBLE(5,3) NULL,
  working_hours_denominator DOUBLE(5,3) NULL,
  user_id                   VARCHAR(255) NULL,
  pay_grade                 VARCHAR(255) NULL,
  last_updated              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  UNIQUE uq_cvr_employee_id (cvr, employee_id),
  INDEX idx_employment_employee_id (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
