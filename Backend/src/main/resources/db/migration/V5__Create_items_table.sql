ALTER TABLE items ADD COLUMN status ENUM ('AVAILABLE', 'RESERVED', 'SOLD') NOT NULL DEFAULT 'AVAILABLE';

CREATE TABLE IF NOT EXISTS items (
           id INT AUTO_INCREMENT PRIMARY KEY,
           name VARCHAR(100) NOT NULL,
           brief_description TEXT,
           full_description  TEXT,
           price             DECIMAL(10, 2),
           status            ENUM('AVAILABLE', 'RESERVED', 'SOLD') NOT NULL DEFAULT 'AVAILABLE',
           category_id       INT          NOT NULL,
           location_id       INT          NOT NULL,
           seller_id         INT          NOT NULL,
           buyer_id          INT,

           FOREIGN KEY (category_id) REFERENCES categories (id),
           FOREIGN KEY (location_id) REFERENCES location (id),
           FOREIGN KEY (seller_id) REFERENCES users (id),
           FOREIGN KEY (buyer_id) REFERENCES users (id)
       );

       -- Insert categories description)
       INSERT INTO categories (id, name, description)
       VALUES (1, 'Category 1', 'Description 1'),
              (2, 'Category 2', 'Description 2'),
              (3, 'Category 3', 'Description 3'),
              (4, 'Category 4', 'Description 4'),
              (5, 'Category 5', 'Description 5');

       -- Insert locations
       INSERT INTO location (id, longitude, latitude)
       VALUES (1, 10.0, 60.0),
              (2, 11.0, 61.0),
              (3, 12.0, 62.0),
              (4, 13.0, 63.0),
              (5, 14.0, 64.0);

       -- Insert users as sellers
       INSERT INTO users (firstname, lastname, username, password, email, role)
       VALUES ('User1', 'Last1', 'user1', 'pass1', 'user1@example.com', 'USER'),
              ('User2', 'Last2', 'user2', 'pass2', 'user2@example.com', 'USER'),
              ('User3', 'Last3', 'user3', 'pass3', 'user3@example.com', 'USER'),
              ('User4', 'Last4', 'user4', 'pass4', 'user4@example.com', 'USER'),
              ('User5', 'Last5', 'user5', 'pass5', 'user5@example.com', 'USER');

       -- Insert items
       INSERT INTO items (name, brief_description, full_description, price, status, category_id, location_id, seller_id)
       VALUES ('Item 1', 'Brief description of item 1', 'Full description of item 1', 100.00, 'AVAILABLE', 1, 1, 1),
              ('Item 2', 'Brief description of item 2', 'Full description of item 2', 200.00, 'AVAILABLE', 2, 2, 2),
              ('Item 3', 'Brief description of item 3', 'Full description of item 3', 300.00, 'AVAILABLE', 3, 3, 3),
              ('Item 4', 'Brief description of item 4', 'Full description of item 4', 400.00, 'AVAILABLE', 4, 4, 4),
              ('Item 5', 'Brief description of item 5', 'Full description of item 5', 500.00, 'AVAILABLE', 5, 5, 5);
