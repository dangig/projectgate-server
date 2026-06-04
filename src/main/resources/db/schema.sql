-- Schema for the projectgate "projects" table.
--
-- This script is run automatically on application startup
-- (spring.sql.init.schema-locations) and is safe to run manually against
-- PostgreSQL as well:
--
--   psql -h localhost -U projectgate -d projectgate -f schema.sql
--
-- It is idempotent thanks to "IF NOT EXISTS".

CREATE TABLE IF NOT EXISTS projects (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    gate        INTEGER      NOT NULL,
    start_date  TEXT         NOT NULL,          -- ISO-8601 string sent by the front-end
    department  VARCHAR(50)  NOT NULL,          -- 'Market' | 'Finance' | 'Development'
    approved    BOOLEAN      NOT NULL DEFAULT FALSE,
    comments    TEXT         NOT NULL DEFAULT ''
);
