# Czech Soil Map – Data Sources Registry

This registry documents all third-party map layers, endpoints, data providers, licenses, and release status for the Czech Soil Map Android application (`csm.czechsoilmap`).

---

## Active Map & Terrain Data Sources

### 1. OpenStreetMap (OSM)
* **Provider**: OpenStreetMap contributors
* **Dataset Name**: OpenStreetMap Tile Layer
* **Endpoint URL**: `https://tile.openstreetmap.org/{z}/{x}/{y}.png`
* **Metadata & Terms**: https://www.openstreetmap.org/copyright | https://operations.osmfoundation.org/policies/tiles/
* **License**: Open Data Commons Open Database License (ODbL 1.0)
* **Attribution Requirement**: `© OpenStreetMap contributors` with hyperlink to `https://www.openstreetmap.org/copyright`
* **Allowed Operations**: Standard HTTP tile display and client-side HTTP caching.
* **Restrictions**: No bulk downloading, no offline prefetching, identifiable User-Agent required (`CzechSoilMap/0.5`).
* **Release Status**: **ACTIVE**
* **Evidence Date**: 2026-11-28

### 2. ČÚZK Aerial Imagery (Ortofoto ČR)
* **Provider**: Zeměměřický úřad (ČÚZK)
* **Dataset Name**: Ortofoto ČR
* **Endpoint URL**: `https://ags.cuzk.cz/arcgis1/rest/services/ORTOFOTO_WM/MapServer/tile/{z}/{y}/{x}`
* **Metadata & Terms**: https://ags.cuzk.cz/opendata/
* **License**: Creative Commons Attribution 4.0 International (CC BY 4.0)
* **Attribution Requirement**: `Zeměměřický úřad, Ortofoto ČR, CC BY 4.0`
* **Allowed Operations**: Display, zoom, standard HTTP tile caching.
* **Release Status**: **ACTIVE**
* **Evidence Date**: 2026-11-28

### 3. ČÚZK Terrain Elevation Model (DMR 5G)
* **Provider**: Zeměměřický úřad (ČÚZK)
* **Dataset Name**: DMR 5G (5th Generation Digital Elevation Model)
* **Endpoint URL**: `https://ags.cuzk.gov.cz/arcgis2/rest/services/dmr5g/ImageServer`
* **Metadata & Terms**: https://ags.cuzk.cz/opendata/
* **License**: Creative Commons Attribution 4.0 International (CC BY 4.0)
* **Attribution Requirement**: `Zeměměřický úřad, DMR 5G, CC BY 4.0`
* **Allowed Operations**: Hillshade export display, slope raster functions, location elevation point sampling (Bpv vertical datum), transect elevation profiles.
* **Release Status**: **ACTIVE**
* **Evidence Date**: 2026-11-28

### 4. ČGS Soil Map 1:50,000 (TKSP & WRB 2022)
* **Provider**: Česká geologická služba (ČGS)
* **Dataset Name**: Půdní typy 1:50 000
* **Endpoint URL**: `https://mapy.geology.cz/arcgis/rest/services/Pudy/pudni_typy50/MapServer`
* **Metadata & Terms**: https://cgs.gov.cz/copyright | https://cgs.gov.cz/mapy-a-data/data
* **License**: ČGS Web Map Services Terms
* **Attribution Requirement**: `© Česká geologická služba`
* **Allowed Operations**: On-demand ArcGIS REST tile export (`/export`), spatial point queries (`/query`).
* **Release Status**: **ACTIVE**
* **Evidence Date**: 2026-11-28

### 5. ČGS Geological Map 1:50,000 (GEOČR50)
* **Provider**: Česká geologická služba (ČGS)
* **Dataset Name**: Geologická mapa ČR 1:50 000 (GEOČR50_mobil)
* **Endpoint URL**: `https://mapy.geology.cz/arcgis/rest/services/Geologie/GEOCR50_mobil/MapServer`
* **Metadata & Terms**: https://cgs.gov.cz/copyright
* **License**: ČGS Web Map Services Terms
* **Attribution Requirement**: `© Česká geologická služba`
* **Allowed Operations**: On-demand ArcGIS REST tile export (`/export`), spatial point queries (`/query`).
* **Release Status**: **ACTIVE**
* **Evidence Date**: 2026-11-28

### 6. Geological Survey of Israel (GSI) 1:200,000 Map
* **Provider**: Geological Survey of Israel (GSI), Ministry of Energy
* **Dataset Name**: Geological Map of Israel 1:200,000
* **Endpoint URL**: `https://services.geology.gov.il/arcgis/rest/services/Geology/Geology_200k/MapServer`
* **Metadata & Terms**: https://data.gov.il/ | https://www.gov.il/en/departments/gsi
* **License**: Israel Government Open Data Terms
* **Attribution Requirement**: `© Geological Survey of Israel`
* **Allowed Operations**: On-demand ArcGIS REST tile export (`/export`), spatial queries.
* **Release Status**: **ACTIVE**
* **Evidence Date**: 2026-11-28

### 7. ARO Volcani Center / Israel Soil Map (Dan & Yaalon)
* **Provider**: Agricultural Research Organization (ARO) Volcani Center / Ministry of Agriculture Israel
* **Dataset Name**: Soil Map of Israel (Dan & Yaalon / USDA Taxonomy)
* **Endpoint URL**: `https://services.geology.gov.il/arcgis/rest/services/Soil/Soil_200k/MapServer`
* **Metadata & Terms**: https://data.gov.il/
* **License**: Israel Government Open Data Terms
* **Attribution Requirement**: `© ARO Volcani Center / Israel Ministry of Agriculture`
* **Allowed Operations**: On-demand ArcGIS REST tile export (`/export`).
* **Release Status**: **ACTIVE**
* **Evidence Date**: 2026-11-28

---

## Disabled / Excluded Data Sources in Public Release

### 1. KPP 1961–1970 (Komplexní průzkum půd)
* **Provider**: VÚMOP / Ministerstvo zemědělství
* **Endpoint URL**: `https://kpp.vumop.cz/wms/kpp.php`
* **Metadata**: https://metadata.vumop.cz/
* **Reason for Exclusion**: Unverified explicit public distribution terms for automated third-party mobile integration.
* **Release Status**: **DISABLED & BLOCKED** (Network requests explicitly intercepted and blocked in app code).

### 2. ČGS Archival Soil Map Scans
* **Provider**: Česká geologická služba (ČGS)
* **Endpoint URL**: `https://mapy.geology.cz/arcgis/rest/services/Pudy/pudni_mapa50_rastr/MapServer`
* **Reason for Exclusion**: Unverified licensing terms for archival raster service.
* **Release Status**: **DISABLED & BLOCKED** (Network requests explicitly intercepted and blocked in app code).
