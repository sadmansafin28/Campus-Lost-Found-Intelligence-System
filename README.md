# Campus Lost and Found Intelligent System (Desktop + Mobile & PC Web App)

<img src="assets/logo-128.png" width="72" alt="Campus Lost & Found logo">

**Logo:** a location pin whose head holds a circular return arrow, symbolising a lost item finding its way back to its owner. It is drawn in code (`ThemePalette.drawCampusEmblem`) so it stays crisp at every size, is used as the window/taskbar icon, and is served to the web app as `/icon.svg`. Static copies live in `assets/` (`logo.svg`, `logo-512.png`, `logo-128.png`).

A pure-Java Object-Oriented Programming (OOP) platform featuring a **modernized Java Swing Desktop application** and an embedded **responsive Mobile & PC Web App (PWA)** backed by custom checked exception handling, interface polymorphism, intelligent rule-based matching, ownership claims verification, item photo previews, smart notifications, and handover receipt generation.

## Key Features & OOP Architecture

- **Custom Checked Exception Hierarchy (`CampusSystemException`, `InvalidInputException`, `DuplicateRecordException`, `AuthenticationException`, `DataStorageException`)**:
  - Typed domain exceptions with standardized error codes (`INVALID_INPUT`, `DUPLICATE_RECORD`, `AUTH_ERROR`, `STORAGE_ERROR`) and cause chaining across managers, file I/O helpers, GUI actions (`LoginFrame`, `CampusLostFoundGUI`), and HTTP API status mapping (`400`/`401`/`409`/`500` in `WebPortalServer`), plus an EDT global uncaught exception handler in `Main`.
- **OOP Interfaces & Polymorphism (`DataRepository`, `MatchStrategy`, `UserAccount`, `ItemReport`)**:
  - `DataRepository` implemented across `ReportManager`, `AuthManager`, `ClaimManager`, `ActivityLogger`, and `NotificationManager`.
  - `MatchStrategy` Strategy pattern implemented by `MatchEngine`.
  - Abstract `UserAccount` (`StudentUser` vs `StaffUser`) and `ItemReport` (`LostItem` vs `FoundItem`).
- **Modern Professional Desktop UI (`ThemePalette`, `LoginFrame`, `CampusLostFoundGUI`, `BadgeCellRenderer`, `CategoryChartPanel`)**:
  - Split-screen Login/Registration card (`CardLayout`, show/hide password toggle, inline validation banner).
  - Gradient top header with circular user avatar badge, live **Alerts** notification badge, and **Mobile / Web** app launcher, paired with gradient left sidebar navigation featuring active indicator bars, rounded elevated cards (`createRoundedCardPanel`), focus-highlighted inputs, slim custom scrollbars, flat underline tabs, and a Browse Quick Item Preview inspector with attached photos (`ItemImageHelper`).
- **Mobile & PC Web App / PWA (`WebPortalServer`, `WebPortalFrontend`)**:
  - Embedded pure-Java `HttpServer` (`com.sun.net.httpserver.HttpServer`) serving a responsive Mobile bottom-bar + Desktop sidebar PWA (`/`, `/manifest.webmanifest`, `/icon.svg`) and authenticated JSON APIs (`/api/login`, `/api/register`, `/api/dashboard`, `/api/reports`, `/api/matches`, `/api/claims`, `/api/notifications`, `/api/export.csv`).
  - Launch right inside the desktop app via **Mobile / Web** in the header bar or standalone via `run_web.bat`—access from your PC browser or any phone/tablet on the same Wi-Fi network.
- **Intelligent Matching, Claims Desk, Alerts & Receipts (`MatchEngine`, `ClaimManager`, `NotificationManager`, `HandoverReceiptGenerator`, `ActivityLogger`, `CsvExporter`)**:
  - 100-point weighted matching (Category 35 + Item Name 40 + Description 15 + Location 10), ownership verification workflows, automatic match/claim notifications, printable `.txt` handover slips, audit logs, and UTF-8 CSV export.

## Default Accounts

| Role | Username | Password |
| :--- | :--- | :--- |
| Staff / Coordinator (Admin) | `admin` | `admin123` |
| Student (`STU-2024-014`) | `ayesha` | `student123` |
| Student (`STU-2023-088`) | `rafiq` | `student123` |

## Project Structure

```text
CampusLostFoundOOP/
├── nbproject/
│   ├── build-impl.xml
│   ├── project.properties
│   └── project.xml
├── src/
│   └── campuslostfound/
│       ├── Main.java
│       ├── LoginFrame.java
│       ├── CampusLostFoundGUI.java
│       ├── ThemePalette.java
│       ├── BadgeCellRenderer.java
│       ├── CategoryChartPanel.java
│       ├── WebPortalServer.java
│       ├── WebPortalFrontend.java
│       ├── CampusSystemException.java
│       ├── InvalidInputException.java
│       ├── DuplicateRecordException.java
│       ├── AuthenticationException.java
│       ├── DataStorageException.java
│       ├── DataRepository.java
│       ├── MatchStrategy.java
│       ├── UserAccount.java
│       ├── StudentUser.java
│       ├── StaffUser.java
│       ├── AuthManager.java
│       ├── ItemReport.java
│       ├── LostItem.java
│       ├── FoundItem.java
│       ├── ReportManager.java
│       ├── ItemImageHelper.java
│       ├── MatchEngine.java
│       ├── MatchResult.java
│       ├── ClaimRequest.java
│       ├── ClaimManager.java
│       ├── NotificationItem.java
│       ├── NotificationManager.java
│       ├── HandoverReceiptGenerator.java
│       ├── ActivityLogEntry.java
│       ├── ActivityLogger.java
│       └── CsvExporter.java
├── test/
│   └── campuslostfound/
│       └── SystemTestRunner.java
├── build.xml
├── manifest.mf
├── run.bat
├── run_web.bat
└── README.md
```

## How to Run

### Option 1: Desktop GUI (+ Integrated Mobile/PC Launcher)
Double-click `run.bat` inside `CampusLostFoundOOP` (or click **Run Project** `F6` in Apache NetBeans). After signing in, click **Mobile / Web** in the top header bar to start and open the Mobile & PC Web App.

### Option 2: Standalone Mobile & PC Web App Server
Double-click `run_web.bat` to launch the Web & Mobile server directly on port `8080`, then open `http://localhost:8080` on PC or the printed LAN IP URL (`http://<PC-IP>:8080`) on your phone's browser.

### Option 3: Compile and Run from Terminal
```powershell
New-Item -ItemType Directory -Force build\classes | Out-Null
javac -encoding UTF-8 -d build\classes src\campuslostfound\*.java
java -cp build\classes campuslostfound.Main
```

## Run Automated Tests

```powershell
New-Item -ItemType Directory -Force build\test-classes | Out-Null
javac -encoding UTF-8 -cp build\classes -d build\test-classes test\campuslostfound\SystemTestRunner.java
java -cp "build\classes;build\test-classes" campuslostfound.SystemTestRunner
```
