PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  phone TEXT NOT NULL UNIQUE,
  email TEXT,
  password_hash TEXT NOT NULL,
  role TEXT NOT NULL CHECK (role IN ('customer','owner','admin')),
  created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vehicles (
  id TEXT PRIMARY KEY,
  owner_id TEXT NOT NULL REFERENCES users(id),
  vehicle_type TEXT NOT NULL,
  registration_number TEXT NOT NULL,
  capacity_tons REAL NOT NULL CHECK (capacity_tons > 0),
  rate_type TEXT NOT NULL CHECK (rate_type IN ('per_km','per_ton','fixed')),
  rate_amount INTEGER NOT NULL CHECK (rate_amount > 0),
  driver_name TEXT NOT NULL,
  driver_phone TEXT NOT NULL,
  licence_number TEXT NOT NULL,
  photo_urls TEXT NOT NULL DEFAULT '[]',
  verification_status TEXT NOT NULL DEFAULT 'pending' CHECK (verification_status IN ('pending','approved','rejected')),
  active INTEGER NOT NULL DEFAULT 1,
  created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bookings (
  id TEXT PRIMARY KEY,
  customer_id TEXT NOT NULL REFERENCES users(id),
  vehicle_id TEXT NOT NULL REFERENCES vehicles(id),
  pickup TEXT NOT NULL,
  destination TEXT NOT NULL,
  distance_km REAL NOT NULL CHECK (distance_km > 0),
  weight_tons REAL NOT NULL CHECK (weight_tons > 0),
  quoted_fare INTEGER NOT NULL CHECK (quoted_fare > 0),
  status TEXT NOT NULL DEFAULT 'requested' CHECK (status IN ('requested','accepted','rejected','in_transit','completed','cancelled')),
  payment_method TEXT NOT NULL DEFAULT 'cash' CHECK (payment_method IN ('cash','jazzcash','easypaisa','bank_transfer')),
  payment_reference TEXT,
  created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS empty_trips (
  id TEXT PRIMARY KEY,
  owner_id TEXT NOT NULL REFERENCES users(id),
  vehicle_id TEXT NOT NULL REFERENCES vehicles(id),
  origin TEXT NOT NULL,
  destination TEXT NOT NULL,
  departure_at TEXT NOT NULL,
  available_capacity_tons REAL NOT NULL CHECK (available_capacity_tons > 0),
  rate_type TEXT NOT NULL CHECK (rate_type IN ('per_km','per_ton','fixed')),
  rate_amount INTEGER NOT NULL CHECK (rate_amount > 0),
  contact_visible INTEGER NOT NULL DEFAULT 0 CHECK (contact_visible IN (0,1)),
  status TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active','booked','expired','cancelled')),
  expires_at TEXT NOT NULL,
  created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_vehicles_owner ON vehicles(owner_id);
CREATE INDEX IF NOT EXISTS idx_vehicles_search ON vehicles(vehicle_type, verification_status, active);
CREATE INDEX IF NOT EXISTS idx_bookings_customer ON bookings(customer_id, created_at);
CREATE INDEX IF NOT EXISTS idx_bookings_vehicle ON bookings(vehicle_id, created_at);
CREATE INDEX IF NOT EXISTS idx_empty_route ON empty_trips(origin, destination, status, departure_at);
