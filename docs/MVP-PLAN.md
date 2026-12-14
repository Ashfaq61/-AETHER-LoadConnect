# MVP implementation plan and status

## Implemented in repository
1. Android Jetpack Compose prototype with refreshed modern booking, Empty Return and owner/driver screens.
2. Cloudflare Workers + D1 backend source scaffold.
3. D1 schema for accounts, vehicles, bookings and empty-return listings.
4. API routes for registration/login, owner vehicle submission, approval, booking creation/status, empty-return search/publish/cancel.
5. API rejects loads above registered vehicle capacity; calculates fare from the owner's per-km, per-ton or fixed rate model.
6. Empty-return phone contact is returned only when the owner explicitly consents; listings have an expiry timestamp.
7. Documentation for free-tier-first backend setup.

## Still required before real users can use it
1. Create the Cloudflare D1 database, configure unique `JWT_SECRET` and `ADMIN_KEY`, apply schema and deploy Worker. Check free-tier quotas; do not upgrade or incur charges without approval.
2. Connect Android screens to the deployed API and add account/session UI.
3. Add secure vehicle document/photo upload and admin review dashboard.
4. Add route/distance lookup and a transparent fare quote using the selected owner's rate.
5. Add Urdu/English localization and accessibility checks.
6. Add customer/owner booking notifications and robust booking state transitions.
7. Add manual payment receipt/reference workflow. JazzCash/Easypaisa merchant checkout only after merchant approval and fee review.
8. Add SMS OTP only if a genuinely free, reliable and compliant option is available; otherwise disclose password-based login limitations.
9. Add privacy policy, terms, abuse prevention, rate limiting, backups, monitoring and independent security review.
10. Test on real Android devices, then prepare a signed release APK. Current artifact is debug-only.

## Launch rules
- Punjab-first rollout.
- Driver/operator required for every booking.
- Vehicle capacity must be checked against registration/fitness documents.
- Never expose a driver's phone number for empty trips unless the owner explicitly opts in.
- Owner can cancel listings; expired listings must disappear from public search.
- No paid APIs, hosting plans, subscriptions or credits without explicit approval.
- Never collect JazzCash/Easypaisa PINs, OTPs or account passwords.
