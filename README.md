# Campus Lost and Found Intelligent System

A beginner-friendly Java Swing desktop application built using pure Java and Object-Oriented Programming (OOP) principles for reporting, browsing, searching, matching, and resolving lost and found items on a university campus.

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
│       ├── ItemReport.java
│       ├── LostItem.java
│       ├── FoundItem.java
│       ├── ReportManager.java
│       ├── MatchEngine.java
│       ├── MatchResult.java
│       └── CampusLostFoundGUI.java
├── test/
│   └── campuslostfound/
│       └── SystemTestRunner.java
├── build.xml
├── manifest.mf
├── run.bat
├── campus_lost_found.dat   (created automatically when reports are saved)
└── README.md
```

## How to Run

### Option 1: Double-Click on Windows
Double-click `run.bat` inside the `CampusLostFoundOOP` folder. It automatically locates your JDK, compiles all Java files, and starts `campuslostfound.Main`.

### Option 2: Open in Apache NetBeans
1. Extract `CampusLostFoundOOP.zip`.
2. In Apache NetBeans, choose **File → Open Project...** and select the extracted `CampusLostFoundOOP` folder.
3. Click **Run Project** (`F6`).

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
