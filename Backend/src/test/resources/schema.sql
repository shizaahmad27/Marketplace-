DROP TABLE IF EXISTS bookmarks;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS location;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    firstname VARCHAR(255) NOT NULL,
    lastname VARCHAR(255) NOT NULL,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    role VARCHAR(50) NOT NULL
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    description TEXT
);

CREATE TABLE location (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    longitude DOUBLE NOT NULL,
    latitude DOUBLE NOT NULL
);

CREATE TABLE items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    brief_description VARCHAR(255) NOT NULL,
    full_description TEXT,
    price DOUBLE NOT NULL,
    status ENUM('SOLD', 'AVAILABLE', 'RESERVED') DEFAULT 'AVAILABLE',
    category_id BIGINT REFERENCES categories(id),
    location_id BIGINT REFERENCES location(id),
    seller_id BIGINT REFERENCES users(id),
    buyer_id BIGINT REFERENCES users(id)
);

CREATE TABLE bookmarks (
    user_id BIGINT REFERENCES users(id),
    item_id BIGINT REFERENCES items(id),
    PRIMARY KEY (user_id, item_id)
);