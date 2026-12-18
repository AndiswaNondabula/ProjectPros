# Project status and packaging notes

## Authoritative snapshot

This update uses the full `ProjectPros.zip` submission supplied after the standalone Android archive. The full submission has a different Android working tree, PHP endpoints and a SQL export. Its Android source supersedes the earlier supplied snapshot for this package.

The submission documents identify **Andiswa Nondabula and Zoë Le Grange** as the team. Private declarations, student identifiers, original database records and raw submission PDFs are not included in the public update.

## Validation performed

- Reviewed the Android flows, API declarations and changed source against the full submission.
- Reviewed backend configuration, database table structure, mail/reset behavior and source-level integration issues.
- Compared retained files with the supplied archive, allowing only the documented privacy/configuration changes below.
- Checked packaged XML, relative documentation links, Gradle wrapper/archive integrity and excluded-file rules.
- Separated database structure and whitelisted reference inserts from personal/account data using a quote/comment-aware SQL statement parser.

No Android build, PHP execution, database import, live endpoint request, email transmission or end-to-end session was performed. PHP, Composer, MySQL/MariaDB and an Android SDK were unavailable in the preparation environment. The included Android tests are templates, not application behavior coverage.

## Current Android findings

| Area | Finding |
| --- | --- |
| Build support | Compile/target SDK 36 is paired with AGP 8.7.3, whose supported maximum is API 35. Align the toolchain before claiming a reproducible build. |
| Dependencies/tests | Several libraries have differing direct/catalog versions. Java/Kotlin template tests duplicate class names. Consolidation and test repair remain outstanding. |
| Quiz answer restoration | `getSelectedAnswer()` maps Strongly Agree to 5, while `selectRadioButton()` maps 5 to Strongly Disagree. Revisiting a question can reverse the selected non-neutral answer. |
| Quiz selection | Admin creation uses quiz ID 2; the student flow loads/submits quiz ID 1. There is no connected quiz selector. |
| Quiz fallback | Failed loading activates 20 mock questions. A toast/question text distinguishes them, but the main button still says “Start Quiz”; submission still calls the backend. |
| Bookmarks | Adapter and host callbacks can both send the same mutation for one tap. |
| APS-only requirements | The new APS-only selection label is sent as a literal required subject, and the PHP filter does not normalize that new label. |
| Reset feedback | Login reset callbacks display success text without inspecting the JSON `status`; they do not establish that delivery or password update succeeded. |
| API consistency | The base URL is duplicated. Some declared route names lack matching PHP filenames; unused helpers remain. Match active client methods to server endpoints during testing. |
| Transport/logging | The app permits HTTP and Retrofit body logging is unconditional. Real deployment requires HTTPS and removal of sensitive logging. |

The newer source fixes earlier profile-deletion navigation, supports username changes, disables direct password editing in the profile and wires the home career shortcut. Those old defects are not treated as current findings here.

## Current backend findings

| Area | Finding |
| --- | --- |
| Password handling | Registration stores the supplied password directly and login compares it directly. Password reset writes a bcrypt hash, but login does not call `password_verify()`. The formats are inconsistent. |
| Reset mail result | The request endpoint destructures the result of `sendMail()` even though that helper returns `void`. |
| Reset token disclosure | Normal success/failure responses include the reset token. Setting `DEV_ECHO_TOKEN` to false only affects the exception branch and does not resolve this behavior. |
| Mail debugging/TLS | The helper enables SMTP debug logging and disables peer/name verification. These development settings were not rewritten in the packaging task. |
| Authorization | Reviewed endpoints rely on client-supplied identifiers without a demonstrated session/token authorization layer. Android role navigation is not a server-side permission check. |
| Database API mismatch | `fetch_courses.php` includes the PDO connection loader but uses `$conn`, which that loader does not create. |
| Route names | Declared client names include `delete_bookmark_course.php` and `get_chosen_career.php`; the supplied server filenames differ. Verify the paths actually used by each screen. |

These are source findings, not claims that each issue was reproduced at runtime. The project should remain a local coursework demonstration until authentication, authorization, reset handling and transport are repaired and tested.

## Privacy and configuration changes

- Excluded `.git`, IDE/build caches, local machine paths, APKs, runtime logs and the duplicated nested software ZIP.
- Removed the unused legacy Android direct-database connector containing embedded database credentials. No Java caller references it; the final backend uses MySQL/MariaDB.
- Changed two real-looking email/phone display examples to neutral Android hints.
- Replaced embedded SMTP configuration with a loader for ignored `mail_config.local.php`, plus an inert example. All original constant names remain available. `DEV_ECHO_TOKEN` defaults to false, but the endpoint disclosure described above remains to be fixed.
- Omitted the original PHP registration log.
- Retained all **23 database table schemas**, with reference inserts for **11 non-personal tables**. Excluded original accounts, password values, reset tokens, marks, reports, bookmarks and user choices. Private data tables are created empty.
- Added documentation and ignore rules. Other retained application/backend/build files remain byte-identical to the full submission.

The original uploaded archives and PDFs remain unchanged. No original credentials or personal database rows are included in the prepared update.

## History and credentials

The full archive's older local Git history still ends at `02e753a`, dated 2 September 2025, and differs from the final working files. It is not a current live-repository snapshot. Update a fresh/synchronized clone of ProjectPros and retain its `.git` so the actual shared contributor history remains intact.

The removed Android connector also appears in the archived history. A normal new commit removes it from the latest source, not from earlier commits. If the embedded database/SMTP credentials are still active, their owners should change them, especially if previous copies were shared. The live repository could not be inspected to establish whether those values were publicly exposed.

No licence assignment or contributor-history rewrite was performed.
