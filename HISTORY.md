# JLineup Release History

## Release 6.5.2-SNAPSHOT

## Release 6.5.1 - 2026-12-10
* Bugfix: The `hover-selector` feature didn't work in real headless chrome
  environments, escpecially in the lambda docker image. A fix was applied
  that applies a command line parameter to the chrome process to enable mouse events in headless mode.
* Update: Chrome 160.0.8195.19, Amazon Linux 2023.12.20261209, Gradle 9.9.3, AWS SDK and GitHub Actions updates.

## Release 6.5.0 - 2026-11-30
* Experimental feature: New options `hover-selector` and `wait-after-hover` (default: off) move the pointer over
                        the first element matching a CSS selector before the screenshots of a page are taken, so
                        `:hover` states can be compared. The pointer is moved back to 0,0 afterwards.
                        `fail-if-selectors-not-found` also applies to the hover.
* Bugfix: The HTML report template works with Thymeleaf 3.1.7 and OGNL 3.4 (Spring Boot 4.2.0) again. The parameters
          of the difference image clicks are passed as `data-click-*` attributes.
* Bugfix: The native binaries work with Selenium 4.54, which creates bean getters with `LambdaMetafactory` at runtime.
* Update: Dependency updates (Spring Boot 4.2.0, Selenium 4.54.0, edison-core 4.2.0, GraalVM SDK 25.6.5.1, AWS
          dependencies, Gradle 9.9.2, Chrome 158.0.8127.88 in Lambda, Amazon Linux 2023.12.20261127). The unused
          janino dependency was removed and the fedora image of the WebKit Dockerfile is pinned.

## Release 6.4.0 - 2026-11-06
* Feature: The comparison of screenshots uses multiple threads now. The number can be set with the new job
           config option `compare-threads` (or `--compare-threads` on the command line), default is one thread per
           CPU core, reduced automatically if the heap is too small. The web server limits the screenshots that are
           compared at the same time by all jobs with `jlineup.max-compare-threads`.
* Update: Faster comparison: Screenshots with identical files are not decoded anymore, and the compression
          artifact detection (`ignore-compression-artifacts`) doesn't sum up a whole window for every different pixel
          anymore. With a `texture-tolerance` (in `ignore-compression-artifacts`) greater than 0, the lightness values are
          rounded to 3 decimals now, so pixels exactly at the threshold can be rated differently than before.
* Bugfix: The quick check for identical images considered images with swapped dimensions (and the same number of
          pixels) as equal.
* Feature: New three column layout in the HTML report (Before | After | Difference side by side, without slider).
           It can be switched globally with the new toggle next to the Focus button and is remembered in the browser.
* Bugfix: The Lambda Dockerfiles fell back to outdated defaults (Chrome 150, older Amazon Linux) if the
          build didn't pass `CHROME_MAJOR_VERSION`/`AMI_LINUX_2023_VERSION`. `scripts/check-latest-versions.sh`
          now keeps the defaults in sync with `.chrome-version` and `.al2023-version` (`--update` and new
          `--sync`), and `--check` reports differences.
* Update: New colors in the difference images (and the legend of the HTML report): Rejected pixels are bright red
          instead of white, and all accepted differences (look same, anti-aliasing, compression artifacts, image
          content) use dim colors, so rejected pixels stand out even between many accepted ones. Different sizes are
          dark gray. Look-same pixels don't get redder with the color distance anymore, and both anti-aliasing
          detections share one color.
* Feature: New option `ignore-compression-artifacts` (default: off) accepts small, noisy pixel differences of lossy
           images (JPEG, WebP, AVIF) that are encoded twice, i.e. by different CDN nodes. A pixel is accepted if its
           own color distance is small and the average colors of its surrounding square are the same. Besides `true`,
           it can be a group with `radius`, `max-pixel-color-distance` and `texture-tolerance`.
* Feature: New option `ignore-image-content` (default: off) accepts differences inside images whose URL and position
           didn't change, i.e. images exchanged in a CMS under the same URL. Layout, text and overlays on images are
           still compared. The report has switches between the screenshots with and without images.
* Feature: The reports have a "Download archive" button that saves the report page, `report.json`, `jlineup.log` and
           all screenshots as zip file (or into a local folder, where the browser supports it). The shared styles and
           scripts of `report.html` and `report_before.html` moved to a common fragment.
* Feature: Native Linux binaries of `jlineup-cli` and `jlineup-cli-lambda` (linux-amd64, linux-arm64) built with
           GraalVM Community Edition. They are built daily and attached to the GitHub releases, but not published
           to Maven Central.
* Bugfix: Screenshots of small viewports (i.e. 320px mobile) are not upscaled beyond their rendered width in the HTML
          reports anymore. The device pixel ratio is measured in the browser and stored in `files.json`.
* Bugfix: The legend of the difference images is rendered once and now shows for every context in the HTML report.
* Update: Dependency updates (Selenium 4.52.0, Guava 33.8.0, jsoup 1.24.1, AWS dependencies, Chrome
          157.0.8103.38 in Lambda, Amazon Linux 2023.12.20261102)

## Release 6.3.0 - 2026-10-26
* Feature: Direct upload of 'before' runs to the lambda S3 bucket (`POST /uploads`, then `POST /runs` with
           `beforeUploadId`), only in `jlineup-web-lambda`. Bypasses slow connections to the web server (e.g. SSM
           tunnels). With an optional `referenceHash`, an unchanged reference is uploaded only once and reused.
* Update: Dependency updates (Selenium 4.51.0, Spring Boot 4.1.2, Netty 4.2.18.Final, AWS SDK, Chrome
          156.0.8078.47 in Lambda, Amazon Linux 2023.12.20261026)

## Release 6.2.1 - 2026-10-06
* Feature: Configurable labels for the 'before' and 'after' screenshots in the HTML reports (default: "Before" and
           "After"), e.g. "Reference" and "Current" if a stored reference is compared with the current state.
           Set with `before-label` and `after-label` in the job config or with `--before-label` and `--after-label`
           on the command line, which override the config.
* Update: Dependency updates (Selenium 4.50.0 with Chrome 154 support, Chrome 154.0.8037.92 in Lambda,
          Amazon Linux 2023.12.20260930)

## Release 6.2.0 - 2026-09-29
* Feature: Web server accepts completed 'before' runs as upload (`POST /runs` as `multipart/form-data` with a
           tar.gz/zip archive of the run directory and an optional config). The imported run is in state
           `BEFORE_DONE` and the 'after' step can be triggered as usual. This can be used to have a stable
           set of 'before'-screenshots to compare the current state of a website against, e.g. for regression testing.
* Feature: A warning is logged if the browser versions of 'before' and 'after' step differ.
* Feature: "Expand all" / "Collapse all" button in the HTML reports to open all (visible) contexts at once.
* Bugfix: Fixed some resource leaks through lingering threads in the web server variants. This could lead to
          unresponsive services after a while.
* Update: Dependency updates (Chrome 154 in Lambda, Amazon Linux 2023.12.20260928)

## Release 6.1.0 - 2026-09-22
* Feature: Bundle files as zip when up- and downloading to/from S3 in lambda mode.
           This reduces the number of S3 requests, speeds up the process and saves resources.
* Update: Dependency updates (Chrome 153 support, etc.)

## Release 6.0.4 - 2026-08-31
* Update: Dependency updates (Chrome 152 support, etc.)
* Update: Improve resilience of lambda browser

## Release 6.0.3 - 2026-07-17
* Feature: Improved error messages for user-facing errors (HTTP check failures, timeouts, missing selectors).
           Error output now shows clean, actionable messages instead of verbose stack traces. Full stack traces are
           still available at DEBUG log level.
* Update:  Dependency updates (Selenium with Chrome 150 support, etc.)
* Internal feature: CI optimization - Firefox and non-headless Chrome tests now only run on scheduled builds, releases,
                    and manual workflow dispatch with `test-all-browsers: true`. This speeds up regular PR checks.

## Release 6.0.2 - 2026-06-18
* Update: This release includes a lot of dependency updates. Most noteworthy is Chrome 149 support.

## Release 6.0.1 - 2026-05-26
* Update: Reduce visibility of "action" buttons (that are rarely used) on web server reports page.

## Release 6.0.0 - 2026-05-19
* Feature: New improved and modernized HTML report format. It has a new design and is more interactive.
* Feature: Support for multiple lambda functions to run one for every browser flavor
* Feature: Prepared a webkit GTK lambda image, which can be used to test Safari-like rendering in a
           linux lambda
* Feature: PathConfig support — paths can now be specified as objects with `path` and `title` fields
* Feature: Edison status page shows configured lambda function names
* Feature: Manual run page has a Clear button above and below the editor
* Feature: Reports page supports retry, rerun-after, and start-after actions with confirmation modals

## Release 5.3.0 - 2026-04-15
* Feature: New `flaky-tolerance` config option to accept a flaky screenshot context if enough similar
           successful contexts exist in the run.
* Feature: Simple file locking for `runs.json` to reduce race conditions when multiple web instances
           share the same network file system.
* Bugfix:  Corrected `application/x-yaml` to `application/yaml` as the supported YAML content type
           in the web module's POST endpoint.
* Update:  Dependency updates (Chrome 147 in Lambda, Selenium 4.43.0, AWS SDK, AWS CDK)

## Release 5.2.1 - 2026-04-08
* Feature: The manual run page in the web module now uses YAML as its default editor format.
* Feature: The manual run editor supports switching between YAML and JSON formats with a toggle button,
  including live conversion between formats.
* Feature: Added a copy-to-clipboard button to the manual run editor.

## Release 5.2.0 - 2026-04-04
* Feature: Add support for YAML configuration files (alongside existing JSON support).
  Default config search order is `lineup.yaml` > `lineup.yml` > `lineup.json`.
  The `--format yaml|json` CLI option controls the output format for `--print-config` and `--print-example`.
  The web module accepts YAML via `Content-Type: application/yaml`.
* Feature: New `style` config option to inject custom CSS via a `<style>` element before taking screenshots.
  This is useful for hiding dynamic content like animations or ads.
* Feature: AWS Lambda region is now configurable via the `JLINEUP_LAMBDA_AWS_REGION` environment variable
  or the `--lambda-aws-region` CLI flag (default: `eu-central-1`).

## Release 5.1.2 - 2026-03-30

* Bugfix: Correct ordering of jobs on the reports page.
* Update: Dependency updates
* Update: Frontend tests are now part of the CI build.

## Release 5.1.1 - 2026-03-28

* Bugfix: Context path of the Spring Boot service is now correctly taken into account for all API calls in the web UI.

## Release 5.1.0 - 2026-03-27
* Breaking change: The legacy V1 JSON report format and legacy HTML report have been removed. Only the V2 report format is now supported.
                   The `reportFormat` field in `JobConfig` is no longer available.
* Feature: Row color in the web UI reports list now reflects the run state.
* Feature: The reports list is now manually updated in the background.
* Feature: You can now manually trigger the 'after' run for a specific report in the web UI, which is useful for test runs etc.
* Feature: The web UI offers a new admin endpoint to create a manual run with a custom configuration.
* Update: GSON dependency removed; affected classes converted to records.
* Update: End-to-end acceptance test added for the CLI Lambda to catch JSON serialization errors during lambda handling.

## Release 5.0.2 - 2026-03-25
* Bugfix: The lambda function did not work in some cases when the configuration included alternating cookies.

## Release 5.0.1 - 2026-03-24
* Bugfix: The lambda payload was not correctly deserialized in some cases, which lead to a NullPointerException.

## Release 5.0.0 - 2026-03-17
* Breaking change: The context hashes of the screenshot contexts are no integers but hexadecimal strings now.
                   This should not cause any problems but if you rely on the context hashes for some reason, you might need to adjust your implementation.
* Feature: You can optionally specify an S3 prefix for the lambda function to store screenshots and reports in a specific folder in your S3 bucket. This
           can be done by using the `JLINEUP_LAMBDA_S3_PREFIX` environment variable.
* Update: Spring Boot 4 is used in the web version now, which includes a lot of dependency updates, including Jackson 3.
* Update: All tests were migrated to JUnit 6

## Release 4.15.0 - 2026-02-20
* Feature: Generate report after before step to already see the reference shots.
* Update: Chrome 145 in lambda function, Selenium 4.41.0

## Release 4.14.3 - 2026-02-09
* Update: Lazy loading of images in report to improve performance.
* Update: Dependency updates

## Release 4.14.2 - 2025-11-29
* Feature: Add option to define scroll distance per screenshot in url config via `scroll-distance-factor` field.
           The factor is a value between 0 and 1 that is multiplied with the viewport height to define the scroll distance.
           The default that matches the known behavior is `1.0`. A value of or near `0`will lead to a near infinite
           number of screenshots until the timeout hits, so beware!

## Release 4.14.1 - 2025-11-05

* Dependency updates

## Release 4.14.0 - 2025-08-29

* Update: Support for Chrome 137 to 139 (other versions may still work well)
* Update: Switch to Spring Boot's dependency management for common dependencies
* Update: Selenium 4.35.0
* Update: Dependency updates

## Release 4.13.8 - 2025-06-27

* Feature: The web version exposed a prometheus endpoint now.
* Update: Selenium 4.33.0
* Update: Dependency updates

## Release 4.13.7 - 2025-05-06

* Update: Selenium 4.32.0
* Update: Dependency updates

## Release 4.13.6 - 2025-04-14

* Fix: Release 4.13.5 does not include executable jars

## Release 4.13.5 - 2025-04-11

* Update: Selenium 4.31.0
* Update: Further dependency updates
* Internal Feature: JReleaser is now used to release JLineup.

## Release 4.13.4 - 2025-03-26

* Update: Selenium 4.30.0
* Update: Further dependency updates

## Release 4.13.3 - 2025-03-14

* Bugfix: Also add cookies for browsing to setup-paths and cleanup-paths
* Dependency updates

## Release 4.13.2 - 2025-01-18

* Feature: Add possibility to override the browser version via environment variables, command line parameter or
  `settings.properties`. Use `JLINEUP_CHROME_VERSION` or `jlineup.chrome-version` to set the Chrome version and
  `JLINEUP_FIREFOX_VERSION` or `jlineup.firefox-version` to set the Firefox version. This can be useful if you want to
  use a specific browser version for your tests. The command line options are named `--chrome-version` and
  `--firefox-version`. Selenium will try to download the specified version and a matching driver if it's not already
  installed on the system.
* Breaking change: If you used `management.endpoint.loggers.enabled = true` in your application.properties for the web
  variant, please replace it with `management.endpoint.loggers.access = unrestricted` to enable the loggers endpoint.

## Release 4.13.1 - 2024-08-23

* Feature: Add security feature that limits the allowed urls to certain defined prefixes for the web version. You can
  define those prefixes in the application properties with the `jlineup.allowed-urls-prefixes` property.
* Update:  Selenium 4.23.1
* Update:  Further Dependency Updates

## Release 4.13.0 - 2024-07-07

* Bugfix: The `--crop-last-screenshot` option was adjusted to fill cropped areas with pixels in the background color to
  match screenshot sizes.
* Feature: It's possible to add a `message` field to the job config. This message is displayed in the report.
* Feature: There's a new `approval-link` field in the job config. If set, the report will contain a link to this URL in
  case of a difference. This can be used to directly approve the differences to continue a CI run.
* Improvement: The lambda browser retries on more error messages now to improve stability.
* Dependency updates

## Release 4.12.1 - 2024-05-17

* Bugfix: Possible NullPointerException in Pixelmatch implementation
* Update: Selenium was updated to 4.21.0

## Release 4.12.0 - 2024-05-15

* Improvement: Set some more Chrome options to try to improve deterministic rendering
* Improvement: The max detected color difference is now printed in the report, additionally
  the delta is visualized in the diff image (brighter means more difference)
* Feature: Add option to crop last screenshot to match the previous screenshots on a scrolling page.
  The cli parameter is `--crop-last-screenshot` and can be set to true or false (false is default).
  The `JLINEUP_CROP_LAST_SCREENSHOT` environment variable can be used to set this also (in lambda for example).
  If you prefer to use a settings.properties file you can set `jlineup.crop-last-screenshot=true` in there.

## Release 4.11.1 - 2024-05-07

* Feature: New additional anti-alias detection ported from Pixelmatch. Runs automatically if
  `ignore-anti-aliasing` is set to `true`.

## Release 4.11.0 - 2024-05-06

* Feature: Add `merge-config` field to the global config. The merge config can include a full config that is
  merged with the main config.
* Feature: Make max anti-alias color difference configurable via `max-anti-alias-color-distance` field in the
  site config.
* Improvement: Cookie, LocalStorage and SessionStorage values are now masked in the report and in logs to not
  accidentally leak sensitive data.
* Bugfix: The `setup-paths` and `cleanup-paths` feature did not work since introduction of the `--merge-config` option.

## Release 4.10.0 - 2024-04-10

* Feature: First release of the lambda module. You can now run the screenshots part of JLineup as a lambda function in
  AWS.

## Release 4.9.2 - 2023-12-19

* Dependency updates - especially Selenium 4.16.1

## Release 4.9.1 - 2023-10-05

* Feature: Add `--cleanup-profile` option to CLI to clean up the profile directory after a run.
* Feature: Add `jlineup.cleanupProfile` option to web version to clean up custom profile directories after a run.
  __If you use custom profile directories, you have to set this option to `false` to keep the profile.__

## Release 4.9.0 - 2023-08-16

* Bugfix: Recent changes to Chrome's webdriver management broke the automatic webdriver download
  This was realized through a change from the webdrivermanager library to Selenium's built-in driver manager
* **Breaking change**: Many dependency updates (Spring Boot 3, including the move from javax.servlet to
  jakarta.servlet packages) that bump the Java minimum requirements to Java 17.

## Release 4.8.4 - 2023-06-03

* Dependency updates

## Release 4.8.3 - 2023-03-09

* Bugfix: Add `--remote-allow-origins=*` to Chrome options to fix issues with Chrome 111 and the webdriver connection.
    * JLineup might update to Java 11 or 17 soon to switch to Java HttpClient
      (https://www.selenium.dev/blog/2022/using-java11-httpclient/).
    * Some background information: https://groups.google.com/g/chromedriver-users/c/xL5-13_qGaA/m/oTA9W3cQAgAJ
* Bugfix: Use screenshot height as truth for viewport height and print out a warning if it differs from the viewport
  height that is calculated via javascript. This should help us to overcome strange scrolling issues with Chrome 110+.

## Release 4.8.2 - 2023-02-22

* Bugfix: Chrome 110 crashed when specifying a `--user-data-dir` and using multiple threads. This was fixed by adding
  random child folders if you specify a user data directory in the web version. If you run the CLI version and you want
  to specify a user data dir, you can use the new `{random-folder}` placeholder to not share user data dirs between
  multiple threads.

## Release 4.8.1 - 2023-02-14 (Valentine's Day Edition <3)

* Bugfix: Headless mode in Chrome 110 has changed and didn't work anymore with former JLineup implementations.
  **Important: You may need Chrome 110 or later for this release of JLineup to work accordingly**

## Release 4.8.0 - 2023-02-14

* First attempt to fix headless mode in Chrome 110+, use 4.8.1 instead, which includes another bugfix.

## Release 4.7.0 - 2022-11-23

* Feature: --keep-existing option to keep existing 'before'-screenshots when doing another 'before' run
* Feature: --refresh-url option to refresh the 'before'-screenshots of one specific URL config entry only while keeping
  the others
* Feature: --merge-config option that merges the run config with another merge config file which may include repetitive
  options. The URL keys in the merge config file are matched by regex.
* Feature: The URL can not only be specified as the key of an URL config, but also by using the new `url` field instead.
  This opens the possibility to have multiple URL configs for the same URL. URL config keys still have to be unique.

## Release 4.6.3 - 2022-08-12

* Feature: --open-report or -o when using jlineup cli opens the HTML report after the run
* Bugfix: CLI jar size was accidentally increased by inclusion of lambda project

## Release 4.6.2 - 2022-08-11

* Bugfix: Report was broken in some cases when multiple URLs were configured

## Release 4.6.1 - 2022-07-27

* Bugfix: Write provisional report html under correct filename
* Dependency updates

## Release 4.6.0 - 2022-04-24

* Bugfix: All cookies were part of screenshot context hash calculation since version 4.4.0, which lead
  to problems when changing cookie content between before and after steps. To fix this, only alternating cookies
  (introduced in 4.4.0) are part of the context hash from this release on.

## Release 4.5.2 - 2022-03-31

* Updates to Spring Boot 2.6.6 and Spring Framework 5.3.18 to fix Spring4Shell issue

## Release 4.5.1 - 2022-03-30

* Dependency updates

## Release 4.5.0 - 2022-03-07

* Bugfix: Example config (--print-example) was not in the right format
* Remove PhantomJS support
* Dependency Updates (Selenium 4 etc.)

## Release 4.4.0 - 2022-01-13

* New HTML report format
* New `error-signals` feature in `http-check` which allows to check the targeted page not only by http return code
  but by strings in response body
* New `alternating-cookies` feature which allows to iterate over different cookie setups per page easily

## Release 4.3.4 - 2021-08-26

* Fix rounding bug in maxDiff configuration (https://github.com/otto-de/jlineup/issues/82)

## Release 4.3.3 - 2021-07-08

* Dependency updates

## Release 4.3.2 - 2021-03-19

* Dependency updates

## Release 4.3.1 - 2021-01-16

* Bugfix: CLI version is compiled with Java 8 compatibility again
* Dependency updates

## Release 4.3.0 - 2021-01-12

* Disable PhantomJS by default in web version (Reason: https://nvd.nist.gov/vuln/detail/CVE-2019-17221)
* Add /exampleRun controller endpoint for quick testing
* Java 11 or later is required for web version now, cli variant works with Java 8
* Web version has a basic job persistence in file system now which survives service restarts
* Add OWASP dependency check to build for improved security

## Release 4.2.1 - 2020-10-12

* Add possibility to use runId ({id}) in browser launch parameters

## Release 4.2.0 - 2020-06-09

* New `setup-paths` and `cleanup-paths` feature to set up and cleanup test data on target systems.
* New `jlineup.sleep(milliseconds)` function inside simple JS blocks

## Release 4.1.0

* New `wait-for-selectors` and `remove-selectors` features.

## Release 4.0.0

* New device-config feature (which adds mobile emulation support in chrome and more)

## Release 4.0.0-rc4

* Use only relevant fields in context hash calculation (fixes bugs if 'before' and 'after' configs differ)

## Release 4.0.0-rc3

* Use latest Webdrivermanager
* Fix Exception with the latest Firefox
* Minor improvements to HTML Report

## Release 4.0.0-rc2

* Only show often used options and non-defaults in config prints by default, example-config shows everything

## Release 4.0.0-rc1

* Massively improved similar colors detection
* Anti-Alias detection option
* DeviceConfig option

## Release 3.0.3

* Update of Webdrivermanager to support the latest browsers
* Replace GSON with Jackson, which is used anyway for the web module with Spring
* JLineup can be build with Java 11
* Update multiple dependencies

## Release 3.0.2

* Bugfix: Implemented workaround for strange scrolling behavior in Firefox (sometimes window.scrollBy(0, x) scrolls
  double the amount given)

## Release 3.0.1

* JLineup detects webdriver that fits to installed browsers automatically

## Release 3.0.0

* Massively improved documentation
* chromedriver 2.45
* Some chrome flags are added to improve deterministic rendering

## Release 3.0.0-rc7

* Revert because it didn't work: Ability to wait for images to be fully loaded before making screenshots
* hide all images using javascript once the URL configuration `hideImages` is enabled

## Release 3.0.0-rc6

* Ability to wait for images to be fully loaded before making screenshots.
  Especially important when using progressive jpegs in page.

## Release 3.0.0-rc5

* chromedriver 2.42
* geckodriver 0.23.0
* Version info displayed in web frontend
* Fix cookie warning in httpcheck

## Release 3.0.0-rc2

* Fix pom artifactIds (this helps if you try to download JLineup via Maven/Gradle)

## Release 3.0.0-rc1

* Major Refactoring
* JLineup can run as web service now

## Release 2.4.1

* Enhancement: Add jobConfig option `check-for-errors-in-log` to toggle whether jlineup stops on errors in browser log.
  Default is `true`

## Release 2.4.0

* Improvement: Better handling of global timeout
* Dependency updates
* New project structure

## Release 2.3.5

* Bugfix: Don't crash when no webdriver was downloaded before

## Release 2.3.4

* New Selenium and Webdrivermanager versions

## Release 2.3.3

* Bugfix: Don't stop jlineup run when there are severe errors in chrome after initial loading of page

## Release 2.3.2

* Bugfix: Limit max file lenght for screenshot files

## Release 2.3.1

* Enhancement: New log-to-file option in jobConfig enables logging to a file in the working dir

## Release 2.3.0

* Enhancement: Animated gifs are not played in firefox.

## Release 2.2.1

* Bugfix: Exit correctly when URL is not reachable
* Experimental support for headless firefox (needs firefox nightly >55)

## Release 2.2.0

* Add headless support without the need for Xvfb for Chrome >59 (use browser "chrome-headless" in jobConfig)

## Release 2.1.1

* Update to chromedriver 2.30 to support Chrome 59.x

## Release 2.1.0

* Feature: Introduce global page load timeout, defaults to 120 seconds
* Feature: Global retry option if some Exception occurs during takeScreenshots, defaults to 0

## Release 2.0.1

* Bugfix: Fix difference image link in html report
* Update Geckodriver to 0.16.1

## Release 2.0.0

* Breaking change: New json report format with summary. Use "report-format":1 to use legacy format for json report.
* Breaking change: Screenshots folder is now below report folder by default. HTML report is in report folder.
* Breaking change: JLineup returns error code 1 if report shows a difference
* Selenium upgrade to 3.4
* Support for Firefox 53.x, Chrome 58.x
* Geckodriver 0.16.0, Chromedriver 2.29

## Release 1.5.3

* Some exceptions lead to stalling browser sessions, now every exception is thrown

## Release 1.5.2

* Bugfix: Close open browsers and webdrivers when some Selenium exception is throwing

## Release 1.5.1

* Bugfix: Don't start multiple webdriver downloads when running in multiple threads

## Release 1.5.0

* Update Geckodriver for Firefox to 0.15.0
* Update Chromedriver for Chrome to 2.28

## Release 1.4.1

* Bugfix: Version pinning of webdriver didn't work because of a change in webdrivermanager
  (https://github.com/bonigarcia/webdrivermanager/commit/29c531266c78399f3999b246da479163d734bee8)

## Release 1.4.0

* Cache warmup is always done with the greatest horizontal resolution of an URL jobConfig
* It's possible to specify session storage, similar to local storage
* Increasing waiting time bug fixed (long sleep phases when using multiple threads and many paths/URLs)

## Release 1.3.3

* It's possible to specify debug mode in jobConfig now ("debug":true), additionally to command line param

## Release 1.3.2

* Bugfix: JLineup 1.3.1 was not making any screenshots when wait-for-fonts-time was not 0

## Release 1.3.1

* Bugfix: Use legacy report format as default (will change with 2.0.0)

## Release 1.3.0

* Ability to wait for webfonts to be loaded before making screenshots

## Release 1.2.5

* Log uncaught Exceptions in Threadpool

## Release 1.2.4

* New wait after scroll option

## Release 1.2.3

* Move mouse pointer to 0,0 before making screenshots -
  some mouseover effects could affect the screenshots otherwise

## Release 1.2.2

* Use close before quitting webdrivers

## Release 1.2.1

* Fix for browser startup shuffle time

## Release 1.2.0

* It's possible to use multiple threads and browser instances to speed up

## Release 1.1.2

* --print-jobConfig now shows full example configuration

## Release 1.1.1

* The report contains the JLineup version at the bottom

## Release 1.1.0

* You can specify custom JavaScript that is executed before page screenshots start
  (i.e. useful to remove parts that change dynamically through third party
    - like ads - from the page)

## Release 1.0.12

* Don't strip http or https from image filenames
* Sanitize filenames properly

## Release 1.0.11

* Report image links work if URL contains ? and/or =

## Release 1.0.10

* Report image links work if URL contains hash (#) characters

## Release 1.0.9

* Report is interactive now

## Release 1.0.8

* Switch to Selenium 3
* New --debug option to be more verbose

## Release 1.0.7

* Scroll to top via JavaScript after initial page load
  (new Chrome sometimes moves a re-opened page to the last known scroll position)
