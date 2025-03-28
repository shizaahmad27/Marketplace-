CREATE TABLE IF NOT EXISTS items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    brief_description TEXT,
    full_description  TEXT,
    price             DECIMAL(10, 2),
    status            VARCHAR(10)  NOT NULL DEFAULT 'AVAILABLE',
    category_id       INT          NOT NULL,
    location_id       INT          NOT NULL,
    seller_id         INT          NOT NULL,
    buyer_id          INT,

    FOREIGN KEY (category_id) REFERENCES categories (id),
    FOREIGN KEY (location_id) REFERENCES location (id),
    FOREIGN KEY (seller_id) REFERENCES users (id),
    FOREIGN KEY (buyer_id) REFERENCES users (id)

);
