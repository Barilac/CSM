# Privacy Policy – Czech Soil Map

**Effective Date**: November 28, 2026  
**Application**: Czech Soil Map (`csm.czechsoilmap`)  
**Publisher**: Human Earth Lab (https://humanearthlab.eu/)  
**Authors & Controllers**: Martin and Roman Janovský (janovskym@email.cz)

---

## 1. Overview
Czech Soil Map is a non-commercial, open Android application designed for field soil science, geological browsing, and soil profile recording in the Czech Republic. We value your privacy and maintain strict data minimisation principles.

---

## 2. Information We Collect and Process

### A. Local User Field Records
* **Data**: Soil profile descriptions, field classification, soil horizons, sample IDs, moisture notes, transect GPS tracks, and field photographs.
* **Storage Location**: Stored **100% locally** on your Android device using IndexedDB and local storage.
* **Transmission**: Your field observations and photos are **never uploaded** to any external server, cloud service, or analytics platform by the application.

### B. Geographic Location (GPS)
* **Usage**: Used strictly on-device to highlight your current position on the map and record field transects when explicitly initiated.
* **Transmission**: Precise GPS coordinates are processed on-device and used in direct point query HTTP requests to public map web services (ČÚZK DMR 5G, ČGS Soil & Geology) to retrieve local site attributes.

### C. Network Traffic & Map Tiles
* When you browse map layers, the application fetches map tiles directly from official public providers:
  - OpenStreetMap (`tile.openstreetmap.org`)
  - ČÚZK (`ags.cuzk.cz`)
  - ČGS (`mapy.geology.cz`)
* Standard HTTP request headers (including `User-Agent: CzechSoilMap/0.5 (Android; https://humanearthlab.eu/)`) are transmitted to comply with server usage policies.

---

## 3. Advertising, Tracking & Analytics
* **No Ads**: The application contains no commercial advertising.
* **No Analytics**: We do not use Firebase Analytics, Google Analytics, telemetry, or any third-party user tracking SDKs.

---

## 4. Backups and Exporting
* Users can export their field data into CSV, GeoJSON, and GPX files stored locally in the device `Downloads` directory.
* Android Auto-Backup may save local app data to your personal Google Drive account if enabled in your Android system settings.

---

## 5. Contact
For questions regarding this privacy policy or software distribution, please contact:
* Email: janovskym@email.cz
* Website: https://humanearthlab.eu/
