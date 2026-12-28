# Google Play Store Launch Kit — My Mastermind

> Ready to copy-paste directly into **Google Play Console**. Keep the title under 30 characters and avoid emojis, ALL CAPS, or promotional words ("Free", "Best", "#1") in metadata.

## 1. Store Listing Text (ASO Optimized)

- **App Title (13 / 30 chars):**
  `My Mastermind`

- **Short Description (77 / 80 chars):**
  `64 offline construction calculators, Crew QR cut sheets & Trade Academy labs.`

- **Full Description:**
  My Mastermind puts 64 offline-first construction calculators, blueprint planners, crew handoff tools, and trade school labs in one fast pocket app. Built for framers, concrete crews, roofers, electricians, estimators, remodelers, and CTE/trade school classrooms. The in-app language switcher covers the whole workspace in 11 languages, including calculator screens, Job Hub paperwork, Plans studios, and Academy labs.

  **64 Trade & Estimating Calculators**
  - Concrete slabs, footings, round piers, gravel, asphalt, pavers & rebar
  - Stud walls, floor joists (IRC Table R502.3.1), rafters, stairs & decking
  - Shingles, metal roofing, siding, drywall, tile, backsplash, flooring & paint
  - EMT conduit offsets, saddles, voltage-drop pocket sheet & electrical load
  - Fence runs with frost-depth options (including 42 in Michigan statewide frost)
  - Stair Stringer calculator with both IRC and Michigan MRC options
  - Build-a-House 7-phase planner, Pole Building studio & Landscaping layout
  - Unit & metric converter, board feet, volume, job costing & Profit Margin

  **Built for Jobsite Crews (Works Offline)**
  - Crew QR Cut Sheets: send cut lists phone-to-phone with zero cell signal
  - Spoken tape-measure math & hands-free Read-Next-Cut mode
  - Digital Level & Equal Spacer helper
  - Full 11-language UI (EN, ES, FR, DE, PT, VI, ZH, TL, PL, IT, JA): tool titles & subtitles, calculator labels and results, Job Hub, Plans, Academy, safety talks, quizzes & classroom labs — works offline
  - Cure & readiness timers (concrete, thinset, paint) with weather alerts
  - Daily OSHA/MIOSHA tailgate briefings with crew sign-offs

  **Built for Trade Schools & Contractors**
  - 6 classroom shop labs plus custom Teacher Assignment QR & PDF builder
  - Interactive X-Y algebra/slope graphing & Spot-the-Violation code drills
  - Stock-length lumber cut optimizer with kerf & waste tracking
  - Branded PDF quotes, change orders, warranties & photo proof logs

  **Transparent Pricing**
  All 64 calculators, House Studio, Digital Level, X-Y Lab, and Crew QR Scan are free to use. Upgrade to Mastermind Pro via Google Play:
  - Pro Monthly: $9.99/mo (auto-renews, cancel anytime)
  - Pro Yearly: $59.99/yr (save 50%, includes 1-month free trial, auto-renews)
  - Lifetime Unlock: $149.99 one-time payment (zero renewals)
  *(Google Play displays exact pricing in your local currency at checkout.)*

  *Note: Calculators and code checklists provide planning estimates and educational guidance, not stamped engineering. Always verify final specs with your local building department.*

---

## 2. Google Play Billing Products to Create

In **Google Play Console → Monetize → Products**, create these exact IDs:

| Product ID | Type | Price | Offer / Notes |
| --- | --- | --- | --- |
| `mastermind_pro_yearly` | Subscription | `$59.99 / yr` | Add **1-month free trial** offer (tag: `free-trial`) |
| `mastermind_pro_monthly` | Subscription | `$9.99 / mo` | Standard monthly auto-renewing base plan |
| `mastermind_pro_lifetime` | One-time In-app Product | `$149.99` | Non-consumable lifetime unlock |

---

## 3. Data Safety & Policy Quick Reference

- **Ads:** No (`Contains ads = No`)
- **Broad Storage Permissions:** None (uses Android Photo Picker / Camera)
- **Permissions Used:** `INTERNET`, `CAMERA` (optional QR/photo proofs), `POST_NOTIFICATIONS` (optional cure timers)
- **Privacy Policy URL:** Turn on GitHub Pages for `/docs`, then paste `https://<your-username>.github.io/<repo-name>/privacy.html`
- **Target Audience:** 18+ / Adults (professionals, contractors, apprentices, college/CTE students)

---

## 4. Launch Checklist (In Order)

1. Push this repo to GitHub using the **GitHub** button.
2. On GitHub, go to **Settings → Pages → Source: Deploy from a branch → Branch: `main` / Folder: `/docs` → Save**.
3. Wait 1–2 minutes and verify `https://<your-username>.github.io/<repo-name>/` and `/privacy.html` load cleanly.
4. **Payments & Security Verified:** Offline unlock-code bypass (`UnlockCodes.kt`) and its hardcoded secret have been removed—all Pro purchases go exclusively through Google Play Billing.
5. In Google Play Console, create the app (`com.aistudio.mymastermind.krmqvx`), paste the listing text above, add your Privacy Policy URL, create the 3 billing products, upload your signed release AAB, and run an **Internal Testing** pass on a real phone before promoting to Production.
