CREATE TABLE images (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             filename VARCHAR(255) NOT NULL,
                             file_type VARCHAR(255) NOT NULL,
                             size BIGINT NOT NULL,
                             data MEDIUMBLOB NOT NULL,
                             item_id BIGINT ,
                             FOREIGN KEY (item_id) REFERENCES items(id)
);