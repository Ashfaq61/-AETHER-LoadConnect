# LoadConnect API (Cloudflare Workers + D1)

This backend is designed for the free-tier-first AETHER LoadConnect MVP. It does not require Firebase.

## Included API

- Phone/password account registration and login (roles: customer, owner).
- Owner vehicle submission; vehicles stay pending until admin approval.
- Public search exposes only approved active vehicles and rate/capacity data.
- Customer booking requests; the API calculates fare from the owner's selected rate model and rejects loads above verified capacity.
- Owner booking list and accept/reject/in-transit/completed status updates.
- Empty return trip publishing, route search, owner cancellation and automatic expiry.
- Driver phone is returned on an empty-trip result only when the owner explicitly sets `contact_visible: true`.
- Payment method selection and reference storage for manual reconciliation. No payment is collected by this API.

## Create the free-tier D1 database

Install Wrangler locally, sign in to your Cloudflare account, then from the `backend` directory:

```bash
npx wrangler d1 create loadconnect
```

Copy the returned database ID into `wrangler.toml` in place of `REPLACE_WITH_CLOUDFLARE_D1_DATABASE_ID`.

Apply the schema:

```bash
npx wrangler d1 execute loadconnect --file=./schema.sql
```

Set secrets (use unique random values; do not commit them):

```bash
npx wrangler secret put JWT_SECRET
npx wrangler secret put ADMIN_KEY
```

Deploy:

```bash
npx wrangler deploy
```

The API health check is `https://YOUR-WORKER.workers.dev/health`.

## Main routes

| Method | Route | Purpose |
|---|---|---|
| POST | /api/auth/register | Create customer or owner account |
| POST | /api/auth/login | Sign in |
| GET | /api/vehicles | Search approved vehicles |
| POST | /api/vehicles | Owner submits vehicle for review |
| POST | /api/bookings | Customer requests a booking |
| GET | /api/bookings | Customer or owner sees bookings |
| PATCH | /api/bookings/{id}/status | Owner updates booking status |
| POST | /api/empty-trips | Owner publishes empty return |
| GET | /api/empty-trips | Search active empty returns |
| GET | /api/empty-trips/mine | Owner sees own listings |
| DELETE | /api/empty-trips/{id} | Owner cancels own listing |
| PATCH | /api/admin/vehicles/{id}/approval | Admin approves/rejects vehicle |

Authenticated routes use `Authorization: Bearer <token>`. Admin approval uses `x-admin-key: <ADMIN_KEY>`.

## Important launch limitations

- SMS OTP is not included. SMS delivery usually requires an approved provider and may cost money. Passwords are PBKDF2-hashed; use strong passwords and protect account recovery.
- Driver licence, registration documents and photos need a secure upload/review workflow before public launch. The initial API stores metadata only.
- Payment methods are recorded for manual reconciliation. JazzCash/Easypaisa merchant checkout needs merchant credentials and provider approval; do not collect PINs or OTPs in this app.
- Add request throttling, audit logs, privacy policy, terms, backups, admin dashboard, production CORS allow-list and independent security review before public production use.
- Cloudflare free-tier quotas and availability can change. Check the current account limits before launch; do not enable a paid plan without approval.
