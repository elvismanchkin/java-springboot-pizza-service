CREATE TABLE IF NOT EXISTS pizza
(
    id    SERIAL PRIMARY KEY,
    name  VARCHAR(255)     NOT NULL,
    price DOUBLE PRECISION NOT NULL
);

CREATE TABLE IF NOT EXISTS pizza_order
(
    id            SERIAL PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    pizza_id      INT          NOT NULL,
    quantity      INT          NOT NULL,
    status        VARCHAR(50)  NOT NULL DEFAULT 'NEW',
    order_time    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NULL,
    FOREIGN KEY (pizza_id) REFERENCES pizza (id)
);
CREATE INDEX IF NOT EXISTS idx_pizza_order_status ON pizza_order(status);

-- Seed data for pizzas
INSERT INTO pizza (name, price)
VALUES ('Margherita', 8.99);
INSERT INTO pizza (name, price)
VALUES ('Pepperoni', 10.99);
INSERT INTO pizza (name, price)
VALUES ('Vegetarian', 9.99);

