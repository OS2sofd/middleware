CREATE TABLE municipality (
  id                        BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
  cvr                       VARCHAR(8) NOT NULL,
  name                      VARCHAR(255) NOT NULL,
  municipality_code         VARCHAR(4) NOT NULL,
  keystore_path             VARCHAR(255) NOT NULL,
  keystore_password         VARCHAR(255) NOT NULL,
  sofd_url                  VARCHAR(255),
  sofd_api_key              VARCHAR(255),
  lower_threshold           BIGINT NOT NULL DEFAULT 10000,
  upper_threshold           BIGINT NOT NULL DEFAULT 100000,
  active                    BOOLEAN NOT NULL DEFAULT 1,
  employment_term00         VARCHAR(255) NOT NULL DEFAULT 'Månedsløn forud',
  employment_term01         VARCHAR(255) NOT NULL DEFAULT 'Månedsløn bagud',
  employment_term03         VARCHAR(255) NOT NULL DEFAULT 'Måneds-/timeløn',

  UNIQUE KEY uq_municipality_code (municipality_code),
  UNIQUE KEY uq_cvr (cvr)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
