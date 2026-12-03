# Spatial Contacts

A spatial contact manager for Android with an infinite physics-based map visualization. Built with Jetpack Compose, Material 3, and Room.

## Features

- **Dual View**: Swipe between a traditional contact list (left) and an infinite spatial map (right)
- **Infinite Canvas**: Pan, zoom, and navigate an endless map of your contacts
- **Physics-Based Layout**: Contacts repel each other, links act as springs — nodes settle organically
- **Link Creation**: Long-press a node → drag to another → release to create/delete link
- **Liquid Glass UI**: Apple-inspired translucent surfaces with blur, highlight, and depth
- **Smooth Motion**: Spring animations, haptic feedback, 60fps physics simulation
- **Offline-First**: Room database, no cloud required
- **Light/Dark Mode**: Terminal Green (light) / Cyan (dark) accent colors

## Architecture

```
app/
├── data/
│   ├── local/           # Room DAOs, Database, TypeConverters
│   ├── model/           # Contact, Link entities
│   └── repository/      # ContactRepository (LiveData + suspend)
├── ui/
│   ├── components/      # Reusable: GlassSurface, NodeView, LinkView, Sheets
│   ├── list/            # ContactListScreen (LazyColumn)
│   ├── map/
│   │   ├── physics/     # ForceSimulation (repulsion + springs)
│   │   ├── gesture/     # MapGestureHandler (unified drag/link/move)
│   │   └── renderer/    # MapRenderer (Canvas + viewport culling)
│   ├── shared/          # MainPagerScreen (HorizontalPager), SharedViewModel
│   ├── theme/           # LiquidGlassTheme, ColorTokens, Typography, Shapes
│   └── util/            # Haptics, CoordinateTransform
├── SpatialContactsApp   # Application class
└── MainActivity         # Entry point
```

## Getting Started

### Prerequisites

- Android Studio Koala (2024.1.1) or later
- JDK 17
- Android SDK 34
- Gradle 8.5+

### Font Setup

The app uses **Inter** font family. Run the download script:

```bash
chmod +x download_fonts.sh
./download_fonts.sh
```

Or manually download Inter font weights (Thin through Black) from [Google Fonts](https://fonts.google.com/specimen/Inter) and place them in `app/src/main/res/font/`.

### Build & Run

1. Open project in Android Studio
2. Sync Gradle
3. Run on device/emulator (API 28+)

## Interaction Model

| Gesture | Action |
|---------|--------|
| **Swipe horizontally** | Switch between List ↔ Map |
| **Tap node (map)** | Open info sheet |
| **Long-press node** | Enter link mode (fluo ring appears) |
| **Drag in link mode → another node** | Create/delete link |
| **Drag in link mode → empty space** | Move the source node |
| **Long-press link line** | Delete link |
| **Pinch/rotate** | Zoom & rotate map |
| **Drag background** | Pan map |
| **Double-tap node** | Center map on node |
| **Tap list item** | Open info sheet + center map |
| **Swipe list item** | Edit / Delete actions |
| **FAB (+)** | Add new contact |

## Visual Design

### Color Tokens

**Light Mode** (Terminal Green accent `#00FF87`)
- Background: `#FFFFFF`
- Surface: `rgba(255,255,255,0.6)` + blur
- Text: `#0A0A0A` / `#6E6E6E` / `#9E9E9E`

**Dark Mode** (Cyan accent `#00D4FF`)
- Background: `#0A0A0A`
- Surface: `rgba(28,28,30,0.6)` + blur
- Text: `#FFFFFF` / `#9E9E9E` / `#6E6E6E`

### Typography

**Inter** font family (all 9 weights bundled)
- Display: Tight tracking, low line-height
- Body: Comfortable 1.5 line-height, slight positive tracking
- System font fallback if Inter unavailable

### Liquid Glass Surfaces

- `Modifier.backgroundBlur(20.dp)` (API 31+)
- Layered `Surface` with `alpha=0.6`
- 1px border highlight (top edge catch)
- Subtle border stroke
- Rounded corners: 20dp cards, 24dp sheets, full circles

## Physics Simulation

Custom `ForceSimulation` running at ~60fps:

```
Repulsion:  Coulomb force (k=8000) between all nodes
Springs:    Hooke's law (k=0.08, rest=180px) for links
Damping:    0.85 per frame
Center:     Weak gravity (0.005) to viewport center
Bounds:     Soft reflective bounds with 200px padding
```

Viewport culling: Only nodes/links within `viewport ± 100px` are drawn.

## Data Model

```kotlin
Contact {
    id: UUID (PK)
    name: String
    role: String?
    company: String?
    phone: String?
    email: String?
    photoUri: String?
    notes: String?
    positionX: Double
    positionY: Double
    createdAt: Long
    updatedAt: Long
}

Link {
    sourceId: UUID (PK part 1)
    targetId: UUID (PK part 2)
    createdAt: Long
}
```

## Dependencies

| Library | Version |
|---------|---------|
| Kotlin | 1.9.24 |
| Compose BOM | 2024.08.00 |
| Compose Compiler | 1.5.14 |
| Room | 2.6.1 |
| Accompanist Pager | 0.32.0 |
| Coil | 2.6.0 |
| Material 3 | 1.3.0 |
| UUID Generator | 0.3.1 |

## Customization

### Accent Colors

Edit `ColorTokens.kt`:
```kotlin
// Light
val LightAccent = Color(0xFF00FF87)   // Terminal Green

// Dark  
val DarkAccent = Color(0xFF00D4FF)    // Cyan
```

### Physics Parameters

Edit `ForceSimulation.kt`:
```kotlin
PhysicsConfig(
    repulsionStrength = 8000f,
    springStrength = 0.08f,
    springLength = 180f,
    damping = 0.85f,
    ...
)
```

### Node Appearance

Edit `NodeView.kt`:
```kotlin
radius = 28f  // Node size
```

## Known Limitations (V1)

- No contact import (CSV/VCF/Contacts provider) — planned for V2
- No photo picker implementation — uses placeholder
- No call/email intent handlers — TODO comments in sheets
- Map centering on list tap not fully wired
- AGSL advanced glass shader not implemented (API 34+)
- No backup/restore UI

## License

MIT License — see LICENSE file.

---

**Built with** Jetpack Compose, Material 3, Room, Coroutines, and ❤️