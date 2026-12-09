
-- =============================================================
-- Online Orders Database
-- =============================================================

DROP DATABASE IF EXISTS online_orders;
CREATE DATABASE online_orders;

USE online_orders;

-- -------------------------------------------------------------
-- users: login credentials and basic profile
-- Store only password HASHES (e.g. bcrypt/argon2), never plain text.
-- -------------------------------------------------------------
CREATE TABLE users (
    user_id        INT UNSIGNED  NOT NULL AUTO_INCREMENT,
    username       VARCHAR(50)   NOT NULL,
    password       VARCHAR(255)  NOT NULL,
    email          VARCHAR(255)  NOT NULL,
    first_name     VARCHAR(100)  NOT NULL,
    last_name      VARCHAR(100)  NOT NULL,
    role           ENUM('CUSTOMER', 'ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_username (username),
    UNIQUE KEY uq_users_email (email)
);

-- -------------------------------------------------------------
-- orders: each user can own multiple orders
-- DECIMAL is used for money to avoid floating-point rounding errors.
-- -------------------------------------------------------------
CREATE TABLE orders (
    order_id        INT UNSIGNED   NOT NULL AUTO_INCREMENT,
    user_id         INT UNSIGNED   NOT NULL,
    order_date      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount    DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (order_id),
    KEY idx_orders_user (user_id),
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- -------------------------------------------------------------
-- order_items: items in each order
-- amount is always positive.
-- related_account_id links the other side of a transfer.
-- -------------------------------------------------------------
CREATE TABLE order_items (
    order_item_id       INT UNSIGNED NOT NULL AUTO_INCREMENT,
    order_id            INT UNSIGNED    NOT NULL,
    item_name           VARCHAR(255)    NOT NULL,
    item_description    TEXT            NULL,
    item_price          DECIMAL(15, 2)  NOT NULL,
    quantity            INT UNSIGNED    NOT NULL DEFAULT 1,
    total               DECIMAL(15, 2)  NOT NULL,
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (order_item_id),
    KEY idx_order_items_order_date (order_id, created_at),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders (order_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

