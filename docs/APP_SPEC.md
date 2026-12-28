# StullGlaze (`stull-glaze`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #68 of 150 (Wave 3 · Position #8/30)
- **Package ID:** `com.northfield.stullglaze`
- **Google Play Title (`<= 30` chars):** `StullGlaze: Glaze UMF & Kiln`
- **Cluster & Pillar:** `A4` — Artisan Production, Culinary Business, CNC/Shop & Micro-Ag Operations (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `stull-glaze-qsq93`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `stull-glaze`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stull-glaze`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Editable glaze UMF chemistry, live Stull chart & kiln firing logs offline.
- **Competitor Gap Verified:** Pottery glaze apps on Play Store frustrate ceramicists with rigid, non-editable raw material oxide databases, opaque ceramic-chemistry jargon lacking plain-English tooltips, and recurring paywalls just to store studio glaze test tiles and kiln firing logs.
- **Primary ASO Keyword:** `pottery glaze calculator`
- **Secondary ASO Keywords:** `glaze umf stull chart`, `kiln cone firing log`, `ceramic glaze recipe app`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Interactive Stull Map XY Canvas & Firing Timeline Strip**
- **Design Archetype:** Kiln Stoneware & Ceramic Folio
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F3EE` · Dark Surface: `#1B1816`
  - Primary Accent: `#3A6EA5` · Secondary Accent: `#C45B3B`
- **Typography Pairing:** Newsreader (Editorial Headers) + Inter (Body) + JetBrains Mono (Oxide Molar Values) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Pinch/Pan Stull Unity Molecular Chart Canvas with live matte/gloss/crazing boundary overlays and dragged ingredient vector arrows
- **Native Android Superpower:** Android Photo Picker test-tile comparison strip & Share-Target for importing/exporting community glaze JSON/CSV recipes
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Ceramic chemistry Unity Molecular Formula (UMF) & kiln heat-work engine: converts batch recipe weight % across editable raw materials (feldspars, frits, silica, EPK, whiting, colorants) into molar equivalents normalized to RO+R2O = 1.00, computes SiO2:Al2O3 ratio, flux ratio (KNaO:RO), thermal expansion (COE), plots exact coordinates onto the Stull chart (matte/satin/gloss/craze zones), and logs multi-segment Orton cone ramp/hold kiln schedules.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline batch-to-UMF converter & live Stull chart plotter with zero login or ads
- Fully editable raw-material oxide database so local supplier substitutes work accurately
- Interactive Orton cone firing ramp logger & studio glaze test-tile photo archive
- Plain-text & CSV studio batch sheet export for 100g/5kg/10kg test buckets

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`stullglaze_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`stullglaze_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`stullglaze_pro_lifetime`): `$54.99`
- **Pro Features:**
- Gemini 2.5 Flash fired test-tile defect inspector & UMF SiO2/Al2O3 reformulation advisor
- Multi-device glaze binder & kiln firing sync via Google Sign-In & Cloud Firestore
- Studio glaze dossier & exhibition test-tile PDF binder export
- Side-by-side line-blend generator, multi-recipe UMF comparison & material cost tracker
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal fired test-tile photo & studio glaze notebook page analyzer via Gemini 2.5 Flash that diagnoses surface defects (crazing, pinholing, crawling, shivering) and suggests structured UMF SiO2/Al2O3 adjustment targets.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`glaze_recipes`, `custom_materials`, `kiln_firings`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-umf-stull-plot.yaml`
- `.maestro/02-custom-material-swap.yaml`
- `.maestro/03-pro-kiln-log-pdf.yaml`
