# Czech Soil Map (csm.czechsoilmap)

Open Android field application for pedological survey, soil profile recording, geological browsing, and terrain analysis in the Czech Republic.

Public distribution prepared for **Human Earth Lab** ([humanearthlab.eu](https://humanearthlab.eu/)).

---

## 🌟 Key Features

* 🗺️ **Interactive Field Map** – View ČGS Soil Types 1:50,000 (TKSP & WRB 2022), ČGS Geology 1:50,000 (GEOČR50), ČÚZK Aerial Imagery (Ortofoto ČR), and ČÚZK 3D Terrain Model (DMR 5G).
* 📍 **Field Records & Soil Pits** – Save GPS field points, record horizon profiles (Munsell colours, texture, structure), field notes, and high-resolution photographs.
* 📏 **Transect Profiles** – Measure field survey transects with live elevation profile sampling from ČÚZK DMR 5G (Bpv datum).
* 💾 **Data Export** – Export user observations and transects to CSV, GeoJSON, and GPX files with automated metadata attributions.
* 📚 **Soil Profile Catalog** – Explore pedological classifications, diagnostic horizons, and representative soil profile descriptions.
* 🌐 **Bilingual Interface** – Full Czech and English interface localization.
* 🔒 **Privacy & Offline Operations** – 100% local storage for field notes and photos. No ads, tracking, or user telemetry.

---

## 🛠️ Tech Stack & Architecture

* **Language**: Kotlin 1.8+ / Android SDK 34 (Target SDK 34, Min SDK 28)
* **Architecture**: Modern Android Architecture Components (ViewBinding, Navigation Component, ViewModel, Fragment)
* **Map Engine**: Android WebView + Leaflet.js 1.9.4 (ArcGIS REST & OpenStreetMap tile services)
* **Local Storage**: IndexedDB (photos) + LocalStorage / Backup JSON (field points & transects)

---

## 📄 License & Attribution

* **Software License**: MIT License (`Copyright (c) 2020-2026 Roman and Martin Janovský`). Applies to application source code.
* **Map Data Licenses**:
  - **OpenStreetMap**: ODbL 1.0 (`© OpenStreetMap contributors`)
  - **ČÚZK (Ortofoto ČR & DMR 5G)**: CC BY 4.0 (`Zeměměřický úřad, CC BY 4.0`)
  - **ČGS (Půdní typy 1:50 000 & GEOČR50)**: `© Česká geologická služba`

---

## 📚 Citation

If you use this software in research, educational, or professional fieldwork, please cite as:

```bibtex
@software{janovsky2026czechsoilmap,
  author = {Janovský, Roman and Janovský, Martin},
  title = {Czech Soil Map: Open Android Field Application for Soil and Geological Data},
  version = {0.5.0},
  year = {2026},
  url = {https://humanearthlab.eu/},
  publisher = {Human Earth Lab}
}
```
