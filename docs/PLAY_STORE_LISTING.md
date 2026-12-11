# Google Play Store Submission Kit — Bubble Shooter

Use this checklist and pre-written metadata when publishing **Bubble Shooter** (`com.bubbleshooter`) on **Google Play Console**.

---

## 1. Store Listing Metadata (Play Policy Compliant)

- **App Name (14 / 30 chars):** `Bubble Shooter`
- **Category:** `Games → Puzzle` (or `Games → Casual`)
- **Short Description (78 / 80 chars):**  
  `Pop bubbles across 120 cosmic levels with power-ups, daily quests & offline play`

- **Full Description:**
  > Aim, bounce, and pop your way through 120 handcrafted levels in Bubble Shooter!
  >
  > Travel across four vibrant worlds — Cosmic Night, Sunny Meadow, Twilight Glacier, and Magma Volcano — with smooth wall-bounce aiming, chain-reaction drops, and tactile arcade polish.
  >
  > **Key Features**
  > - **120 Levels & 4 Worlds:** Increasing challenge with 4 objective types — Clear Targets, Rescue Star Pets, Score Targets, and Clear All.
  > - **Precision Aiming & Wall Bounces:** Dotted trajectory guide, bubble swap, ceiling drop pressure, and floating cluster chain drops.
  > - **Tactical Power-Ups:** Dynamite Bomb, Rainbow Orb, Lava Fireball, Lightning Row, and Undo Move.
  > - **Daily Rewards & Quests:** 7-day login streak, Daily Challenge level, Daily Missions, and Lucky Spin wheel.
  > - **English & Urdu Support:** Switch instantly between English and اردو (Urdu) anytime in Settings.
  > - **100% Offline & Privacy-First:** No sign-in required, zero tracking, zero ads, and instant local progress saving.

---

## 2. Google Play Data Safety Form Answers

| Question | Answer |
| :--- | :--- |
| Does your app collect or share any of the required user data types? | **No** |
| Is all user data stored only on the device? | **Yes** (Room SQLite local database) |
| Does your app include third-party Ads / Analytics SDKs? | **No** |
| Does your app provide in-app data deletion? | **Yes** (`Settings → Delete All Progress & Data`) |
| Privacy Policy URL | Host `docs/PRIVACY_POLICY.md` on your website or any public HTTPS page (e.g., Notion, Carrd, Google Sites, or your domain) |

---

## 3. App Content & Policy Declarations

- **Target SDK / API Level:** `36` (Android 16 — meets & exceeds Google Play's API 35+ target requirement)
- **Permissions Declared:** None (0 dangerous permissions, 0 storage/media/location permissions)
- **Ads Declaration:** Select **"No, my app does not contain ads"**
- **In-App Purchases:** Virtual in-game currency only (no real-money billing in this release)
- **Content Rating (IARC):** Everyone / PEGI 3 (cartoon puzzle bubbles, no violence, no gambling, no user-generated content, no personal data sharing)
- **Large Screen & Foldable Support:** `android:resizeableActivity="true"`, edge-to-edge layout, predictive back enabled (`android:enableOnBackInvokedCallback="true"`), optional touchscreen feature for Chromebooks/tablets.

---

## 4. Building Your Signed Play Store App Bundle (.aab)

Google Play requires a signed **Android App Bundle (`.aab`)** rather than a raw APK:

```bash
KEYSTORE_PATH=my-upload-key.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
./gradlew :app:bundleRelease
```

Output bundle location:  
`app/build/outputs/bundle/release/app-release.aab`

---

## 5. Required Play Console Graphics Checklist

Before hitting **Submit for Review**, prepare these store assets in Play Console:
1. **App Icon (512 × 512 px PNG)** — matching the custom adaptive launcher icon
2. **Feature Graphic (1024 × 500 px PNG/JPG)**
3. **Phone Screenshots (minimum 2, recommended 4–8)** — Title, Levels Map, Gameplay, Shop
4. **7-inch & 10-inch Tablet Screenshots (recommended)** — for Play Store large-screen featuring
