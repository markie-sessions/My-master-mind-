# My Mastermind — Construction Calculator, Blueprint Studio & Trade Academy (Android)

Native Android application (Kotlin + Jetpack Compose + Material 3) built for contractors, crews, homeowners, and college/trade classrooms (`markie-sessions/my-mastermind`) across **11 languages** (`EN, ES, FR, DE, PT, VI, ZH, TL, PL, IT, JA`). The language switcher localizes the full app UI offline: all 64 tool titles and subtitles, calculator labels/results/notes, Job Hub, Plans, Academy, and printable packets.

## Architecture & Role-Switchable 4-Tab Workspace
- **Role Switcher (`Builder & Crew` / `Homeowner` / `School & Math`)**: Adapts curated trade decks and entry flows cleanly without crowding the screen.
- **4 Clean Workspace Tabs (`Build`, `Plans`, `Job Hub`, `Academy`)**:
  - **Build**: 64 construction estimating, framing, MEP, concrete, finish, site & kitchen/bath tools with searchable instant jump and scale diagrams.
  - **Plans**: Interactive Design Studios (**Build-a-House 7-Phase Guided Mode** from footprint & permits through foundation, framing, roof/exterior, MEP rough-ins, interior finishes & final grading with rolling budget & photo log; **Customizable House Designer**; **Kitchen Cupboard Install Planner** with 54" wall ledger, stud X-marks & hardware takeoff; **Pole Building Studio**; **Landscaping Lot Studio**) with 1-tap sync straight to Project Basket & Crew QR.
  - **Job Hub**: Multi-project **Lumber-Yard Basket & Delivery Tracking**, **Full 25-Unit Price Book**, **11-Language Crew QR Cut Sheets & Voice Cuts**, **Labor, Progress Invoices, Client Signature Pad, 1-Tap Client Progress SMS, Closeout 1-Year Warranty & Lien Waiver PDF**, **AI Receipt Scanner & Voice Expense Tracker**, **Inspection Checklists, Photo Redline Markup & AI Pre-Inspection**, **Cure/Recoat Countdown Timers & 2-Min OSHA Morning Tailgate Safety Sign-Offs**, and **Opt-In Cloud Crew Sync** (Google Sign-In via Credential Manager + Firestore).
  - **Academy**: **Interactive X-Y Algebra & Geometry Lab**, **Interactive Blueprint Code Violation Drills**, **Multi-Student Roster & CSV Gradebook Export**, **Apprentice Shop Quizzes**, **Classroom QR Projection**, **Printable Student Worksheets & Instructor Answer Keys**, **Digital Level**, **Tape-Measure Math**, and **Pocket Trade Cheat Sheets**.
- **Jobsite Pulse Home-Screen Widget**: Glanceable 11-language Android widget showing active job name, address, materials on site, and Crew QR cut progress.

## Core Highlights
- **100% Offline-First Core**: Every calculator, Build-a-House planner, blueprint studio, X-Y math lab, Digital Level, and Crew QR workflow runs locally with zero mandatory login or cell signal.
- **Opt-In Cloud Crew Sync**: Users who want multi-device backup can optionally sign in with Google in **Job Hub -> Cloud Sync** to sync saved projects (baskets, delivery statuses, expenses, client info, invoices, crew logs, safety sign-offs, timers, signatures, Build-a-House plans) and Crew QR cut sheets via Firebase Firestore (`firestore.rules` strictly enforces owner-only access).
- **AI Jobsite Helpers (Firebase AI Logic)**: Snap-to-Checkoff Material Scanner, Quick-Add Materials parser, AI Receipt Photo Scanner, AI Pre-Inspection Field Photo Checker, and 11-Language Crew QR Cut Sheet Translator.
- **My Mastermind Pro (Google Play Billing)**:
  - Free tier includes all 64 calculators, Build-a-House mode, House Designer, Cupboard Planner, X-Y Math Lab, Code Violation Drills, Digital Level, Apprentice Drills, Student Worksheets, live Blueprint previews, Crew QR Scan, Saw Crew Cuts Checkoff, and starter job/photo storage forever.
  - Pro unlocks **11-Language Voice Cuts Mode**, **1D Stock Cut Optimizer**, **PDF Proposals / Change Orders / Progress Invoices / Closeout Warranty & Lien Waivers / Answer Keys / Photo Proof & Blueprint Packets** with **Company/School Letterhead & Embedded Client Signatures**, **Pinch-to-Zoom (`1×–6×`)**, and **Unlimited Jobs, Cut Sheets, Proof Photos & Receipts**.
  - Play Console SKUs & Pricing:
    - `mastermind_pro_yearly`: **$59.99 / yr** (with **1-Month Free Trial**)
    - `mastermind_pro_monthly`: **$9.99 / mo**
    - `mastermind_pro_lifetime`: **$149.99** (one-time lifetime unlock)
