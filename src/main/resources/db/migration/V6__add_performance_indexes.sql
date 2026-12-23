CREATE INDEX idx_payment_billing_month ON payment(billing_month);
CREATE INDEX idx_payment_room_month ON payment(room_number, billing_month);
CREATE INDEX idx_utility_bill_month ON utility_bill(billing_month);
CREATE INDEX idx_meter_month ON electric_meter_readings(billing_month);
CREATE INDEX idx_renter_room ON renter(room_number);
CREATE INDEX idx_vehicle_room ON vehicle(room_number);