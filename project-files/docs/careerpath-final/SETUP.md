# Local setup

This is a source setup guide for the supplied coursework project. It has not been reproduced in this preparation environment. Use local test data; the authentication and reset defects in [Project status](PROJECT_STATUS.md) need correction before deployment with real accounts.

## 1. Backend prerequisites

The submission's historical setup uses XAMPP with Apache and MySQL. A compatible PHP web server and MySQL/MariaDB environment can serve the same code.

Required components include:

- PHP with **PDO MySQL** and **MySQLi** enabled. The source uses [PHP arrow functions](https://www.php.net/manual/en/functions.arrow.php), introduced in PHP 7.4; use a currently supported compatible PHP release.
- MySQL or MariaDB for the supplied schema.
- Composer to install the dependency locked in `composer.lock`: PHPMailer 7.0.0.

In `backend/careerpath_api/`, run:

```bash
composer install
```

The generated `vendor/` folder is ignored by Git. Composer installation and PHP syntax/runtime checks were not performed during packaging.

## 2. Create an empty local database

Create a new, empty database named `careerpath`. Using phpMyAdmin's import function or your SQL client, import these files in order:

1. [`schema.sql`](../../backend/database/schema.sql)
2. [`reference_seed.sql`](../../backend/database/reference_seed.sql)

The first file contains all 23 table definitions plus indexes and relationships. The second contains reference content for 11 tables: careers, courses, universities, requirements, course relationships and quizzes. Original personal data and account credentials are absent.

Use a new database for this import. The supplied schema has no drop-existing-table instructions and has not been imported in this environment. See the [database notes](../../backend/database/README.md) for account creation and data scope.

The original PHP files use local development database settings. If your local database host, database name or credentials differ, update all four connection locations consistently in your private development copy:

- `db_connect.php` — PDO connection exposed as `$pdo`.
- `create_course.php` — separate PDO connection.
- `add_career_option.php` — MySQLi connection.
- `delete_quiz_attempt.php` — MySQLi fallback connection.

Keep any real replacement credentials out of commits. The retained defaults use local/loopback hosts, generic local development usernames and empty passwords; they are not production configuration.

## 3. Serve the API at the expected path

Copy `backend/careerpath_api/` into your local web server's document root. With XAMPP, a matching location is:

```text
xampp/htdocs/careerpath_api/
```

The Android source uses:

```text
http://10.0.2.2/careerpath_api/
```

For the Android emulator, `10.0.2.2` maps to the development host's loopback interface. A physical device needs a server address it can reach. See [Android emulator networking](https://developer.android.com/studio/run/emulator-networking-address).

This base address is duplicated in five places, all under the Android Java package:

1. `apiHandler.java`: `BASE_URL`.
2. `apiHandler.java`: the separate URL in `getQuizQuestions()`.
3. `RetrofitClient.java`.
4. `network/ApiClient.java`.
5. `BookmarkedCoursesFragment.java`: inline Retrofit construction.

Keep all five addresses consistent. Review the manifest and `res/xml/network_security_config.xml` if the host or protocol changes. The historical submission guide used a different directory spelling; use the directory that matches the actual client URL.

## 4. Optional local mail configuration

The original embedded SMTP values have been removed. To configure a test mail account locally:

1. Copy `mail_config.local.example.php` to `mail_config.local.php` in the API directory.
2. Fill in the test provider's settings in the local copy.
3. Keep `mail_config.local.php` out of Git; the supplied backend `.gitignore` already excludes it.

`mail_config.php` reads that local array and exposes the constant names used by the original mail helper. Without a local file, it uses empty credentials and inert example settings. No `.env` loader is installed.

Configuring mail does not fix the existing reset flow. Its mail helper return contract, password-format mismatch, token disclosure and debug/TLS settings are documented in [Project status](PROJECT_STATUS.md). No email was sent during preparation.

## 5. Review the Android build configuration

| Setting | Retained value |
| --- | --- |
| Android Gradle plugin | 8.7.3 |
| Gradle wrapper | 8.13 |
| Kotlin plugin | 2.2.0 |
| Compile / target SDK | 36 / 36 |
| Minimum SDK | 24 |
| Java source/target and Kotlin JVM target | 11 |
| View binding | Enabled |
| Application ID | `com.example.careerpath` |

AGP 8.7 documents API 35 as its maximum supported API. Android's API support table lists AGP 8.9.1 as the minimum for API 36. Align the toolchain in a reviewed build change; the submitted versions have been retained here. AGP 8.x requires JDK 17 to run, separately from the Java 11 source setting.

The Java and Kotlin example tests also duplicate the same fully qualified test class names. Reconcile these templates before relying on the test tasks. Several library dependencies are declared more than once at differing versions.

Official references:

- [AGP 8.7 compatibility](https://developer.android.com/build/releases/agp-8-7-0-release-notes)
- [Minimum tools for Android API levels](https://developer.android.com/studio/releases#api-level-support)
- [Kotlin Gradle plugin compatibility](https://kotlinlang.org/docs/gradle-configure-project.html)

## 6. Run after setup and build alignment

Open the folder containing `settings.gradle.kts` in Android Studio, select the Gradle JDK, install the selected Android SDK and sync dependencies. Start the local web/database services, select a device/emulator and run the `app` configuration.

Create fresh test accounts and verify registration/login, profile updates, marks, quizzes, reports, career choices, courses, bookmarks and administrator operations. The status document identifies defects to address while doing that verification.

No successful build, server startup, database import or end-to-end test is claimed by this guide.
