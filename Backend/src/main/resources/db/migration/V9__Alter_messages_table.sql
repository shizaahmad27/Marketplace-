

-- Add the read column with default value false
ALTER TABLE messages
ADD COLUMN seen BOOLEAN NOT NULL DEFAULT FALSE;

