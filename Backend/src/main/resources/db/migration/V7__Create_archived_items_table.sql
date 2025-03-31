CREATE TABLE IF NOT EXISTS archived_items (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    brief_description VARCHAR(255),
    full_description TEXT,
    price FLOAT NOT NULL,
    status ENUM('AVAILABLE', 'RESERVED', 'SOLD') NOT NULL DEFAULT 'AVAILABLE',
    category_id BIGINT,
    location_id BIGINT,
    seller_id BIGINT NOT NULL,
    buyer_id BIGINT,
    archived_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (location_id) REFERENCES location(id),
    FOREIGN KEY (seller_id) REFERENCES users(id),
    FOREIGN KEY (buyer_id) REFERENCES users(id)
);