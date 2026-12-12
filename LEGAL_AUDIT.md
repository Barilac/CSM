# Legal & Provenance Audit Report – Czech Soil Map Public Release

**Date**: November 28, 2026  
**Application ID**: `csm.czechsoilmap`  
**Distribution Target**: Free Public Distribution via Human Earth Lab (`humanearthlab.eu`)  
**Repository**: https://github.com/Barilac/CSM  

---

## 1. Software Codebase Provenance & License

* **Original Authors**: Martin Janovský and Roman Janovský
* **Software License**: MIT License (`Copyright (c) 2020-2026 Martin and Roman Janovský`)
* **Scope of MIT License**: Applies solely to the custom application source code (Kotlin, HTML, JavaScript, CSS, layout XMLs). **Excludes external third-party data services and map datasets**.
* **Rights Status**: Clear independent author ownership. Per developer instruction, no institutional or university references are required in the release codebase.

---

## 2. Third-Party Data Services Audit

| Data Source | Provider | Endpoint / Service | Public License | Status in App | Compliance Actions |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Base Map** | OpenStreetMap | `tile.openstreetmap.org` | ODbL 1.0 | **ACTIVE** | Linked attribution present; custom persistent cache `csm_tile_cache_v1` removed; User-Agent header set. |
| **Ortofoto** | ČÚZK | `ags.cuzk.cz/arcgis1/rest/...` | CC BY 4.0 | **ACTIVE** | Attribution added: `Zeměměřický úřad, Ortofoto ČR (CC BY 4.0)`. |
| **DMR 5G** | ČÚZK | `ags.cuzk.gov.cz/arcgis2/rest/...` | CC BY 4.0 | **ACTIVE** | Attribution added: `Zeměměřický úřad, DMR 5G (CC BY 4.0)`. |
| **Půdy 1:50k** | ČGS | `mapy.geology.cz/.../pudni_typy50` | ČGS Terms | **ACTIVE** | Attribution added: `© Česká geologická služba`. On-demand REST display & point query. |
| **GEOČR50** | ČGS | `mapy.geology.cz/.../GEOCR50_mobil` | ČGS Terms | **ACTIVE** | Attribution added: `© Česká geologická služba`. On-demand REST display & point query. |
| **KPP WMS** | VÚMOP | `kpp.vumop.cz/wms/kpp.php` | Restricted | **DISABLED** | Removed from UI; network requests explicitly intercepted and blocked in WebView. |
| **Archival Soil**| ČGS | `mapy.geology.cz/.../pudni_mapa50_rastr`| Unverified | **DISABLED** | Removed from UI; network requests explicitly intercepted and blocked in WebView. |

---

## 3. Data Export & User Privacy Audit

* **User Data Integrity**: Field notes, soil profile horizons, GPS points, and field photos are preserved in local storage and IndexedDB.
* **Separation of Data**: CSV, GeoJSON, and GPX exports explicitly demarcate user observations from third-party map attributes.
* **Permissions Minimisation**: Only Location permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`) and Internet access are declared. No phone, contacts, or background location access requested.

---

## 4. Release Approval Checklist

- [x] All unverified/restricted map endpoints (KPP, Archival raster) fully disabled.
- [x] OSM Tile Usage Policy satisfied (User-Agent header, linked attribution, no prefetching).
- [x] MIT License clearly separated from map data licenses.
- [x] Bilingual Data Sources & Privacy screens added in app.
- [x] Signed production APK build verified.
