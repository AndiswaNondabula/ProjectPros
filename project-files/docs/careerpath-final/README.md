# CareerPath

**CareerPath is a collaborative academic project by Andiswa Nondabula and Zoë Le Grange.** It helps high-school learners explore careers and university courses using their interests and academic results.

This update uses the final full ProjectPros submission supplied by the team. It includes the Android application, PHP backend, database structure and reference data prepared for a public source repository.

**Status:** Coursework prototype. Source and packaging have been reviewed; a new Android build, PHP execution, database import and end-to-end run have not been verified. The current authentication/reset implementation requires further work before use with real accounts.

## Student and administrator journeys

| Area | Source implementation |
| --- | --- |
| Accounts | Student registration and login, role-dependent home screens, logout, profile editing and account deletion requests. |
| Profile updates | Personal details and validated username changes, with the local session updated after a successful rename. |
| Academic results | Add subject/mark rows, validate marks from 0–100, submit/update results and request an APS report. |
| Career-interest quiz | Load questions, choose agreement responses, navigate questions, submit answers and view quiz reports. |
| Career choices | Read career descriptions, save selections, view chosen careers and remove choices. |
| Courses and universities | Browse/bookmark courses; view related universities, APS and subject requirements, qualification indicators, websites and bursary links. |
| Administrator tools | Create careers and quizzes; create/delete courses and universities; create/update course requirements. |
| User feedback | Custom confirmation dialogs for account, marks, career, course, university and quiz actions. |

The login screen also includes a password-reset interface, but its current backend has implementation defects documented in [Project status](PROJECT_STATUS.md). It is not presented as a verified working reset service.

The administrator quiz editor supports six RIASEC trait categories. Local dashboard suggestions also use fixed score thresholds. These are coursework guidance features, not a validated psychometric assessment or a guarantee of admission. Included course requirements are project reference data, not current admissions advice.

## What this project demonstrates

- Collaboration on an Android application with student and administrator workflows.
- Java activities, fragments, adapters, dynamic forms and reusable dialogs.
- XML layouts, Material Components and AndroidX integration.
- Client/server JSON requests using Retrofit, Gson and Volley.
- PHP endpoints and a relational MySQL/MariaDB data model.
- Academic mark validation, quiz/report flows and related career/course/university data.

## Repository layout

| Location | Contents |
| --- | --- |
| [`app/`](../../app/) | Android source, layouts and assets. |
| [`gradle/`](../../gradle/) and root Gradle scripts | Submitted Android build configuration and wrapper. |
| [`backend/careerpath_api/`](../../backend/careerpath_api/) | PHP endpoints, Composer manifests and configurable mail settings. |
| [`backend/database/`](../../backend/database/) | Database schema and reference seed data, with original personal records excluded. |
| This documentation folder | Overview, setup requirements and source-review status. |

## Technology

| Component | In the supplied source |
| --- | --- |
| Android application code | Java |
| Interface | XML, Material Components and AndroidX |
| Client networking | Retrofit, Gson, Volley and OkHttp |
| Local session state | SharedPreferences |
| Backend | PHP, PDO MySQL and MySQLi |
| Database | MySQL/MariaDB schema with 23 tables |
| Mail dependency | PHPMailer, locked by Composer; mail/reset implementation needs review |
| Android build | Gradle Kotlin DSL; AGP 8.7.3; Gradle wrapper 8.13; Kotlin plugin 2.2.0 |
| Android SDK | Compile/target 36; declared minimum 24 |

## Explore the implementation

Android classes are in [`app/src/main/java/com/example/careerpath/`](../../app/src/main/java/com/example/careerpath/).

| Area | Useful starting points |
| --- | --- |
| Entry, registration and login | `MainActivity`, `CreateProfile`, `LoginFragment` |
| Student home and profile | `HomePageFragment`, `ProfileFragment` |
| Marks and reports | `SubmitMarksFragment`, `UpdateMarksFragment`, `ApsReportFragment`, `QuizReportFragment` |
| Quiz | `QuizStartActivity`, `QuizActivity`, `QuizCompletionActivity` |
| Career choices | `CareerChoiceActivity`, `CareerAdapter`, `ViewChosenCareersFragment` |
| Courses and bookmarks | `ViewAllCoursesActivity`, `ViewBookmarkedCourses`, `CoursesAdapter`, `BookmarkedCoursesFragment` |
| Administration | `AdminHomePage`, the `Create*`/`Delete*` classes and `UpdateUniversityRequirementsFragment` |
| API contracts | `CareerPathApi`, `apiHandler` and the corresponding PHP files |

## Run and assess the project

Start with [Setup](SETUP.md). The backend must run on the development host, and the Android API address must point to it. Public database files contain reference content, but no original accounts, passwords, reset tokens, marks or personal reports. Create fresh local test accounts.

The submitted Android toolchain needs alignment: compile SDK 36 is above the officially supported maximum for AGP 8.7. Other source-level issues include quiz answer restoration, quiz selection, duplicate bookmark requests and the backend authentication/reset implementation. [Project status](PROJECT_STATUS.md) describes these precisely and records what was checked.

## Collaboration and history

The submission documents credit **Andiswa Nondabula and Zoë Le Grange**. This final-source update belongs in the existing ProjectPros repository as a normal new commit. Keep its live contributor history, credits and licence notices.

The archive's older `.git` directory is excluded. No individual feature ownership or contribution percentage is inferred from that snapshot. Privacy preparation is described in the status document; the original uploaded archives remain unchanged.
