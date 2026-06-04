-- Optional sample data, mirroring the front-end's original seed projects.
-- NOT run automatically. Apply manually if you want demo rows:
--
--   psql -h localhost -U projectgate -d projectgate -f seed.sql

INSERT INTO projects (name, gate, start_date, department, approved, comments) VALUES
    ('Project One',            2, '2025-07-16T00:00:00.000Z', 'Finance',     TRUE,  'Phase one planning complete.'),
    ('Project Two Retrofit',   1, '2025-07-16T00:00:00.000Z', 'Market',      FALSE, 'Awaiting budget approval.'),
    ('Platform Modernization', 4, '2025-07-16T00:00:00.000Z', 'Development', TRUE,  '');
