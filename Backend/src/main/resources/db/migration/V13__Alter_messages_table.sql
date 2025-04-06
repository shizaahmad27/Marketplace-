-- Add item_id column to messages table
ALTER TABLE messages
    ADD COLUMN item_id BIGINT,
    ADD CONSTRAINT fk_item FOREIGN KEY (item_id) REFERENCES items (id);