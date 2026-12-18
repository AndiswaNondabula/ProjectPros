# Update the existing ProjectPros repository

Target: <https://github.com/AndiswaNondabula/ProjectPros>

Use this package to make the final CareerPath source the current version in the existing repository. A normal update commit preserves earlier work and contributor history. Do not delete the repository, reinitialize Git, import the original ZIP's `.git` directory or force-push over the shared branch.

## Package contents

- `project-files/`: the final Android app, PHP backend, sanitized database files and build files, plus `docs/careerpath-final/` with an overview, setup requirements and status notes.
- `README_INTRO_TO_PASTE.md`: a short introduction to place at the top of the repository's existing README, keeping existing credits and notices.
- `GITIGNORE_ADDITIONS.txt`: ignore rules to append to the existing `.gitignore`.
- This guide: the manual GitHub Desktop workflow.

The upload archive was compared with its own older Git snapshot. The current live repository could not be read through the available GitHub connection. Start with a fresh clone to preserve whatever changes and contributor commits the live repository actually contains.

## 1. Clone the existing repository into a new folder

1. Open GitHub Desktop.
2. Choose **File → Clone repository → URL**.
3. Enter `https://github.com/AndiswaNondabula/ProjectPros`.
4. Choose a new empty local location, such as `Documents/GitHub/ProjectPros-final-update`.
5. Click **Clone**.
6. Select the repository's current default branch under **Current Branch**. The archived copy used `master`; use the branch shown for the live repository.
7. Click **Fetch origin**, and **Pull origin** if offered. The new clone should have no local edits before the next step.

Use the GitHub account that already has access to this shared repository. These instructions do not require changing the GitHub connection in ChatGPT. If Desktop offers to create a fork instead of publishing to ProjectPros, check the account/repository access before continuing.

## 2. Create the update branch

Choose **Current Branch → New Branch**, name it `final-careerpath-submission`, and base it on the current default branch you just fetched. Click **Create Branch**.

This branch gives the team a reviewable update while the existing default branch retains the previous version until the change is merged.

## 3. Replace the Android application files

1. Extract this ZIP outside the cloned repository.
2. In GitHub Desktop, choose **Repository → Show in Explorer**.
3. Identify the Android project folder: it contains `app`, `gradle` and `settings.gradle.kts`. The archived repository has these at its root. If the live layout differs and you cannot identify that folder, check the layout before deleting anything.
4. In this new clone, delete **only the old `app` folder**. The final version removes obsolete classes/layouts, and the archived app folder also contained the unused connector excluded for credentials. Pasting over it would leave those files behind.
5. Open this package's `project-files` folder. Copy **its contents** into the Android project folder from step 3. Replace matching build files when Windows asks.
6. Keep the clone's `.git` folder. Also keep `.github`, existing root README/`.gitignore`, `LICENSE`, `NOTICE`, contributor files, unrelated backend/server/database folders and other shared documents. The package adds the final API under `backend/careerpath_api/` and sanitized SQL under `backend/database/`; if those exact destinations already contain team changes, review them before replacement.

The package does not supply a root README or root `.gitignore` to overwrite the live repository's existing versions. Its documentation uses the dedicated `docs/careerpath-final/` directory. If that directory already exists with team changes, review those files before replacing them.

Do not copy the original `CareerPath.zip` or its archived `.git` into this clone. The prepared package contains no Git history and no automatic upload script.

## 4. Update the overview and ignore rules

Open the repository's root `README.md` in a text editor. Add the contents of `README_INTRO_TO_PASTE.md` above the existing text, preserving current contributor credits and licence notices. If no root README exists, create `README.md` with that introduction. Keep the `.md` extension.

Open the existing root `.gitignore` and append the contents of `GITIGNORE_ADDITIONS.txt`. Preserve existing rules, since they may cover other shared components. If no `.gitignore` exists, create one using those rules.

The introduction assumes the Android app is at the repository root. For an Android project nested under another folder, adjust its documentation link to include that folder.

If the fresh clone contains a tracked `.idea` folder, it can be deleted as a separate reviewed cleanup in this commit. Ignore rules alone do not stop Git tracking files already committed. No cleanup of the repository's `.git` is needed.

## 5. Review and commit

Return to GitHub Desktop and inspect **Changes**:

- Confirm **Current Repository** is ProjectPros and **Current Branch** is `final-careerpath-submission`.
- Expect a mix of additions, modifications and deletions within `app/`.
- Check that `app/src/main/java/com/example/careerpath/data/db/DatabaseConnector.java` is absent from the final tree; it appears as a deletion if the live clone tracked it. Confirm that no `.git`, build cache, APK, original database dump, registration log or local credential file is being added.
- Confirm backend folders, licence notices and contributor files have not been deleted.
- Check the commit identity belongs to you. Keeping the existing history preserves earlier contributors; do not guess someone else's name/email in a co-author trailer.

Use this commit summary:

```text
Update CareerPath to the final submitted project
```

Click **Commit to final-careerpath-submission**, then **Publish branch**. If the branch is already published, the button may say **Push origin**.

## 6. Merge through a pull request

Click **Preview Pull Request**, check that the base is the existing repository's default branch and the compare branch is `final-careerpath-submission`, then choose **Create Pull Request**.

Suggested title:

```text
Update CareerPath to the final submitted project
```

Suggested description:

```markdown
The current repository contains an earlier CareerPath snapshot. This update brings in the final submitted Android app, PHP backend and database structure while preserving the existing project history and contributor credits.

Changes:
- Replace the Android app source and remove superseded source/layout files.
- Include the final build configuration, project assets, PHP backend and sanitized database schema/reference seed.
- Add an overview, backend setup requirements and source-review notes.
- Omit an unused legacy database connector, original account/activity rows and a registration log; externalize SMTP credentials and use neutral contact-field hints.

Validation:
- Source and configuration reviewed; packaged XML, documentation links and archive structure checked.
- Full Android build and end-to-end backend/device testing have not been performed.
- Backend/database source is included, but authentication/reset and other documented prototype issues still need repair and testing.
```

Review the changed files and follow any repository review/check requirements. When the update is ready and GitHub permits it, click **Merge pull request → Confirm merge**. A normal merge keeps the existing commits as ancestors; no history rewrite is involved.

After merging, open the repository's default branch. Verify the final app files and the new overview link are visible. In Desktop, switch back to the default branch and fetch/pull the merged update.

## Credential finding

The unused connector contains database credentials in the original upload and in its archived commit history. The full upload also contained SMTP credentials and a registration log, which are excluded from the prepared public package. The prepared current source excludes it, but a new commit cannot erase earlier copies. If the embedded database or SMTP credentials are still active, their owners should change them, especially if previous copies were shared. No credential values are included in this package, and no database connection was attempted.

## Build and backend status

This update packages the final full submission; it is not a claim of a new successful build. The overview documents the Android toolchain issue, included backend/schema and source-level follow-up work. Database structure and reference data are provided without original personal/account rows. Use fresh local test data and keep real credentials out of Git. The original submission PDFs, declarations, nested software ZIP and raw database export remain outside this public package.

## GitHub references

- [Clone with GitHub Desktop](https://docs.github.com/en/desktop/adding-and-cloning-repositories/cloning-and-forking-repositories-from-github-desktop)
- [Create and publish a branch](https://docs.github.com/en/desktop/making-changes-in-a-branch/managing-branches-in-github-desktop)
- [Review and commit changes](https://docs.github.com/en/desktop/making-changes-in-a-branch/committing-and-reviewing-changes-to-your-project-in-github-desktop)
- [Create a pull request](https://docs.github.com/en/desktop/working-with-your-remote-repository-on-github-or-github-enterprise/creating-an-issue-or-pull-request-from-github-desktop)
