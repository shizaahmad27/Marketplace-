CREATE TABLE IF NOT EXISTS archived_items (
    id INT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    brief_description VARCHAR(255),
    full_description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    status ENUM('AVAILABLE', 'RESERVED', 'SOLD') NOT NULL DEFAULT 'AVAILABLE',
    category_id INT,
    location_id INT,
    seller_id INT NOT NULL,
    buyer_id INT,
    archived_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (location_id) REFERENCES location(id),
    FOREIGN KEY (seller_id) REFERENCES users(id),
    FOREIGN KEY (buyer_id) REFERENCES users(id)
);