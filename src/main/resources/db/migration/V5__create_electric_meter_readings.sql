CREATE TABLE electric_meter_readings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    meter_value INT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    public_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_meter_room FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE,
    CONSTRAINT uq_meter_room_month UNIQUE (room_number, billing_month)
);