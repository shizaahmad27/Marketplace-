CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(50) NOT NULL,
    time TIMESTAMP NOT NULL,
    clickable BOOLEAN NOT NULL,
    unread BOOLEAN NOT NULL,
    data TEXT,
    user_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX notification_user_idx ON notification(user_id);