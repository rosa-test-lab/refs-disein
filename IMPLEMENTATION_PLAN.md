# Implementation Plan — refs-disein
> refern.app-inspired Creative Reference Manager for Android
> Based on refern.app concepts: Infinite canvas, local-first, hierarchical tagging.

---

## Adjustments vs. Original Research

### Removed
| Item | Reason |
|---|---|
| Pinterest API / Sync | Pivot to refern.app model: completely offline, no social noise, no feed. |
| Cloud Sync / WorkManager | refern.app saves data in a single JSON file locally; reading files in-place. |
| Firebase ML / Dynamic Models | Kept ML offline-only if used, but secondary to manual rich organization. |

### Added / Changed
| Item | Reason |
|---|---|
| In-place File Reading | Workspace is a normal folder on the device (via Storage Access Framework). |
| Single JSON Metadata | All tags, ratings, and canvas data stored as a single JSON file in the workspace. |
| Infinite Canvas | Unbounded space for moodboarding with layers, text, and grouping. |
| Hierarchical Tags | Nest tags, link related tags, color-code categories instead of flat tags. |
| Jetpack Compose + Material 3 | Modern declarative UI for complex canvas and gallery interactions. |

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
| UI | Jetpack Compose + Material 3 (Canvas API for Infinite Canvas) |
| Architecture | Clean Architecture — MVVM (Data / Domain / UI layers) |
| DI | Hilt |
| Local Storage | Single JSON file (Moshi/Kotlinx.serialization) + Scoped Storage (DocumentFile) |
| Search Index | Room DB (in-memory or local cache) for fast FTS4 text search over JSON data |
| Image Loading | Coil 3 |
| ML / Classification | ML Kit Image Labeling (Bundled, Optional) |
| Async | Kotlin Coroutines + Flow |
| Build | Gradle (Version Catalog — `libs.versions.toml`) |

---

## Package Structure

```
com.refsdesign/
├── core/
│   ├── data/           # JSON parser, Storage Access Framework helpers, Room cache
│   ├── domain/         # Entities (Image, Tag, CanvasItem), UseCases
│   └── ui/             # Design system tokens, shared Compose components
│
├── feature/
│   ├── gallery/        # Folder browser, staggered grid, smart folders, batch edit
│   ├── canvas/         # Infinite canvas, pan/zoom, layers, text nodes, properties panel
│   ├── taxonomy/       # Hierarchical tags, linked tags, color groups
│   └── settings/       # Workspace selection, app preferences
│
└── app/
    ├── MainActivity.kt
    ├── NavGraph.kt
    └── App.kt          # Hilt application entry point
```

---

## Core Data Model (Saved as `workspace.json`)

Metadata attached to each image:
- `Rating` (1-5 stars)
- `Favourite` (Boolean)
- `NSFW` (Boolean)
- `Color label`
- `Name`, `Description`, `Rich notes`
- `Creator`, `Source name`, `Source URL`
- `Tags` (Array of IDs referencing Hierarchical tags)

Tags structure:
- Support for parent-child trees
- Named sets (Groups)
- Color-coded categories
- Linked tags

---

## Implementation Phases

---

### Phase 0 — Project Bootstrap

**Goal:** Working Android project, CI-ready.

- [ ] Create Android project (minSdk 26, targetSdk 35)
- [ ] Configure `libs.versions.toml` version catalog
- [ ] Add all base Gradle dependencies (Compose BOM, Hilt, Room, Coil, Serialization)
- [ ] Set up `.gitignore`
- [ ] Create `App.kt` with `@HiltAndroidApp`
- [ ] Scaffold `NavGraph.kt` with placeholder destinations
- [ ] Confirm project builds and empty Compose preview renders

**Deliverable:** Compilable skeleton app on device/emulator.

---

### Phase 1 — Core Architecture & Storage Access

**Goal:** App can select a local folder workspace and read/write the JSON file.

- [ ] Implement `Storage Access Framework` intent (`ACTION_OPEN_DOCUMENT_TREE`) to select a workspace directory.
- [ ] Create `WorkspaceRepository` to parse and serialize `workspace.json`.
- [ ] Sync JSON metadata into a local Room database cache for fast querying.
- [ ] Create basic `ImageLoader` leveraging Coil that works with `DocumentFile` URIs.

**Deliverable:** App reads local images in place without duplicating them, and initializes JSON metadata.

---

### Phase 2 — Local Gallery & Advanced Search

**Goal:** Fast browsing, filtering, and smart folders.

- [ ] Build `GalleryScreen` with staggered grid and adaptive thumbnails.
- [ ] Implement 14 search operators (tag, rating, color, date, etc.).
- [ ] Create "Smart Folders" feature (saved searches as live-updating lists).
- [ ] Add batch editing: select dozens of files to edit tags, ratings, and metadata simultaneously.

**Deliverable:** High-performance local gallery with advanced filtering.

---

### Phase 3 — Hierarchical Tags & Metadata

**Goal:** Rich taxonomy management based on refern.app.

- [ ] Build `TagManagerScreen` to create nested parent-child tag trees.
- [ ] Implement tag color-coding, groups, and linked tags.
- [ ] Add rich text autocomplete with ghost text suggestions when typing tags.
- [ ] Build `ImageDetailScreen` allowing editing of all metadata (Source, NSFW flag, Creator, etc.).

**Deliverable:** Users can organize their library deeply using hierarchical tags.

---

### Phase 4 — Infinite Canvas & Moodboarding

**Goal:** A spatial canvas to place and arrange images and notes.

- [ ] Build `CanvasScreen` using Compose `Canvas` with gesture detectors for pan and pinch-to-zoom.
- [ ] Support adding images straight from the library.
- [ ] Implement named layers, group drag-and-drop reordering, visibility toggle, and locking.
- [ ] Add text labels and notes directly on the canvas with alignment and color controls.
- [ ] Build Figma-style properties panel for precise positioning, sizing, rotation, and opacity.

**Deliverable:** Unbounded workspace to create unlimited moodboards per project.

---

### Phase 5 — Polish, Testing & Release Prep

**Goal:** Production-quality app ready for internal testing.

- [ ] Material 3 dynamic color theming.
- [ ] UI polish: animations, transitions, transparent window mode support (if applicable to Android windowing).
- [ ] Write Unit and UI tests.
- [ ] Finalize local-first optimizations (no internet needed, ever).

**Deliverable:** Feature-complete app.

---

*Last updated: 2026-05-04*
