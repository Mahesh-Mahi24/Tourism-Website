ALTER TABLE bookings ADD COLUMN end_date DATE;
ALTER TABLE bookings ADD COLUMN guest_count INTEGER;
ALTER TABLE bookings ADD COLUMN pickup_location VARCHAR(240);
ALTER TABLE bookings ADD COLUMN dropoff_location VARCHAR(240);
ALTER TABLE bookings ADD COLUMN service_time TIME;
ALTER TABLE bookings ADD COLUMN customer_notes VARCHAR(500);
