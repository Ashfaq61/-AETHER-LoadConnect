# AETHER LoadConnect

Android-first transport marketplace for Punjab, Pakistan: goods vehicles, heavy transport and construction machinery, with a dedicated empty-return-trip marketplace.

## Product scope
- Customer booking: pickup, destination, cargo weight, vehicle category and owner-based fare estimate.
- Owner/driver onboarding: owner-selected rate model, vehicle capacity, registration details and driver/operator licence.
- Vehicle approval before it appears in customer search.
- Empty return trips: route, departure, available capacity, owner-set rate and explicit consent before a driver phone number is shown.
- PKR pricing and Urdu/English-ready Android interface.
- Planned payment methods: cash, JazzCash, Easypaisa and bank transfer. Initial reconciliation is manual; no payment PIN/OTP is collected.

## Repository status
- `app/`: Android Jetpack Compose prototype with the refreshed modern UI. The current APK is a debug/test build.
- `backend/`: Cloudflare Workers + D1 API source and database schema for accounts, vehicles, bookings and empty-return trips. It is source code only until a Cloudflare D1 database is created, secrets are configured and the Worker is deployed.
- `docs/MVP-PLAN.md`: staged product plan.

## Setup
See [backend deployment instructions](backend/README.md) before attempting to connect real users. Do not commit secrets or credentials.

## Not production-ready yet
The API is not deployed or connected to the Android client. SMS OTP, secure document/photo uploads, live maps/distance routing, admin dashboard, merchant payment checkout, request throttling, backups, privacy/terms and a security review remain required before a public launch. Demo listings and fare values are not live offers.

Vehicle load limits must be verified from documents. Driver/operator is mandatory. Never request or store JazzCash/Easypaisa PINs, OTPs or account passwords. No paid service should be enabled without explicit approval.
