-- Add is_primary column to images table
ALTER TABLE images ADD COLUMN is_primary BOOLEAN NOT NULL DEFAULT false;

-- For each item, set the first image as primary
-- First identify the first image for each item
CREATE TEMPORARY TABLE temp_primary_images AS
SELECT MIN(id) as image_id, item_id
FROM images
WHERE item_id IS NOT NULL
GROUP BY item_id;

-- Then update only those specific images to be primary
UPDATE images i
SET i.is_primary = true
WHERE i.id IN (SELECT image_id FROM temp_primary_images);

DROP TEMPORARY TABLE IF EXISTS temp_primary_images;
