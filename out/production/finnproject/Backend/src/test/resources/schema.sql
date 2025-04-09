CREATE TABLE IF NOT EXISTS location (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        longitude VARCHAR(255) NOT NULL,
                                        latitude VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS categories (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          name VARCHAR(100) NOT NULL,
                                          description VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     firstname VARCHAR(100) NOT NULL,
                                     lastname VARCHAR(100) NOT NULL,
                                     username VARCHAR(100) NOT NULL,
                                     password VARCHAR(100) NOT NULL,
                                     email VARCHAR(255) NOT NULL,
                                     role ENUM('USER', 'ADMIN') DEFAULT 'USER'

);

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
                                     buyer_id          BIGINT,

                                     FOREIGN KEY (category_id) REFERENCES categories (id),
                                     FOREIGN KEY (location_id) REFERENCES location (id),
                                     FOREIGN KEY (seller_id) REFERENCES users (id),
                                     FOREIGN KEY (buyer_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS bookmarks (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         item_id BIGINT NOT NULL,
                                         user_id BIGINT NOT NULL,
                                         FOREIGN KEY (item_id) REFERENCES items(id),
                                         FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS messages
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    message     VARCHAR(255) NOT NULL,
    timestamp   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sender_id   BIGINT          NOT NULL,
    receiver_id BIGINT          NOT NULL,

    FOREIGN KEY (sender_id) REFERENCES users (id),
    FOREIGN KEY (receiver_id) REFERENCES users (id)
);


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

CREATE TABLE IF NOT EXISTS user_search_history (
                                                   id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                                   user_id BIGINT NOT NULL,
                                                   search_query VARCHAR(255) NOT NULL,
                                                   search_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                   FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS recommended_items (
                                   id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   user_id BIGINT NOT NULL,
                                   item_id BIGINT NOT NULL,
                                   recommendation_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                                   FOREIGN KEY (user_id) REFERENCES users(id),
                                   FOREIGN KEY (item_id) REFERENCES items(id)
);
