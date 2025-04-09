CREATE TABLE IF NOT EXISTS items (
           id BIGINT AUTO_INCREMENT PRIMARY KEY,
           name VARCHAR(100) NOT NULL,
           brief_description TEXT,
           full_description  TEXT,
           price             FLOAT,
           status            ENUM('AVAILABLE', 'RESERVED', 'SOLD') NOT NULL DEFAULT 'AVAILABLE',
           category_id       BIGINT         NOT NULL,
           location_id       BIGINT         NOT NULL,
           seller_id         BIGINT         NOT NULL,
           buyer_id          BIGINT DEFAULT NULL,

           FOREIGN KEY (category_id) REFERENCES categories (id),
           FOREIGN KEY (location_id) REFERENCES location (id),
           FOREIGN KEY (seller_id) REFERENCES users (id),
           FOREIGN KEY (buyer_id) REFERENCES users (id)
       );

