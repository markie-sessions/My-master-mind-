# My Mastermind — Construction Calculator & Blueprint Studio (Android)

Native Android application (Kotlin + Jetpack Compose + Material 3) rewritten from `markie-sessions/my-mastermind`.

## Features
- **61 Construction Estimating & Jobsite Tools** across 17 trade categories plus an All-Tools view:
  - Concrete (including Sonotubes, Round Slabs & Arches), Fence, Landscaping, Framing (including Square-Up 3-4-5 & Gable Rake Wall), Flooring, Finish Work, Kitchen & Bath, Pole Barn, Roof & Shell (including Hip, Valley & Jack Rafters), Site & Deck (including Laser Transit Grade & Cut/Fill Sheet), MEP (including Conduit Offset, 3-Point Saddle & 90° Stub-Up), Budget, Quote Check, Project Basket, Crew QR, Field Kit, and Bid & Pro
- **Field Kit & Daily Jobsite Stress-Savers**:
  - **Digital Level, Plumb & Roof Pitch Finder**: Real accelerometer/gravity sensor bubble level, `x/12` pitch reader, `%` grade, Hold/Freeze, Tare/Zero match, and dead-level haptic feedback
  - **Pre-Cover Photo Proof & Timestamp Job Log**: Snap or import timestamped jobsite photos (`Pre-Pour`, `Pre-Cover`, `Rough-In`, `Final`), add inspection notes, store locally per job, and export a **Company-Letterhead Photo Proof PDF** (Pro)
  - **Conduit Offset, 3-Point Saddle & 90° Stub-Up Calculator**: Exact bending marks, shrink deductions, take-up offsets, scale bending diagram, and 1-tap Crew QR bend sheet export
  - **Laser Transit Grade & Cut/Fill Sheet**: Benchmark rod comparison across pad stations with instant Cut/Fill inches, cubic yards, crushed base tons, and elevation map
  - **Tape-Measure Math & Equal Spacer**: Add/subtract/multiply/divide feet-inches to `1/16"`, plus an equal-spacing divider for balusters, shelves, and lights with Crew QR export
  - **Inspection & Punch-List Sign-Off Checklists**: Pre-Pour Concrete, Framing & Pre-Cover, Deck Safety & Footings, Rough-In MEP, and Final Punch List phases with custom items and printable Pro Sign-Off PDFs
  - **Receipt & Job Profit Tracker**: Log yard receipts, subs, dump/fuel, and rentals against each project's quoted bid for live **Profit Pulse** ($ remaining & margin %)
  - **Unit & Metric Converter**, **Pocket Trade Cheat Sheets**, and **Keep Screen Awake** toggle in the header
- **AI Jobsite Helpers (Firebase AI Logic)**:
  - **Snap-to-Checkoff Material Scanner**: Take a photo or pick a yard load / material spread photo to automatically match and check off items inside your Project Basket (Single Item Snap or Full Spread Batch Scan with 1-tap Undo)
  - **Speak / Type Quick-Add to Basket**: Zero-permission voice dictation or shorthand job notes parsed into structured material line items inside Project Basket
  - **Bilingual Foreman ↔ Saw-Crew Translator (EN ↔ ES)**: 1-tap cut sheet translation between English and Spanish inside Crew QR
- **Interactive Scale Diagrams & Blueprint Studio**:
  - Live Android Canvas drawings for slabs, footings, round piers, arches, walls, rake walls, framing, hip/valley plans, stairs, trusses, decks, conduit bends, grade pads, driveways, and full Pole Building / House / Landscaping Blueprint Packets
- **Crew QR & Stock-Length Cut Optimizer**:
  - Generate an offline QR code directly from any calculator or Blueprint Studio packet (including printed PDF blueprints)
  - Automatic 1D stock-length cut optimizer packs every cut into standard 8', 10', 12', and 16' lumber with saw kerf and waste percentage
  - Saw-crew phone snaps the QR code with live CameraX + ML Kit scanning (or zero-permission Photo Picker) to receive exact cut lengths, angles, instructions, and tap-to-check progress — 100% offline in dead zones
- **Multiple Saved Projects, Custom Price Book, Customer Quote & Change-Order PDF**:
  - Offline DataStore persistence for saved jobs, custom unit pricing, formatted material lists, and clean client-facing Quote & Change-Order PDFs with markup/burden hidden
- **My Mastermind Pro (Google Play Billing)**:
  - Free tier includes all 61 calculators, Digital Level & Pitch Finder, live Blueprint previews, **📷 Scan Foreman QR**, **🪚 Saw Crew Cuts Checkoff**, **🛒 Lumber-Yard Cart & Snap-to-Checkoff**, up to 3 Pre-Cover Proof photos per job, and starter project/cut/expense storage forever
  - Pro unlocks **🔊 Hands-Free "Read Next Cut" Voice Mode**, **📏 1D Stock-Length Cut Optimizer**, **📄 Customer Quotes, Change Orders, Sign-Offs, Photo Proof & Blueprint PDFs** with **🏢 Company Letterhead**, **🔍 Pinch-to-Zoom Blueprint Inspector (`1×–6×`)**, and **🗂️ Unlimited Saved Jobs, Cut Sheets, Proof Photos & Receipt Tracking**
  - Play Console product IDs: `mastermind_pro_yearly` (subscriptions w/ 1–2 mo free trial offer), `mastermind_pro_monthly`, and `mastermind_pro_lifetime` (one-time unlock)
