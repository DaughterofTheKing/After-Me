# After Me

**Developer:** Houda Bazzi  
**Course:** COM437 Mobile Application Development  
**Project status:** Version 1.1 final course prototype

## Project Description

After Me helps people organize essential information, trusted contacts, and emergency instructions so a loved one knows what to do when help is needed.

## Problem Addressed

Important details can be scattered across documents, accounts, and devices. During an emergency, a trusted person may spend time looking for records or deciding whom to call. After Me puts the first action, contact, and meeting place together in one plan.

## Platform

After Me is an Android app built in Android Studio using Java and XML. Version 1.1 was tested on an Android emulator.

- [Download After Me 1.1 for Android](https://github.com/DaughterofTheKing/After-Me/releases/download/v1.1/After-Me-1.1.apk)
- [Release notes and Android Studio source ZIP](https://github.com/DaughterofTheKing/After-Me/releases/tag/v1.1)

## Front-End and Back-End Support

The front end uses XML layouts and Java activities for the welcome screen, dashboard, and forms. A custom Android Canvas view draws the meeting-point sketch and responds to taps. Android's location service supplies coordinates when the user taps **Use my location** and grants permission. A bundled sound can play after saving.

The app stores trusted contacts locally using Room and saves notes and emergency plan details with SharedPreferences. This course prototype is intended for sample data.

## Functionality

| Screen | What users can do |
| --- | --- |
| My Information | Save a note about important details or where to find records. |
| Trusted Contacts | Save a name, relationship, and phone number. Repeated submissions of an identical contact are blocked. |
| Emergency Instructions | Record what to do first, who to contact, and where to go. Tap the sketch to mark a meeting point, optionally capture device coordinates, and enable a save chime. |

Emulator testing confirmed that the emergency fields, captured coordinates, sketch marker, and sound preference persisted after returning to the dashboard and reopening the screen. The chime played on save with the option enabled. The app also displayed a manual-entry message when a location fix was unavailable.

## Design and Wireframes

The welcome screen opens a dashboard with three sections. Each section has a dedicated form for the information the user wants to save. Emergency Instructions groups the first action, contact, and destination above the meeting-point sketch so users can read the plan in order.

- [Project outline and design documentation](https://github.com/DaughterofTheKing/After-Me/wiki/After-Me-%E2%80%90-Project-Outline)
- [Week 7 location-based services and networking](https://github.com/DaughterofTheKing/After-Me/wiki/Week-7-%E2%80%90-Location%E2%80%90Based-Services-and-Networking-in-After-Me)

## Development Changelog

- **Week 2** — Created the Android Studio project, welcome screen, dashboard navigation, repository, and Wiki.
- **Weeks 3–5** — Added the trusted contacts form and integrated Room for local storage.
- **Final release** — Added local notes, contact validation, and structured emergency instructions with an interactive sketch, optional location capture, and a save chime. Built and tested version 1.1 on the emulator.
