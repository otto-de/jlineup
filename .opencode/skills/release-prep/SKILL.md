---
name: release-prep
description: Prepare and perform a JLineup release (version bump, HISTORY.md, docs/Dockerfile version references, Chrome/AL2023 versions, release workflow, next SNAPSHOT). Use when the user says "prepare release", "release JLineup" or "next release".
---

# JLineup release preparation

Derived from the 6.5.0 release (for example commits `1a510f0e` "chore: Release 6.5.0" and `84f9157a` "chore: Next snapshot").
Compare with `git show 1a510f0e --stat` if unsure about the scope.

Rules:
- Never push, tag, trigger the release workflow or publish without explicit user confirmation.
- Work through the steps in order. Track them with a todo list so none are forgotten.
- Ask the user for the release version if not given (check `jlineup_version` in `build.gradle` and `HISTORY.md` first).
  Suggest one from the commits of step 1.3: any `feat` commit → minor bump (e.g. 6.6.0), only fixes/updates → patch bump.

## 1. Preconditions
1. `git status` is clean, on `main`, up to date with origin.
2. `git tag --sort=-version:refname | head -3` gives the previous release tag (`vX.Y.Z`).
3. Collect changes: `git log <prev-tag>..HEAD --no-merges --pretty='- %h %s'`.
4. CI on `main` is green (`gh run list --branch main --limit 5`).

## 2. Update Chrome / Amazon Linux versions
1. Run `scripts/check-latest-versions.sh` to see the latest versions.
2. Run `scripts/check-latest-versions.sh --update` (writes `.chrome-version`, `.al2023-version`
   and syncs ARG defaults in `lambda/Dockerfile`, `lambda/Dockerfile.chrome`, `lambda/Dockerfile.firefox`).
3. Run `scripts/check-latest-versions.sh --check` and `--check-cdp` (the latter only warns).
   If `--check` fails, run `scripts/check-latest-versions.sh --sync` (offline, only syncs the Dockerfile defaults).
   `lambda/Dockerfile.webkit` is intentionally not synced: it has no Chrome/AL2023 build args.

## 3. Set the release version
Replace the old version (`<old>` = previous release, e.g. `6.4.0`) with `<new>` in:
- `build.gradle`: `def jlineup_version = "<new>"` (the current value may be a patch snapshot like `6.5.1-SNAPSHOT`
  even for a minor release: set it to `<new>`, don't just remove `-SNAPSHOT`)
- `README.md`: the `wget` URL and the "JLineup <new> was tested successfully..." sentence
- `docs/CLI.md`, `docs/LAMBDA.md` (two wget URLs: cli-lambda, web-lambda), `docs/WEB.md`: Maven Central download URLs
- `web/Dockerfile`, `web/Dockerfile.chrome`, `web/Dockerfile.firefox`, `web/Dockerfile.webkit`: jlineup-web jar URL

Do not rely on the list above alone. Find every version-pinned download link in docs, scripts and Dockerfiles:

```
grep -rnE "maven2/de/otto|releases/download|<old with dots escaped, e.g. 6\.5\.0>" . \
  --exclude-dir=node_modules --exclude-dir=build --exclude-dir=.git \
  --exclude=HISTORY.md --exclude=pnpm-lock.yaml --exclude-dir=.opencode
```

The plain `<old>` pattern can match unrelated version numbers (e.g. library versions in `build.gradle`).
Check every hit and only change links/jar names that refer to a JLineup artifact.

- Replace all links that point to a specific `<old>` version (Maven Central URLs, GitHub release download URLs,
  jar file names, docker/shell scripts in `scripts/`, `docs/`, `web/`, `lambda/`, `cli*/`, `*.yaml` samples) with `<new>`.
  Both the path segment and the file name carry the version, e.g. `.../jlineup-cli/<old>/jlineup-cli-<old>.jar`.
- Do NOT replace ` Since: <old>` lines in `docs/CONFIGURATION.md` or entries in `HISTORY.md`: they are historical.
- Re-run the grep afterwards. Remaining hits must be only those historical references.
- Links using `latest` or no version need no change.

## 4. HISTORY.md
Rename the top `## Release <x>-SNAPSHOT` heading, whatever its version (e.g. `6.5.1-SNAPSHOT` for a 6.6.0 release),
to `## Release <new> - YYYY-MM-DD` (today's date). Keep its entries.
Only if there is no SNAPSHOT heading at all, create the `## Release <new> - YYYY-MM-DD` section at the top.
Entries are `* Feature:`, `* Bugfix:`, `* Update:` (or `* Experimental feature:`) with continuation lines aligned.
Check against the commit list from step 1 that every user-visible change is covered:
- feat/fix commits get their own entry
- dependency bumps are summarized in one `* Update:` line (Spring Boot, Selenium, Gradle, Chrome version from `.chrome-version`, Amazon Linux version from `.al2023-version`, ...)

The release workflow fails if the `## Release <new>` section is missing, and it extracts the notes from this file.

## 5. Docs for new options
For every new config option or CLI flag in this release, make sure `docs/CONFIGURATION.md` (and `docs/CLI.md` if relevant)
documents it and has ` Since: <new>` after the option's details block.

## 6. Verify locally
- Use Java 21 (as the release workflow does).
- `./gradlew clean build` (add `installBootDist` if you want the same as CI).
- Frontend: `pnpm install --frozen-lockfile && pnpm -r test`.
- `./gradlew jreleaserConfig` is only needed if JReleaser config changed.

## 7. Commit and push (ask first)
- Before committing, show the user a summary: old → new version, changed files (`git status --short`), the new `HISTORY.md` section, Chrome/AL2023 versions.
- Commit message: `chore: Release <new>`
- Push to `main` after the user confirms.

## 8. Trigger the release (ask first)
`gh workflow run release.yml -f version=<new>`

The workflow validates that `build.gradle` matches the input, builds native binaries, runs tests with all browsers,
publishes, and runs `jreleaserFullRelease` (GitHub release + tag `v<new>` + Maven Central).
Watch with `gh run watch`. On failure, the `jreleaser-output` artifact has the logs.

## 9. After the release
1. Verify: tag `v<new>` and GitHub release exist (`gh release view v<new>`), native binaries are attached,
   `https://repo1.maven.org/maven2/de/otto/jlineup-cli/<new>/` appears (can take a while).
2. Bump to the next snapshot in `build.gradle`: `def jlineup_version = "<next-patch>-SNAPSHOT"`
   (next patch of the version just released, e.g. `6.5.1-SNAPSHOT` after 6.5.0). Commit as `chore: Next snapshot`.
3. Always add a new `## Release <next-patch>-SNAPSHOT` heading at the top of `HISTORY.md` (in the same commit),
   so the next cycle has its working section. If a feature later makes it a minor release, rename the heading then.
4. Push after the user confirms.

## If the release workflow fails
- Look at the `jreleaser-output` artifact first.
- If it failed before publishing (nothing tagged, no release, nothing on Maven Central), just fix the cause and re-run.
- Check whether tag `v<new>`, a GitHub release/draft or Maven Central artifacts already exist (`git ls-remote --tags origin`, `gh release list`).
- Before re-running, delete a leftover tag/draft release only after explicit user confirmation. Published Maven Central
  artifacts cannot be removed: in that case release a new patch version.

## Manual alternative
`./release.sh` does the release locally via JReleaser; it needs `~/.jreleaser/config.toml` with GPG, Maven Central and GitHub credentials.
Prefer the GitHub workflow.
