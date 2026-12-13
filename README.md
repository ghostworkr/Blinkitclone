# GRAM SETU (ग्राम सेतु)

An Android neighbourhood-commerce application evolving from the existing Kotlin/XML MVVM project.

## Delivery model

- **Local Fast Delivery:** only locally stocked products should display a 30–60 minute estimate.
- **Next-Day Sourcing:** out-of-local-stock products are requested from suppliers and must show an estimate only after supplier confirmation. Do not represent a sourcing estimate as a guaranteed promise.

## Existing application modules

The current repository includes phone/OTP authentication screens, Home, Search, Categories, Profile, Orders, product adapters, a Room cart database, Firebase Realtime Database access and a Razorpay checkout SDK integration. The current codebase does not contain a separate admin application module despite the original upstream README claim.

## Build

Requirements: JDK 17 and Android SDK platform 35.

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

The application ID remains `com.sachin.blinkitclone` to avoid silently breaking existing Firebase Android app registrations and installed-app upgrade paths. A future ID migration to `in.gramsetu.app` must be treated as a new app identity and requires a new Firebase Android app registration.

## External configuration required

1. Add the correct Firebase `app/google-services.json` for this Android application. Without it, Firebase Authentication/Realtime Database-backed screens cannot be considered production-ready. Never commit private service-account credentials.
2. Add Razorpay key using Gradle property `RAZORPAY_KEY_ID` or environment variable of the same name. CI should store production values as GitHub Actions secrets. If absent, the checkout code skips payment collection and attempts to save an order through the existing Firebase backend. This is not an offline demo mode; the Firebase Android configuration and working database/auth setup are still required for that path.
3. Configure Firebase Realtime Database rules, OTP phone-auth providers, storage rules and production data.
4. Supplier onboarding, supplier confirmation callbacks, delivery partner integration and live location tracking require real service contracts and backend credentials.

## CI

GitHub Actions builds debug and release APKs and uploads both as workflow artifacts. The release APK produced by CI is unsigned unless a release keystore and signing secrets are configured. Do not distribute an unsigned release APK as a Play Store-ready signed release.

## Current limitations

- Firebase config is intentionally not fabricated; add the matching `google-services.json`.
- Payment is demo-only when no Razorpay key is supplied.
- The requested customer sourcing-request UI, supplier confirmation workflow and a separate admin application have not yet been implemented. The current product/order code is still the inherited Firebase flow.
- Local catalogue demo mode and offline sign-in/order persistence are not implemented; without Firebase configuration the app is not yet a runnable end-to-end demo.
