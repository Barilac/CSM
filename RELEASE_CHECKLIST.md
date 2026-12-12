# Release Compliance & Verification Checklist

This checklist must be executed prior to each public release build of Czech Soil Map (`csm.czechsoilmap`).

---

## 1. Map Endpoint & License Gating
- [x] Verify that KPP (`kpp.vumop.cz`) dropdowns and options are completely removed from map UI.
- [x] Verify that `HomeFragment.kt` WebViewClient intercepts and blocks network requests containing `kpp.vumop.cz` and `pudni_mapa50_rastr`.
- [x] Confirm visible linked copyright for OpenStreetMap (`© OpenStreetMap contributors`).
- [x] Confirm CC BY 4.0 attributions for ČÚZK Ortofoto ČR and ČÚZK DMR 5G.
- [x] Confirm ČGS copyright attributions for Soil Types 1:50,000 and GEOČR50.

## 2. HTTP & Caching Policy
- [x] Verify `webSettings.userAgentString = "CzechSoilMap/0.5 (Android; https://humanearthlab.eu/)"` in `HomeFragment.kt`.
- [x] Confirm removal of custom `csm_tile_cache_v1` tile cache wrapper in Leaflet HTML/JS.
- [x] Verify that offline field notes, IndexedDB photo storage, and local data persistence remain fully functional.

## 3. In-App Navigation & Screens
- [x] Verify "Data Sources" screen (`nav_datasources`) displays offline-readable registry.
- [x] Verify "Privacy Policy" screen (`nav_privacy`) displays bilingual privacy terms.
- [x] Verify "License" screen (`nav_license`) shows MIT license for software and third-party notices (Leaflet BSD-2-Clause, AndroidX).
- [x] Verify "About" screen (`nav_acknowledgment`) displays credits for Martin & Roman Janovský and Human Earth Lab link.

## 4. Data Export Integrity
- [x] Test Points CSV export (`soilmap_points.csv`).
- [x] Test Transects CSV export (`soilmap_transects.csv`).
- [x] Test GeoJSON export (`soilmap_field.geojson`).
- [x] Test GPX export (`soilmap_field.gpx`).
- [x] Verify exported records separate user field observations from external attributes and include attribution notes.

## 5. Build & Distribution
- [x] Update `versionCode` (e.g. `2`) and `versionName` (e.g. `"0.5.0"`) in `app/build.gradle`.
- [x] Execute `./gradlew assembleRelease`.
- [x] Calculate SHA-256 checksum of generated APK file.
- [x] Verify Human Earth Lab static webpage `docs/hel_webpage.html`.
