CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20),
    amount DECIMAL(12,2) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    payment_date DATETIME NOT NULL,
    status VARCHAR(20) DEFAULT 'PAID',
    transaction_id VARCHAR(50) NOT NULL UNIQUE,
    CONSTRAINT fk_payment_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);