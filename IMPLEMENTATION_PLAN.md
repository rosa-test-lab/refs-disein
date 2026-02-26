# Implementation Plan — refs-disein
> Pinterest-inspired Creative Gallery App for Android
> Based on research synthesis · Adjustments noted inline

---

## Adjustments vs. Research

### Removed
| Item | Reason |
|---|---|
| Firebase ML dynamic model download | Conflicts with offline-first goal; all TFLite models are bundled |
| Ktor as Retrofit alternative | Avoid dual network stacks; Retrofit is battle-tested on Android |
| Pinterest PDK (Android SDK) | Officially deprecated; replaced by custom OAuth + Retrofit REST calls |
| Analytics / Ads / Catalogs endpoints | Out of MVP scope for a creative gallery; reduces API approval burden |

### Added / Changed
| Item | Reason |
|---|---|
| Jetpack Compose + Material 3 | Modern declarative UI; research left the UI framework unspecified |
| Hilt (dependency injection) | Necessary for testable clean architecture; not in research |
| Paging 3 | Paginated loading of Pinterest boards/pins; prevents memory overhead |
| Coil (image loading) | Compose-native, disk-cache aware, replaces unspecified loader in research |
| WorkManager (sync scheduling) | Research mentions WorkManager but doesn't position it architecturally |
| Proto DataStore | Typed, coroutine-safe replacement for SharedPreferences for app settings |
| BiometricPrompt API | Explicit Android API for biometric lock mentioned only loosely in research |
| Image version chains | Adds structured versioning for portfolio progress tracking |
| Multi-feature package structure | Logical separation without full multi-module overhead at this stage |

---

## Target Audiences
- Visual artists (sketches, composition references)
- Nail art enthusiasts
- Clothing / fashion designers
- Hair stylists (color, texture, cut references)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin (100%) |
| UI | Jetpack Compose + Material 3 |
| Architecture | Clean Architecture — MVVM (Data / Domain / UI layers) |
| DI | Hilt |
| Networking | Retrofit 2 + OkHttp 4 + Moshi |
| Local Database | Room + SQLCipher (encrypted) |
| Image Loading | Coil 3 |
| ML / Classification | ML Kit Image Labeling + custom TFLite (bundled) |
| Background Sync | WorkManager |
| Preferences | Proto DataStore (settings) + EncryptedSharedPreferences (tokens) |
| Security | Android Keystore + EncryptedFile |
| Biometrics | BiometricPrompt API |
| Pagination | Paging 3 |
| Async | Kotlin Coroutines + Flow |
| Build | Gradle (Version Catalog — `libs.versions.toml`) |

---

## Package Structure

```
com.refsdesign/
├── core/
│   ├── data/           # Room, Retrofit, DataStore, WorkManager config
│   ├── domain/         # Shared entities, use-case base interfaces
│   ├── ui/             # Design system tokens, shared Compose components
│   └── security/       # Keystore helpers, BiometricManager wrapper
│
├── feature/
│   ├── gallery/        # Local image import, grid UI, category browsing
│   ├── classifier/     # ML Kit integration, TFLite model runner, label mapper
│   ├── pinterest/      # OAuth flow, Retrofit service, board/pin screens
│   ├── portfolio/      # Before-after, timeline, version chains, notes
│   └── settings/       # Privacy controls, offline/online toggle, export/delete
│
└── app/
    ├── MainActivity.kt
    ├── NavGraph.kt
    └── App.kt          # Hilt application entry point
```

---

## Category Taxonomy

```
Root
├── Art & Sketching
│   ├── Poses & Anatomy
│   ├── Composition
│   └── Shading & Technique
│
├── Nail Art
│   ├── Style        → Abstract · French · Geometric · Gradient · Marble · Minimalist
│   ├── Shape        → Almond · Oval · Square · Stiletto · Coffin
│   ├── Color Family → Nude · Red · Black · Pastel · Multi
│   └── Length       → Short · Medium · Long
│
├── Hair
│   ├── Color        → Blonde · Brunette · Redhead · Multicolor
│   ├── Style        → Straight · Wavy · Curly · Protective
│   ├── Technique    → Ombré · Balayage · Highlights · Solid
│   └── Length       → Short · Medium · Long
│
├── Clothing & Fashion
│   ├── Garment      → Top · Dress · Pants · Outerwear · Accessories
│   ├── Pattern      → Floral · Plaid · Solid · Graphic
│   ├── Aesthetic    → Casual · Formal · Streetwear · Vintage · Y2K
│   └── Season       → Spring/Summer · Fall/Winter
│
└── Uncategorized   ← fallback when ML confidence < threshold
```

Multi-tag support: one image can hold tags from multiple leaf nodes
(e.g., `Hair > Balayage` + `Hair > Brunette`).

---

## Implementation Phases

---

### Phase 0 — Project Bootstrap

**Goal:** Working Android project, CI-ready.

- [ ] Create Android project (minSdk 26, targetSdk 35)
- [ ] Configure `libs.versions.toml` version catalog
- [ ] Add all base Gradle dependencies (Compose BOM, Hilt, Room, Retrofit, Coil, WorkManager, ML Kit, Paging 3, SQLCipher, BiometricPrompt)
- [ ] Set up `.gitignore` entries for `local.properties`, `google-services.json`, keystore files
- [ ] Add `google-services.json` placeholder (ML Kit baseline model)
- [ ] Create `App.kt` with `@HiltAndroidApp`
- [ ] Scaffold `NavGraph.kt` with placeholder destinations
- [ ] Confirm project builds and empty Compose preview renders

**Deliverable:** Compilable skeleton app on device/emulator.

---

### Phase 1 — Core Architecture & DI

**Goal:** Establish the data / domain / UI layer contracts.

- [ ] Define base `UseCase<In, Out>` interface in `core/domain`
- [ ] Create `AppDatabase` (Room) with `@Database` annotation (empty, no entities yet)
- [ ] Configure SQLCipher passphrase derivation via Android Keystore in `core/security/DatabaseKeyManager`
- [ ] Set up Hilt modules:
  - `DatabaseModule` — provides `AppDatabase`, DAOs
  - `NetworkModule` — provides `OkHttpClient`, `Retrofit`, API services
  - `StorageModule` — provides `EncryptedSharedPreferences`, `DataStore`
- [ ] Create `ConnectivityObserver` (Flow-based network state) in `core/data`
- [ ] Add Proto DataStore schema for `UserPreferences` (offline mode toggle, theme, biometric lock enabled)

**Deliverable:** DI graph compiles; Room database opens with SQLCipher encryption.

---

### Phase 2 — Local Gallery & Database

**Goal:** Users can import images from device storage; metadata persists locally.

**Database entities:**
```kotlin
@Entity ImageEntity(id, filePath, thumbnailPath, importedAt, categoryId, isFlagged)
@Entity CategoryEntity(id, name, parentId, mlLabel)
@Entity TagEntity(id, imageId, categoryLeafId)
@Entity PortfolioVersionEntity(id, imageId, versionNumber, note, createdAt)
```

**Tasks:**
- [ ] Define and migrate the entities above in Room
- [ ] Implement `GalleryRepository` (local-only at this phase)
  - `importImage(uri)` — copy to app-private storage, generate thumbnail, insert `ImageEntity`
  - `getImages(categoryFilter)` — returns `Flow<PagingData<ImageEntity>>` via Paging 3
  - `deleteImage(id)` — removes file and DB entry
- [ ] Build `GalleryViewModel` + `GalleryScreen` (Compose staggered grid)
- [ ] Add camera capture intent + `ActivityResultContracts.TakePicture`
- [ ] Add storage picker (`ActivityResultContracts.GetMultipleContents`)
- [ ] Handle runtime permissions (camera, media) with Accompanist Permissions

**Deliverable:** Users can import, view, and delete local images in a category grid.

---

### Phase 3 — ML Classification

**Goal:** Imported images are auto-categorized; users can override.

**Model strategy:**
- **Base**: ML Kit Image Labeling with bundled base model (400+ labels, offline)
- **Custom Layer 1**: Bundled TFLite model fine-tuned on nail art dataset (Roboflow `nails_all`)
- **Custom Layer 2**: Bundled TFLite model for hair color/style classification
- **Custom Layer 3**: Bundled TFLite model for fashion garment/pattern classification

All three custom models are bundled in the APK. No runtime model downloads required.
Optional update path: check for model updates on Wi-Fi only via WorkManager (non-blocking).

**Tasks:**
- [ ] Create `ClassifierService` in `feature/classifier`:
  - `classifyImage(bitmap): List<LabelResult>` — runs ML Kit labeling
  - `runCustomModel(modelName, bitmap): List<LabelResult>` — runs TFLite interpreter
  - `mapToCategory(labels): CategoryEntity` — applies taxonomy mapping logic
- [ ] Define label→category mapping table (JSON config bundled as asset)
- [ ] Set confidence threshold constant (default `0.65f`); below threshold → `Uncategorized`
- [ ] Wire classification into `GalleryRepository.importImage()` — runs after file copy
- [ ] Expose `ClassifierViewModel` with progress state for batch re-classification
- [ ] Add `EditCategoryBottomSheet` — allows manual category override, persisted to DB

**Deliverable:** Images auto-classified on import; user can correct misclassifications.

---

### Phase 4 — Category UI & Browsing

**Goal:** Full browsable taxonomy; search and multi-tag filtering.

- [ ] Build `CategoryTreeScreen` — expandable tree of main categories and subcategories
- [ ] Build `CategoryDetailScreen` — grid of images for selected category, filterable by leaf tags
- [ ] Implement multi-tag filter chip row (AND/OR logic toggle)
- [ ] Add full-text search over `ImageEntity` tags via Room FTS4 virtual table
- [ ] Add sort options: by import date, by category, by user rating (1–5 stars, stored in `ImageEntity`)
- [ ] Build `ImageDetailScreen` — full-screen view, tag chips, edit button, share/export action

**Deliverable:** Rich browsable gallery with search, filter, and sorting.

---

### Phase 5 — Pinterest OAuth & API Integration

**Goal:** Users can authenticate with Pinterest and sync boards/pins as inspiration references.

**API scope (v5 REST):**
- `GET /v5/user_account` — profile info
- `GET /v5/boards` — list user boards (paginated)
- `GET /v5/boards/{board_id}/pins` — list pins on a board (paginated)
- `POST /v5/pins` — create a pin from an in-app image
- `POST /v5/boards` — create a new board

**Tasks:**
- [ ] Register app on Pinterest Developer Portal; obtain `client_id`, `client_secret`
- [ ] Implement `PinterestAuthManager`:
  - Build authorization URL with PKCE (`code_challenge`, `code_verifier`)
  - Open Chrome Custom Tab for OAuth consent screen
  - Handle deep-link callback (`refs-design://oauth/callback`)
  - Exchange auth code for access + refresh tokens
  - Store tokens in `EncryptedSharedPreferences` via Keystore-backed key
- [ ] Create `PinterestApiService` (Retrofit interface) with the endpoints above
- [ ] Implement `PinterestRepository`:
  - `getBoards()` — `Flow<PagingData<BoardDto>>`
  - `getPins(boardId)` — `Flow<PagingData<PinDto>>`
  - `createPin(imageEntity, boardId)` — upload and post
  - Token refresh interceptor in `OkHttpClient`
- [ ] Build `PinterestBoardsScreen` and `PinterestPinsScreen` (Compose + Paging 3 + Coil)
- [ ] Build `PinToScreenSheet` — select board, add title/description, confirm post
- [ ] Add offline guard: queue API write operations locally; flush via WorkManager on reconnect

**Deliverable:** Users browse Pinterest inspiration and publish in-app images as pins.

---

### Phase 6 — Portfolio & Progress Tracking

**Goal:** Users track creative improvement over time with versioned images and comparisons.

**Version chains:** A portfolio item groups multiple versions of the same subject
(e.g., three photos of nail work taken across different weeks).

- [ ] Build `PortfolioScreen` — list of portfolio items with cover image + version count
- [ ] Implement `PortfolioRepository`:
  - `createPortfolioItem(title, category)` — creates a named item
  - `addVersion(portfolioItemId, imageId, note)` — appends a version to the chain
  - `getVersionTimeline(portfolioItemId)` — ordered `Flow<List<PortfolioVersionEntity>>`
- [ ] Build `TimelineScreen` — chronological strip with image thumbnails + notes; tap to expand
- [ ] Build `BeforeAfterScreen`:
  - Horizontal slider to reveal before/after on the same canvas
  - Pinch-to-zoom on both sides independently
  - Export comparison as a single merged JPEG to app storage
- [ ] Add star/rating per version (1–5), stored in `PortfolioVersionEntity`
- [ ] Build `ProgressNoteSheet` — add free-text notes, materials used, technique tags per version

**Deliverable:** Users build visual portfolios with timelines and before/after comparisons.

---

### Phase 7 — Offline-First Sync

**Goal:** App is fully functional offline; syncs to Pinterest when connectivity returns.

**Architecture:**
```
UI → ViewModel → UseCase → Repository
                                ├── LocalDataSource  (Room — source of truth)
                                └── RemoteDataSource (Pinterest API — sync target)
```

- [ ] `SyncWorker` (WorkManager `CoroutineWorker`):
  - Triggered by `NetworkConstraint.CONNECTED`
  - Reads pending write operations from a `SyncQueueEntity` table
  - Executes queued API calls in order; marks each as complete or failed
  - Exponential back-off on failure (built into WorkManager)
- [ ] `SyncQueueEntity(id, operation, payload, retryCount, status)`
- [ ] Enqueue sync jobs on app start and when network becomes available (`ConnectivityObserver`)
- [ ] Display sync status indicator in `GalleryScreen` top bar (syncing / synced / offline)
- [ ] Fetch-and-cache Pinterest boards/pins into local Room tables for offline browsing
- [ ] Conflict policy: local write wins; remote state is considered inspiration-only (read-mostly)

**Deliverable:** App works fully without internet; syncs transparently when online.

---

### Phase 8 — Privacy & Security Layer

**Goal:** User data is encrypted at rest; sensitive areas are biometric-gated.

- [ ] `DatabaseKeyManager` (Phase 1 stub) — finalize Keystore key generation, AES-256 passphrase derivation for SQLCipher
- [ ] Encrypt image files at write time using `EncryptedFile` (Jetpack Security); decrypt at read time via Coil custom fetcher
- [ ] `BiometricGateScreen` — shown before accessing Portfolio and Settings; uses `BiometricPrompt` with `CryptoObject`
- [ ] `PrivacySettingsScreen`:
  - Toggle: biometric lock on/off
  - Toggle: offline-only mode (disables all Pinterest API calls)
  - Action: export all data as ZIP (images + JSON metadata)
  - Action: delete all data (wipes DB + image files)
- [ ] Flag images as "Private" — excluded from Pinterest publish actions and export by default
- [ ] Ensure no plaintext credentials, tokens, or image paths appear in logs or crash reports
- [ ] Add network security config (`network_security_config.xml`) — HTTPS-only, certificate pinning for Pinterest API host

**Deliverable:** Data encrypted at rest; biometric lock on sensitive screens; data export and wipe available.

---

### Phase 9 — Polish, Testing & Release Prep

**Goal:** Production-quality app ready for internal testing.

**UI Polish:**
- [ ] Material 3 dynamic color theming (Android 12+) with static fallback palette
- [ ] Adaptive layouts for tablets (two-pane: category tree | grid)
- [ ] Animated transitions between screens (shared element for image detail)
- [ ] Empty-state illustrations for each main section
- [ ] Loading shimmer placeholders while Paging 3 loads

**Testing:**
- [ ] Unit tests for `ClassifierService` label-mapping logic
- [ ] Unit tests for `SyncWorker` queue processing
- [ ] Unit tests for `PinterestAuthManager` PKCE flow
- [ ] Integration tests for `GalleryRepository` with in-memory Room DB
- [ ] UI tests (Compose testing API) for `GalleryScreen`, `BeforeAfterScreen`

**Release:**
- [ ] Proguard / R8 rules for Retrofit, Moshi, Room, ML Kit
- [ ] `play-integrity` API check stub (for future Play Store release)
- [ ] Privacy policy page (WebView) — required by Pinterest API approval
- [ ] Prepare Play Store listing assets (screenshots per category, feature graphic)

**Deliverable:** App passes internal QA; ready to submit to Pinterest for Standard API access.

---

## Risk Register

| Risk | Mitigation |
|---|---|
| Pinterest API approval denied | App is fully functional offline-only; Pinterest is additive, not core |
| Custom TFLite model accuracy < 65% | Fall back to ML Kit base labels; surface manual override prominently |
| SQLCipher passphrase lost on device wipe | Passphrase derived from Keystore key (wiped with device intentionally); no recovery needed |
| APK size bloat from 3 bundled TFLite models | Use ML Model Binding + `delivery { installTime { } }` in App Bundle to lazy-install models |
| Pinterest token expiry mid-sync | Token refresh interceptor handles 401s silently; queue retries automatically |

---

## Open Questions

1. **Custom model training data** — Do we source the Roboflow nail/hair datasets directly, or collect and label proprietary data for better accuracy?
2. **Multi-user support** — Is this a single-user local app, or will there be cloud accounts beyond Pinterest?
3. **Minimum Android version** — minSdk 26 (Android 8.0) assumed. Lower if broader device coverage is needed; higher if we want to drop legacy encryption paths.
4. **App name / package ID** — `com.refsdesign` assumed; confirm before Play Store registration.

---

*Last updated: 2026-02-26*
