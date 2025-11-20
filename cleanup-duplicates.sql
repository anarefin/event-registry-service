-- Cleanup script for duplicate data before adding unique constraints
-- Run this script if you encounter constraint violation errors after the update

-- 1. Remove duplicate projects (keep the oldest one)
DELETE FROM projects
WHERE id NOT IN (
    SELECT MIN(id)
    FROM projects
    GROUP BY name
);

-- 2. Remove duplicate events (keep the oldest one per project)
DELETE FROM events
WHERE id NOT IN (
    SELECT MIN(id)
    FROM events
    GROUP BY project_id, name
);

-- 3. Remove duplicate event versions (keep the oldest one per event and version)
DELETE FROM event_versions
WHERE id NOT IN (
    SELECT MIN(id)
    FROM event_versions
    GROUP BY event_id, version
);

-- 4. Remove duplicate SDK generation history (keep the oldest one per maven coordinates)
DELETE FROM sdk_generation_history
WHERE maven_coordinates IS NOT NULL
AND id NOT IN (
    SELECT MIN(id)
    FROM sdk_generation_history
    WHERE maven_coordinates IS NOT NULL
    GROUP BY maven_coordinates
);

-- Verify the cleanup
SELECT 'Projects with duplicate names:' as check_type, COUNT(*) as count
FROM (
    SELECT name, COUNT(*) as cnt
    FROM projects
    GROUP BY name
    HAVING COUNT(*) > 1
) as duplicates
UNION ALL
SELECT 'Events with duplicate names in same project:', COUNT(*)
FROM (
    SELECT project_id, name, COUNT(*) as cnt
    FROM events
    GROUP BY project_id, name
    HAVING COUNT(*) > 1
) as duplicates
UNION ALL
SELECT 'Event versions with duplicate versions:', COUNT(*)
FROM (
    SELECT event_id, version, COUNT(*) as cnt
    FROM event_versions
    GROUP BY event_id, version
    HAVING COUNT(*) > 1
) as duplicates
UNION ALL
SELECT 'SDK history with duplicate maven coordinates:', COUNT(*)
FROM (
    SELECT maven_coordinates, COUNT(*) as cnt
    FROM sdk_generation_history
    WHERE maven_coordinates IS NOT NULL
    GROUP BY maven_coordinates
    HAVING COUNT(*) > 1
) as duplicates;

