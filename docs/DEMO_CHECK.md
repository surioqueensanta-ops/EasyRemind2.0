# EasyRemind demo check

Checked: December 2, 2026 (Philippines)
Project: EasyRemind2.0
App version: 1.1.9
Phone: Infinix X670

## Verified results

- Debug app and device-test APK build: successful.
- JVM unit tests: 34 passed, 0 failures, 0 errors.
- Android device tests: 12 passed (`OK (12 tests)`).
- Required-field validation rejects a blank subject, missing days/times, and invalid time ranges.
- Repository checks reject duplicate and overlapping schedules, and allow back-to-back classes and the same time on different days.
- Database tests confirm separate new records, editing only the selected record, deletion and Undo, and preserving all fields.
- A separate on-disk test database retains its schedule after closing and reopening.
- Export/import round-trip retains class details; invalid backup data leaves the existing test schedule intact.
- Live reminder delivery passed: a temporary class used the real scheduler and receiver; Android's notification manager reported its notification.
- The live test removed its temporary class, future reminder, and notification afterward. Existing user classes were not replaced or deleted.
- Notification and exact-alarm permissions were granted on the checked phone.
- The app installer manifest is not marked test-only.

Database tests use isolated databases and a fake reminder scheduler. The live
reminder test is separate and deliberately uses one temporary class in the app.
The scheduler interface added during this review isolates database tests from
real alarms; it does not change reminder timing.

## Rehearse these steps before presenting

1. Open Home, then show the Schedule List and Grid.
2. Add a clearly named demo class with subject, instructor, room, day, and time.
3. Confirm that it appears on the correct day.
4. Edit its time and save.
5. Try saving a blank required field and an overlapping class; show the messages.
6. Delete only the demo class; show the confirmation and optionally Undo.
7. Add another demo class starting a few minutes ahead and choose an appropriate reminder. Example: at 10:00, set start to 10:03 and choose 2 minutes before; expected reminder time is 10:01.
8. Leave the app using Home or swipe it from Recents, then reopen and show saved schedules. Do not use Android's Force stop during the reminder demo.
9. Show the notification, then remove the demo class after presenting.
10. Show About with the real member photos and roles.

Automated storage tests and notification delivery passed. The group should still
rehearse the complete visible screen-by-screen flow and compare the app with its
Figma design. A test pass is not a guarantee against every device-specific issue.

## Files for presentation and installation

- Current source: this EasyRemind2.0 folder.
- App installer: `app/build/outputs/apk/debug/app-debug.apk`.
- Do not give users `app-debug-androidTest.apk`; that is the test runner.
- Editing instructions and changed-file list: `docs/EDITING_GUIDE.md`.

Keep a current exported schedule backup and a screen recording for the defense.
Prefer a final rehearsal over further design changes before the demo.
