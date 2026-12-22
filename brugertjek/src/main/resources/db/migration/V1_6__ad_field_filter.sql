ALTER TABLE municipality ADD COLUMN ad_field_filter_enabled BOOLEAN NOT NULL DEFAULT 0;

CREATE TABLE municipality_ad_field (
  municipality_id      BIGINT NOT NULL,
  sort_order           INT NOT NULL,
  field_name           VARCHAR(255) NOT NULL,

  PRIMARY KEY (municipality_id, sort_order),
  CONSTRAINT fk_municipality_ad_field_municipality FOREIGN KEY (municipality_id) REFERENCES municipality(id) ON DELETE CASCADE
);
