# EasyRemind editing guide

Project folder: `EasyRemind2.0`

## About page and member photos

Open `app/src/main/java/com/app/easyremind/ui/screens/AboutScreen.kt`.

- `teamMembers`: edit member names, roles, and photo resources; add or remove member rows.
- `MemberRow`: controls the circular photo, its size, and the member name.
- `AboutScreen`: controls the logo, description, credits card, and footer.

The member photos are connected in `teamMembers`. Section and group number are intentionally hidden on the About page.

| Member | Photo file in `app/src/main/res/drawable-nodpi` |
| --- | --- |
| Balanquit, Junel M. | `balanquit.jpg` |
| Surio, Queensanta B. | `surio.jpg` |
| Balansag, Geraldine R. | `balansag.jpg` |
| Quimbo, Elizamae L. | `quimbo.jpg` |

To add a photo yourself in Android Studio:

1. Copy a JPG or PNG into `app/src/main/res/drawable-nodpi`.
2. Use a lowercase filename without spaces, for example `member_1.jpg`.
3. Add `import com.app.easyremind.R` near the top of `AboutScreen.kt`.
4. Change that member's entry to:

```kotlin
TeamMember("Your full name", "Your role", photoRes = R.drawable.member_1),
```

Do the same for the other members. The app crops photos into circles automatically.

The About page used to be inside `SettingsDetailScreens.kt`. Its layout now lives
in `AboutScreen.kt`; the About navigation still opens the same screen.

## Changes made on December 2, 2026

Paths below start from `app/src/`.

| File | Purpose |
| --- | --- |
| `main/java/com/app/easyremind/ui/screens/AboutScreen.kt` | About page, team names, and circular member photos |
| `main/java/com/app/easyremind/ui/components/ReminderDropdown.kt` | Compact, scrollable Reminder dropdown with selected-row highlight and arrow |
| `main/java/com/app/easyremind/ui/screens/ClassEditorScreen.kt` | 1- and 2-minute options, required-field messages, and Reminder dropdown |
| `main/java/com/app/easyremind/ui/screens/SettingsDetailScreens.kt` | Default Reminder options and dropdown; old About layout moved out |
| `main/java/com/app/easyremind/util/Validation.kt` | Accepts 1- and 2-minute reminder values for saving and importing |
| `test/java/com/app/easyremind/ReminderMathTest.kt` | Tests short reminder values |
| `test/java/com/app/easyremind/RequiredFieldsTest.kt` | Tests missing required fields and optional instructor/room |
| `androidTest/java/com/app/easyremind/RepositoryValidationTest.kt` | Isolated device tests for input checks, backups, and database persistence |

The Home long-press menu was added and then removed at your request. Holding a
subject has no action; tapping it still opens the details. No bottom sheet was applied.

## View the update

Open this project in Android Studio and press Run with the phone selected.
Install as an update; do not uninstall the app if you want to retain saved classes.

The built installer is `app/build/outputs/apk/debug/app-debug.apk`.
