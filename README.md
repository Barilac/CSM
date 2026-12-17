# Czech Soil Map (csm.czechsoilmap)

Open Android field application for pedological survey, soil profile recording, geological browsing, and terrain analysis in the Czech Republic.

Public distribution prepared for **Human Earth Lab** ([humanearthlab.eu](https://humanearthlab.eu/)).

---

## 🌟 Key Features

* 🗺️ **Interactive Field Map** – View ČGS Soil Types 1:50,000 (TKSP & WRB 2022), ČGS Geology 1:50,000 (GEOČR50), ČÚZK Aerial Imagery (Ortofoto ČR), and ČÚZK 3D Terrain Model (DMR 5G).
* 🧭 **Device Compass & Orientation** – Real-time orientation sensor support and GPS location accuracy display for field navigation.
* 📍 **Field Records & Soil Pits** – Save GPS field points, record horizon profiles (Munsell colours, texture, structure), field notes, and high-resolution photographs.
* 📏 **Transect Profiles** – Measure field survey transects with live elevation profile sampling from ČÚZK DMR 5G (Bpv vertical datum).
* 💾 **Data Export & Full Backup** – Export user observations and transects to CSV, GeoJSON, and GPX files. Create full JSON backups with embedded field photos for seamless device migration.
* 🌓 **Dark Mode / Night Theme** – Full support for system dark mode with night-friendly tile map styling for šero/night field operations.
* 📚 **Soil Profile Catalog** – Explore pedological classifications, diagnostic horizons, and representative soil profile descriptions with zoomable profile diagrams.
* 🌐 **Bilingual Interface** – Full Czech and English interface localization.
* 🔒 **Privacy & Offline Operations** – 100% local storage for field notes and photos. Offline status detection and cached tile support. No ads, tracking, or user telemetry.

---

## 🛠️ Tech Stack & Architecture

* **Language**: Kotlin 1.8+ / Android SDK 34 (Target SDK 34, Min SDK 28)
* **Architecture**: Modern Android Architecture Components, Hilt DI, Room Database, StateFlow & Coroutines.
* **UI Framework**: Transitioning to 100% Jetpack Compose & Material 3 (Single Activity Architecture).
* **Map Engine**: MapLibre Native SDK migration in progress (currently Android WebView + Leaflet.js with OkHttp caching, migrating to `org.maplibre.gl:android-sdk` for native vector tiles, 3D terrain mesh & MBTiles).
* **Local Storage**: Room DB (field points, transects, photos) + TileCacheManager (OkHttp offline caching) + IndexedDB/Backup JSON.

---

## 🚀 Modernization Roadmap (Dlouhodobý plán rozvoje)

* 🎨 **Phase 1: 100% Jetpack Compose & Material 3 UI Migration**
  - [ ] Refactor remaining XML layout fragments (`AcknowledgmentFragment`, `LicenseFragment`, `PrivacyFragment`, `DataSourcesFragment`) to Compose.
  - [ ] Migrate `DetailActivity` to `SoilDetailScreen` in Compose within `MainActivity` single activity scope.
  - [ ] Adopt Material 3 NavigationBar, NavigationRail, and Dynamic Color themes.

* 📦 **Phase 2: Enhanced Offline Data & WorkManager Sync**
  - [ ] Implement `OfflineRegionManager` for BBOX offline map downloads.
  - [ ] Add `WorkManager` for background data backup and cloud synchronization.
  - [ ] Expand export formats to GeoPackage (`.gpkg`), Shapefile (`.shp`), and KMZ.

* 🗺️ **Phase 3: Native MapLibre SDK Integration**
  - [ ] Integrate `org.maplibre.gl:android-sdk` to replace WebView Leaflet mapping engine.
  - [ ] Implement native 3D terrain mesh rendering (DEM / DMR 5G).
  - [ ] Add support for Vector Tiles (`.pbf`) and offline MBTiles packages.

* 🔬 **Phase 4: Advanced Pedological & Agro-GIS Tools**
  - [ ] Soil profile deterministic wizard & Munsell color camera assistant.
  - [ ] RÚIAN parcel lookup & BPEJ / LPIS registry integration.

---

## 🏗️ Build Instructions

To build the APK locally using Gradle:

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

---

## 📄 License & Attribution Compliance

* **Software License**: [MIT License](LICENSE) (`Copyright (c) 2020-2026 Martin and Roman Janovský`). Applies strictly to application source code.
* **Map Data Licenses**:
  - **OpenStreetMap**: ODbL 1.0 (`© OpenStreetMap contributors`)
  - **ČÚZK (Ortofoto ČR & DMR 5G)**: CC BY 4.0 (`Zeměměřický úřad, CC BY 4.0`)
  - **ČGS (Půdní typy 1:50 000 & GEOČR50)**: `© Česká geologická služba`
* **Gated / Disabled Services**: Network requests to unverified endpoints (KPP VÚMOP and archival scans) are blocked (403 Forbidden interceptor) to ensure full compliance.

---

## 📚 Citation

If you use this software in research, educational, or professional fieldwork, please cite as:

```bibtex
@software{janovsky2026czechsoilmap,
  author = {Janovský, Martin and Janovský, Roman},
  title = {Czech Soil Map: Open Android Field Application for Soil and Geological Data},
  version = {0.5.0},
  year = {2026},
  url = {https://humanearthlab.eu/},
  publisher = {Human Earth Lab}
}
```
