# GRAM SETU (ग्राम सेतु) — Offline Shopping Demo

GRAM SETU is a fully offline Android shopping demonstration built from this existing Kotlin/XML Android repository.

## Demo catalogue
The app includes 160 sample listings across fruits and vegetables, dairy, grocery, snacks, home care, bakery, electronics, appliances, fashion, hardware, agriculture, furniture, kitchen, baby and pet categories. Prices and descriptions are illustrative demo data.

## Demo behaviour
- Search and category filtering
- Local catalogue with bundled drawable imagery
- Local-stock items show a 30–60 minute demo estimate
- Sourced items show a Next-Day demo estimate
- Local cart, wishlist, sample checkout and sample order history
- Data saved only on the device using SharedPreferences
- No account registration, Firebase, Supabase, payment gateway, supplier API or real delivery service is used by the launcher demo.

## Build
Requires JDK 17 and Android SDK platform 35:
```bash
./gradlew assembleDebug
./gradlew assembleRelease
```
GitHub Actions uploads debug and unsigned release APK artifacts. A signed Play Store release requires a release keystore and signing configuration.

## Important demo notice
All catalogue products, prices, discounts, inventory and delivery estimates are sample content. Checkout creates a local demo order only. No money is collected, and no real product is dispatched.

## Existing project files
Inherited Blinkit-derived source files remain in the repository for reference, but are not launched by the GRAM SETU offline demo. The manifest launches only OfflineDemoActivity. Firebase and Razorpay dependencies are removed from the app module.
