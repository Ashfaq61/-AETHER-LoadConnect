# MVP plan

1. Android prototype: booking, owner/driver and Empty Vehicles screens.
2. Backend: choose a free/self-hostable option after checking current limits; implement authentication, database, roles and audit log.
3. Admin review: verify registration, vehicle photos, legal capacity and driver/operator licence before activation.
4. Booking: show owner-set fare before confirmation; require a driver/operator; reject loads above verified capacity.
5. Empty return: route/date/type/capacity filters, owner edit/delete, expiry, and contact visibility only with explicit consent.
6. Payments: start with cash and manual JazzCash/Easypaisa/bank reconciliation. Merchant APIs only after approval and fee review.

All displayed rates in the prototype are sample values, not live quotes. No paid services should be enabled without the owner's approval.