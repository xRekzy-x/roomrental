CREATE TABLE room (
    room_number VARCHAR(20) PRIMARY KEY,
    area DOUBLE,
    price DECIMAL(12,2) NOT NULL,
    current_renters INT DEFAULT 0,
    current_vehicles INT DEFAULT 0,
    renter_seq_counter INT DEFAULT 0,
    vehicle_seq_counter INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'AVAILABLE'
);

CREATE TABLE renter (
    id VARCHAR(30) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    cccd_number VARCHAR(20) NOT NULL UNIQUE,
    phone VARCHAR(15) UNIQUE,
    dob DATE,
    room_number VARCHAR(20),
    CONSTRAINT fk_renter_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);

CREATE TABLE vehicle (
    id VARCHAR(40) PRIMARY KEY,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type VARCHAR(20),
    room_number VARCHAR(20),
    CONSTRAINT fk_vehicle_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);

CREATE TABLE account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    room_number VARCHAR(20) NULL UNIQUE,
    CONSTRAINT fk_account_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);

CREATE TABLE room_seq_pool (
    room_number VARCHAR(20),
    seq_no INT,
    PRIMARY KEY (room_number, seq_no),
    CONSTRAINT fk_pool_room_seq FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE
);

CREATE TABLE room_vehicle_pool (
    room_number VARCHAR(20),
    seq_no INT,
    PRIMARY KEY (room_number, seq_no),
    CONSTRAINT fk_pool_room_vehicle FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE
);

CREATE TABLE utility_bill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    old_electricity INT DEFAULT 0,
    new_electricity INT DEFAULT 0,
    electricity_fee DECIMAL(12,2) NOT NULL DEFAULT 3500.00,
    water_fee DECIMAL(12,2) NOT NULL DEFAULT 15000.00,
    internet_fee DECIMAL(12,2) NOT NULL DEFAULT 100000.00,
    washing_machine_fee DECIMAL(12,2) NOT NULL DEFAULT 50000.00,
    other_fee DECIMAL(12,2) DEFAULT 0.00,
    room_price DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_utility_bill_room FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE,
    CONSTRAINT uq_room_month UNIQUE (room_number, billing_month)
);