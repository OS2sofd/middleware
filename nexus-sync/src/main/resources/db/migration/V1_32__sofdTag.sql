ALTER TABLE municipality_settings ADD COLUMN inactivation_job_tag_filter_enabled BOOLEAN NOT NULL DEFAULT 0;
ALTER TABLE municipality_settings ADD COLUMN inactivation_job_tag_filter VARCHAR(255) NOT NULL DEFAULT '';
