# Add Class overwrite fix — 1.1.2

Cause: Add Class passed the route sentinel -1 into the Room primary key, while the DAO used INSERT OR REPLACE. A second add reused -1 and replaced the first row.

Fix:
- New forms map to database ID 0, allowing Room/SQLite to generate a fresh positive ID.
- The repository also forces a generated ID for every new insert.
- DAO inserts abort on an explicit ID collision instead of replacing saved classes.
- Existing negative IDs are reassigned to unused positive IDs on database open. Subject, time, room, instructor, days and other fields are preserved.
- Edit continues to update only the selected class.
- The earlier Mon/Tue weekday-label correction is retained.

Validation:
- Fixed main app APK build and three JVM unit tests passed.
- Preview APK build and fourteen JVM unit tests passed.
- Four Android database regression tests passed on the connected Infinix phone using an isolated in-memory database: add three classes, edit only one, reject duplicate IDs, preserve legacy records when fixing negative IDs.

The original project in Downloads is still unchanged because this session cannot write there. This corrected Documents project and EasyRemind-1.1.2-Fixed.apk are ready.

Records already overwritten by an older app version cannot be reconstructed from the remaining row alone. schedule_backup.json in this folder contains 19 class entries. Export any current schedule first, then import that backup if it matches the schedule you want to restore.

## 1.1.3 — Keep the updated Week grid
The main app now includes the same continuous-block Week timetable as the approved Preview design, with Mon/Tue/Wed headers, date range, scrolling and class details. The save-ID fix and legacy-row repair remain included. APK binary checks confirmed the updated timetable and repair code are present and the old GridDayCell code is absent. Build and 7 JVM tests passed.
Latest APK: EasyRemind-1.1.3-Fixed.apk. The older APK was moved to previous-builds. Version 1.1.3 has not been installed automatically because live computer control was stopped with Escape. Install it as an update or run this project from Android Studio.


## 1.1.4 — Compact Week grid
Default view now fits five day columns to the available screen width. The 7 days / 5 days button switches to a full-week overview. Hour rows are reduced from 76 dp to 50 dp (44 dp in the full-week overview), headers and card text are smaller, and blank hours before/after the schedule are removed. Compact time captions are display-only; the saved times and full class details remain unchanged. The ID/save fixes remain included. APK build and 7 JVM tests passed; APK code checks verified compact controls and persistence repair. Latest APK: EasyRemind-1.1.4-Compact.apk. This version has not been installed automatically.

