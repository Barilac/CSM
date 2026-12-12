# Changelog – Czech Soil Map

All notable changes to the Czech Soil Map project will be documented in this file.

---

## [0.5.0] - 2026-11-28 (Public Release Preparation)

### Added
- Machine-readable Data Sources Registry in Leaflet map engine and in-app UI screen.
- Bilingual **Data Sources** (`DataSourcesFragment`) and **Privacy Policy** (`PrivacyFragment`) screens.
- Leaflet 1.9.4 BSD 2-Clause license and AndroidX open source notices in License screen.
- Metadata and data attribution disclaimers in CSV, GeoJSON, and GPX exports.
- Root compliance and documentation files: `DATA_SOURCES.md`, `THIRD_PARTY_LICENSES.md`, `PRIVACY.md`, `LEGAL_AUDIT.md`, `RELEASE_CHECKLIST.md`, `CITATION.cff`, and `docs/hel_webpage.html`.

### Changed
- Updated User-Agent header in WebView (`CzechSoilMap/0.5 (Android; https://humanearthlab.eu/)`) to comply with OpenStreetMap Tile Usage Policy.
- Updated Map attributions for ČÚZK Ortofoto, ČÚZK DMR 5G (CC BY 4.0), and ČGS Soil / Geology.
- Incremented `versionCode` to `2` and updated `versionName` to `"0.5.0"`.

### Removed / Disabled
- Removed KPP 1961–1970 layer options, UI controls, and description text. Added WebView request interceptor blocking network traffic to `kpp.vumop.cz`.
- Disabled ČGS Archival Soil Map raster layer and added request interceptor blocking `pudni_mapa50_rastr`.
- Removed custom persistent tile cache wrapper (`csm_tile_cache_v1`) to comply with map tile usage terms, preserving IndexedDB user field notes and standard HTTP cache.
