# GRAM SETU — Online Multi-Category Marketplace

GRAM SETU is being developed as an online Indian marketplace for groceries, food, fashion, electronics, hardware, home, agriculture and other product categories.

## Delivery model
- **Quick delivery:** fulfilled from active local inventory for the destination PIN code.
- **Intercity delivery:** sourced from another city and dispatched through a courier integration, with courier-provided serviceability and ETA.
- A 24-hour delivery target is shown only when the selected courier lane supports that commitment. It is not a universal guarantee.

## Android app
- Demo phone login: any 4–8 digit OTP is accepted; no SMS and no Firebase Authentication.
- Online catalogue API with product-specific HTTPS image URLs.
- Google Maps SDK dependency and location permissions.
- Razorpay checkout SDK dependency; payment secrets remain on the backend.
- Android API base URL, Maps key and Razorpay public key are supplied through Gradle properties/environment variables.

## Backend
See [backend/README.md](backend/README.md). The Node.js API includes authenticated catalogue, PIN-code serviceability, order creation, Razorpay order/signature verification, Shiprocket shipment creation and tracking routes.

## Required deployment configuration
This repository intentionally contains no live secrets or customer credentials. Before production:
1. Configure Firestore service-account credentials for backend data storage only. Do not enable or configure Firebase Authentication.
2. Deploy `backend/` to a HTTPS Node 20 host and configure its environment variables from `backend/.env.example`.
3. Create Firestore collections and product/category/inventory data; upload distinct product/category images and store their HTTPS URLs.
4. Set `GRAMSETU_API_BASE_URL`, `MAPS_API_KEY` and `RAZORPAY_KEY_ID` in the Android build environment.
5. Configure a verified Shiprocket pickup warehouse, product package weights/dimensions, courier PIN serviceability and operational return/refund policies.
6. Run end-to-end tests with demo OTP, Firestore test data and Razorpay test mode before enabling live payments.

Never commit Firebase service-account JSON, Razorpay secrets, Shiprocket credentials or signing keys.
