CREATE TABLE IF NOT EXISTS items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    brief_description TEXT,
    full_description TEXT,
    price DECIMAL(10,2),
    category_id INT NOT NULL,
    location_id INT NOT NULL,
    seller_id INT NOT NULL,

    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (location_id) REFERENCES location(id),
    FOREIGN KEY (seller_id) REFERENCES users(id)

    );
