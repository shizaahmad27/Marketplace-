# DROP TABLE IF EXISTS bookmarks;
# DROP TABLE IF EXISTS item_images;
# DROP TABLE IF EXISTS items;
# DROP TABLE IF EXISTS location;
# DROP TABLE IF EXISTS categories;
# DROP TABLE IF EXISTS user_search_history;
# DROP TABLE IF EXISTS messages;
# DROP TABLE IF EXISTS users;

INSERT INTO categories (name, description)
VALUES ('Shoes', 'Shoes for every size of foot');
INSERT INTO categories (name, description)
VALUES ('Clothes', 'Clothes for every size of body');
INSERT INTO categories (name, description)
VALUES ('Accessories', 'Accessories for every style');
INSERT INTO categories (name, description)
VALUES ('Electronics', 'Electronics for every need');
INSERT INTO categories (name, description)
VALUES ('Books', 'Books for every taste');
INSERT INTO categories (name, description)
VALUES ('Toys', 'Toys for every age');
INSERT INTO categories (name, description)
VALUES ('Home', 'Home items for every room');

INSERT INTO location (longitude, latitude)
VALUES ('63.4154769', '10.4061429');

INSERT INTO items (name, brief_description, full_description, price, category_id, location_id, seller_id)
VALUES ('Nike Air Max', 'Lightly used shoes', 'The best shoes for running', 100, 15, 1, 1);