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
* **Architecture**: Modern Android Architecture Components (ViewBinding, Navigation Component, ViewModel, Fragment, Edge-to-Edge WindowInsets)
* **Map Engine**: Android WebView + Leaflet.js 1.9.4 (ArcGIS REST & OpenStreetMap tile services with CORS headers)
* **Local Storage**: IndexedDB (photos) + LocalStorage / Backup JSON (field points, transects, & full backup serialization)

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
