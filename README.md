# AETHER LoadConnect

Android-first MVP starter for a Punjab-wide loading vehicle and construction machinery marketplace.

## MVP scope
- Customer booking with pickup, destination, cargo weight, vehicle category and indicative fare.
- Owner/driver vehicle registration with owner-defined rates and declared capacity.
- Dedicated **Empty Vehicles** return-trip listings.
- PKR pricing; Urdu/English-ready structure.
- Admin approval required before a vehicle can accept bookings.

## Current status
Prototype only. No live backend, maps/route API, SMS OTP, payment gateway, admin authentication or production booking flow is connected. Sample fares/listings are illustrative and not live offers.

## Safety
Verify capacity from vehicle documents. A driver/operator is mandatory. Never request or store payment PINs, OTPs or account passwords. Start with cash/manual payment reconciliation; integrate merchant APIs only after approval and fee review.