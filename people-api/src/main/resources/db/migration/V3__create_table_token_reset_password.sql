-- V3__create_table_token_reset_password.sql

CREATE TABLE reset_password_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(255) NOT NULL,
    expiration TIMESTAMP NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_reset_password_tokens_user FOREIGN KEY (user_id) REFERENCES users(id)
);