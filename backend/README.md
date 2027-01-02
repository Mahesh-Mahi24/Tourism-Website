# Incredible India — real booking API

Java 17 / Spring Boot API for first-party travel packages and partner-supplied hotels, cabs and experiences.

## Implemented in this first backend slice
- Customer registration and login with BCrypt password hashing and short-lived signed JWTs.
- Public catalogue for own packages and partner inventory, with hotel check-in/check-out and guest details plus cab pickup/drop-off/time details.
- Authenticated checkout: server-side price calculation, inventory reservation, booking creation and server-created Razorpay Order.
- Server-side Razorpay checkout signature verification.
- Signed webhook processing for captured/failed payment events.
- Customer booking history and ADMIN-only product and inventory management.
- PostgreSQL schema migration; Hibernate auto-DDL is disabled.

## Run locally
1. Install Java 17+, Maven 3.9+ and Docker.
2. From this directory run `docker compose up -d`.
3. Copy `.env.example` to `.env`; set a unique JWT secret and Razorpay Test Mode credentials.
4. Export those variables into your shell or IDE run configuration.
5. Run `mvn spring-boot:run`. Health endpoint: `GET http://localhost:8080/actuator/health`.

## API
- `POST /api/auth/register` — `{fullName,email,password}`; password minimum 12 characters.
- `POST /api/auth/login` — `{email,password}`.
- `GET /api/catalog/products`.
- `POST /api/bookings/checkout` — Bearer token; `{productId,quantity,travelDate}`. Hotel products additionally require `endDate`, `guestCount` and `contactPhone`; cab products require `pickupLocation`, `dropoffLocation`, `serviceTime` and `contactPhone`.
- `POST /api/bookings/verify-payment` — Bearer token; Razorpay Checkout response values.
- `GET /api/bookings/mine` — Bearer token.
- `POST /api/payments/razorpay/webhook` — configure this endpoint in Razorpay Dashboard.
- `GET /api/admin/products` and `POST /api/admin/products` — ADMIN role only.\n- `GET /api/admin/bookings` and `PATCH /api/admin/bookings/{reference}/partner-confirmation?confirmed=true` — ADMIN role only.\n- `PATCH /api/admin/bookings/{reference}/partner-confirmation?confirmed=true` — ADMIN role only; records the supplier confirmation after the operator has actually received it.

Never accept a payable amount from the browser. Do not fulfil from the browser callback alone. The checkout signature is verified server-side and the payment is fetched from Razorpay to confirm it is captured and belongs to the same order. Payment webhooks are signature-checked and deduplicated by event ID. Enable automatic payment capture in the Razorpay Dashboard and configure the payment.captured and payment.failed webhook events in Razorpay Test Mode before testing.

## Partner fulfilment boundary
Partner inventory is represented independently from first-party packages. Inventory is reserved under a database row lock, and partner reservations enter the `PARTNER_CONFIRMATION_REQUIRED` state. Webhook event IDs are stored in a dedicated idempotency ledger. A supplier API, commercial agreement and credentials are required before an automated hotel/transport supplier confirmation can be honestly offered. Until then, an operator must confirm the reservation with the supplier. Never tell a customer that a partner booking is confirmed by the supplier merely because payment was captured.

## Before public launch
Run the build and automated tests; add cancellation/refund workflows, email verification, password reset, audit trail, rate limiting/WAF, operational alerts, backups and restore drills. Use HTTPS, secret-manager storage, separate Test/Live Razorpay keys and a restricted production CORS origin. Grant the first ADMIN account through a controlled operations process; public registration always creates CUSTOMER.

This is a working integration foundation, not a declaration of production readiness. Do not enable Live Mode until test transactions, reconciliation, fulfilment, refunds and a security review pass.


## Local storefront integration
The sign-in/sign-up page now submits to the API. The short-lived bearer token is held in sessionStorage for this first multi-page integration; keep the frontend free of third-party scripts and deploy a strict Content Security Policy. Set window.TRAVEL_API_BASE before api-client.js in the HTML for the deployed API origin. Checkout/catalog methods are exposed as window.TravelAPI; the legacy destination modal still needs to be connected to product IDs and the checkout widget before customer-facing sales are enabled.

## First administrator
Public registration always creates a CUSTOMER. After creating your own verified operator account in a controlled environment, promote that account using a restricted database operation:
`UPDATE app_users SET role = 'ADMIN' WHERE email = 'your-verified-admin-email@example.com';`
Do not expose this operation through a public endpoint.
