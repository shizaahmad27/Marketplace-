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