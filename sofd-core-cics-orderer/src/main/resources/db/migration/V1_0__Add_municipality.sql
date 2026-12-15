CREATE TABLE municipality (
    id                  BIGINT NOT NULL PRIMARY KEY AUTO_INCREMENT,
    name                VARCHAR(255) NOT NULL,
    sofd_url            VARCHAR(255) NOT NULL,
    sofd_api_key        VARCHAR(255) NOT NULL,
    rc_url              VARCHAR(255) NOT NULL,
    rc_api_key          VARCHAR(255) NOT NULL,
    rc_it_system_id     BIGINT NOT NULL,
    enabled             BOOL NOT NULL DEFAULT 1
);
