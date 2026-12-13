# GRAM SETU Online Marketplace API

This service is the trusted backend for the Android marketplace. It keeps payment secrets and courier credentials off the phone.

## Included API routes
- `GET /health`
- `GET /v1/products` and `GET /v1/categories` (Firestore catalogue)
- `POST /v1/delivery/quote` (PIN-code serviceability; local stock or Shiprocket courier)
- `POST /v1/orders` (authenticated order creation and server-side price lookup)
- `POST /v1/payments/create-order` and `POST /v1/payments/verify` (Razorpay server order and signature verification)
- `POST /v1/shipments/create` (Shiprocket intercity shipment creation)
- `GET /v1/orders/:id/tracking` (courier tracking)

## Deploy
1. Create a Firebase project; add Android app package `com.sachin.blinkitclone`; download `google-services.json` to `app/google-services.json`.
2. Enable Firebase Authentication > Phone, Firestore and Storage. Configure authorized SMS regions and billing/quotas as required by Firebase.
3. Create Firestore collections `products`, `categories`, `local_inventory`; seed each product with `name, categoryId, sellingPrice, mrp, imageUrls, active, fulfilmentType, weightKg`. Product images should be uploaded to Firebase Storage or a trusted CDN and referenced by HTTPS URLs.
4. Deploy the rules in `firestore.rules`.
5. Create Razorpay account and configure live keys. Keep the key secret only in backend environment variables.
6. Create Shiprocket account, verify pickup warehouse address/PIN, configure pickup location and credentials. Courier availability and actual delivery SLA are determined by courier PIN serviceability, not a guaranteed 24-hour promise.
7. Deploy this Node 20 service to a HTTPS host. Set all values from `.env.example` as secret environment variables. Never commit real secrets.
8. Set Android Gradle properties/environment: `GRAMSETU_API_BASE_URL`, `MAPS_API_KEY`, `RAZORPAY_KEY_ID`. Restrict the Maps key to this Android package and signing certificate.
9. Configure Firebase test numbers only for development. Production phone OTP must use real Firebase SMS verification.

## Fulfilment model
- Quick orders are assigned only when a local inventory node is active for the destination PIN code.
- Intercity orders require Shiprocket serviceability, valid pickup and delivery addresses, package dimensions and weight.
- A 24-hour target is an estimate only where the selected courier actually supports the lane. Do not promise same-day/next-day delivery outside the courier's committed ETA.
- Add seller onboarding, GST/KYC, returns, cancellation, refunds, tax invoices, inventory reservation, webhook signature validation and support operations before public launch.

## Security
- Firebase ID tokens are verified on protected routes.
- Prices are read from Firestore on the server; client-submitted prices are ignored.
- Razorpay secret and Shiprocket credentials are backend-only.
- Firestore client writes to catalogue and orders are denied.
