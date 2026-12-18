# Database files for the public project

The original database export contains application accounts and personal activity records. Those rows are intentionally excluded here.

## Included files

| File | Contents |
| --- | --- |
| `schema.sql` | All 23 table definitions, indexes, auto-increment column attributes and foreign-key relationships from the final submission. Previous counter values were removed. |
| `reference_seed.sql` | Career, course, university, requirement, relationship and quiz reference content from 11 tables. |

The following tables remain empty after import: `user`, `admin`, `student`, `academicrecord`, `aps_report`, `career_choice`, `course_bookmark`, `password_resets`, `quiz_answer`, `quiz_report`, `student_aps` and `student_university`.

Reference data is coursework content and is not maintained as a current source of university admissions requirements.

## Import order

Create a new, empty local database named `careerpath`. Select that database in phpMyAdmin or your SQL client, then import `schema.sql` followed by `reference_seed.sql`.

These files do not drop existing tables. Foreign-key checks are temporarily disabled while each file is imported, then re-enabled. The extraction and allowed-table scope were checked statically, but the SQL has not been executed against MySQL/MariaDB in this preparation environment.

## Fresh test accounts

No original login credentials or pre-created demo account are provided. Create a new local student account through the app after configuring the backend. Use made-up test details and a password used only for this local prototype, since current password storage requires repair.

The submission specifies that administrator accounts are provisioned manually by the team. For a disposable local test database, a developer can promote a freshly created test user by changing that user's `userType` to `Admin` and inserting the same username into `admin`. This is local test setup, not a public administration endpoint; do not alter real/shared accounts to follow a demonstration guide.

See [Setup](../../docs/careerpath-final/SETUP.md) and [Project status](../../docs/careerpath-final/PROJECT_STATUS.md) for configuration and authentication/reset limitations.
