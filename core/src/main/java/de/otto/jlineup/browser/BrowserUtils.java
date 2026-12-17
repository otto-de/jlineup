package de.otto.jlineup.browser;

import de.otto.jlineup.GlobalOption;
import de.otto.jlineup.GlobalOptions;
import de.otto.jlineup.RunStepConfig;
import de.otto.jlineup.config.Cookie;
import de.otto.jlineup.config.DeviceConfig;
import de.otto.jlineup.config.JobConfig;
import de.otto.jlineup.config.UrlConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.firefox.GeckoDriverService;
import org.openqa.selenium.safari.SafariDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static de.otto.jlineup.JLineupRunner.LOGFILE_NAME;
import static de.otto.jlineup.config.DeviceConfig.deviceConfigBuilder;
import static de.otto.jlineup.config.JobConfig.DEFAULT_PATH;
import static java.lang.invoke.MethodHandles.lookup;
import static java.time.temporal.ChronoUnit.SECONDS;

public class BrowserUtils {

    private static final Logger LOG = LoggerFactory.getLogger(lookup().lookupClass());
    //These options, hidden behind this flag, try to make Chrome render deterministically
    //See this bug ticket also: https://issues.chromium.org/issues/40039960
    private static final boolean CHROME_DETERMINISTIC_OPTIONS = true;
    public static final String RANDOM_FOLDER_PLACEHOLDER = "{random-folder}";

    //Selenium warns if Chrome is newer than its bundled CDP bindings. JLineup doesn't use CDP, so this is harmless.
    //Selenium logs via java.util.logging, which holds loggers weakly - the strong reference keeps the level.
    private static final java.util.logging.Logger CDP_VERSION_LOGGER =
            java.util.logging.Logger.getLogger("org.openqa.selenium.devtools.CdpVersionFinder");

    static {
        CDP_VERSION_LOGGER.setLevel(java.util.logging.Level.SEVERE);
    }

    public static String buildUrl(String url, String path, final Map<String, String> envMapping) {
        if (envMapping != null && !envMapping.isEmpty()) {
            for (Map.Entry<String, String> envMappingEntry : envMapping.entrySet()) {
                final String fromEnvironment = envMappingEntry.getKey();
                final String toEnvironment = envMappingEntry.getValue();
                url = url.replace("https://" + fromEnvironment + ".", "https://" + toEnvironment + ".");
                url = url.replace("http://" + fromEnvironment + ".", "http://" + toEnvironment + ".");
                url = url.replace("." + fromEnvironment + ".", "." + toEnvironment + ".");
            }
        }
        return buildUrl(url, path);
    }

    static String buildUrl(String url, String path) {
        if (path == null) {
            path = DEFAULT_PATH;
        }
        //TODO: Why?
        if (!url.endsWith("/") && !path.equals("") && !path.startsWith("/")) {
            url = url + "/";
        }
        if (url.endsWith("/") && path.startsWith("/")) {
            path = path.substring(1);
        }
        return url + path;
    }

    synchronized WebDriver getWebDriverByConfig(JobConfig jobConfig, RunStepConfig runStepConfig) {
        return getWebDriverByConfig(jobConfig, runStepConfig, new DeviceConfig(), null);
    }

    synchronized WebDriver getWebDriverByConfig(JobConfig jobConfig, RunStepConfig runStepConfig, DeviceConfig device) {
        return getWebDriverByConfig(jobConfig, runStepConfig, device, null);
    }

    synchronized WebDriver getWebDriverByConfig(JobConfig jobConfig, RunStepConfig runStepConfig, DeviceConfig device, Browser.Type browserType) {
        Browser.Type effectiveBrowserType = browserType != null ? browserType : jobConfig.browser;
        WebDriver driver;
        if (effectiveBrowserType.isFirefox()) {
            FirefoxOptions options = new FirefoxOptions();
            FirefoxProfile firefoxProfileWithDisabledAnimatedGifs = getFirefoxProfileWithDisabledAnimatedGifs();
            options.setProfile(firefoxProfileWithDisabledAnimatedGifs);
            options.addArguments(runStepConfig.getFirefoxParameters());
            if (effectiveBrowserType.isHeadless()) {
                options.addArguments("-headless", "-width", device.width + "", "-height", device.height + "");
            }

            String firefoxVersionOverride = GlobalOptions.getOption(GlobalOption.JLINEUP_FIREFOX_VERSION);
            if (firefoxVersionOverride != null) {
                options.setBrowserVersion(firefoxVersionOverride);
            }

            LOG.debug("Creating firefox with options: {}", options.toString());

            String debugLogDir = System.getProperty("jlineup.debug.logdir");
            if (debugLogDir != null) {
                java.io.File logDir = new java.io.File(debugLogDir);
                logDir.mkdirs();
                java.io.File geckoLog = new java.io.File(logDir, "firefox_debug.log");
                GeckoDriverService service = new GeckoDriverService.Builder()
                        .withLogFile(geckoLog)
                        .build();
                LOG.debug("GeckoDriver log redirected to {}", geckoLog.getAbsolutePath());
                driver = new FirefoxDriver(service, options);
            } else {
                driver = new FirefoxDriver(options);
            }
        } else if (effectiveBrowserType.isChrome()) {
            ChromeOptions options = new ChromeOptions();
            //To work in a headless env, this is needed
            options.addArguments("--no-sandbox");
            options.addArguments("--whitelisted-ips");
            options.addArguments("--remote-allow-origins=*");
            options.addArguments("--disable-search-engine-choice-screen");

            //If there are multiple chrome drivers started with the same user profile dir, chrome will crash,
            //so the JLineupRunnerFactory adds a {random-folder} string to the profile-dir name which is replaced
            //with a UUID here to don't have two drivers running in the same user profile directory.
            List<String> chromeParameters = runStepConfig.getChromeParameters().stream()
                    .map(param -> param.replace(RANDOM_FOLDER_PLACEHOLDER, UUID.randomUUID().toString()))
                    .collect(Collectors.toList());
            if (effectiveBrowserType.isHeadless()) {
                chromeParameters = withHoverEmulation(chromeParameters);
            }
            options.addArguments(chromeParameters);

            //These options my help to convince Chrome to render deterministically
            //This is important for the pixel-perfect comparison of before and after steps
            //There were problems to render Webfonts, SVGs and progressive JPGs deterministically on huge pages (i.e. otto.de)
            //Beware of dragons
            if (CHROME_DETERMINISTIC_OPTIONS) {
   //             options.addArguments("--disable-threaded-compositing"); // This option breaks rendering completely as of Chrome 70 (2019-01-07)

                options.addArguments("--allow-pre-commit-input");
                options.addArguments("--deterministic-mode");
                options.addArguments("--disable-checker-imaging");
                options.addArguments("--disable-composited-antialiasing");
                options.addArguments("--disable-features=PaintHolding");
                options.addArguments("--disable-gpu");
                options.addArguments("--disable-gpu-rasterization");
                options.addArguments("--disable-histogram-customizer");
                options.addArguments("--disable-partial-raster");
                options.addArguments("--disable-skia-runtime-opts");
                options.addArguments("--disable-smooth-scrolling");
                options.addArguments("--disable-threaded-animation");
                options.addArguments("--disable-threaded-scrolling");
                options.addArguments("--enable-surface-synchronization");
                options.addArguments("--force-color-profile=srgb");
                options.addArguments("--in-process-gpu");
                options.addArguments("--num-raster-threads=1");
                options.addArguments("--override-use-software-gl-for-tests");
                options.addArguments("--run-all-compositor-stages-before-draw");
                //options.addArguments("--single-process");
                options.addArguments("--use-gl=\"swiftshader\"");
            }

            if (device.isMobile()) {
                Map<String, Object> mobileEmulation = getMobileEmulationPropertiesForChrome(device);
                options.setExperimentalOption("mobileEmulation", mobileEmulation);
            } else if (device.userAgent != null) {
                options.addArguments("--user-agent='" + device.userAgent + "'");
            }

            if (effectiveBrowserType.isHeadless()) {
                options.addArguments("--headless=new");
                options.addArguments("--window-size=" + device.width + "," + device.height);
                options.addArguments("--new-window");
                options.addArguments("--force-color-profile=srgb");
            }

            String chromeVersionOverride = GlobalOptions.getOption(GlobalOption.JLINEUP_CHROME_VERSION);
            if (chromeVersionOverride != null) {
                options.setBrowserVersion(chromeVersionOverride);
            }

            LOG.debug("Creating chrome with options: {}", options);
            ChromeDriver chromeDriver = new ChromeDriver(options);
            disableImageTypes(chromeDriver, GlobalOptions.getOption(GlobalOption.JLINEUP_CHROME_DISABLED_IMAGE_TYPES));
            driver = chromeDriver;
        } else if (effectiveBrowserType.isChromium()) {
            driver = new ChromeDriver();
        } else if (effectiveBrowserType.isSafari()) {
            driver = new SafariDriver();
        } else if (effectiveBrowserType.isWebkit()) {
            LOG.debug("Creating WebKit driver via WebKitWebDriver + Xvfb");
            driver = WebKitDriverManager.createWebKitDriver(device.pixelRatio);
        } else {
            LOG.error("You need Firefox, Chrome, Chromium or WebKit to make JLineup work. Install one of them and try again.");
            throw new RuntimeException("You need Firefox, Chrome, Chromium or WebKit to make JLineup work. Install one of them and try again.");
        }

        if (driver.manage() == null) {
            LOG.error("Browser could not be started or it crashed. :( Something went wrong.");
            throw new RuntimeException("Browser could not be started or it crashed. :(");
        }

        driver.manage().timeouts().pageLoadTimeout(Duration.of(jobConfig.pageLoadTimeout, SECONDS));
        return driver;
    }

    /**
     * Removes image formats (avif, webp, jxl) from Chrome's Accept header, so that servers doing content negotiation
     * (i.e. Amplience with fmt=auto) fall back to jpeg/png. Configured via JLINEUP_CHROME_DISABLED_IMAGE_TYPES.
     */
    static void disableImageTypes(ChromeDriver driver, String configured) {
        if (configured == null || configured.isBlank()) {
            return;
        }
        List<String> imageTypes = Arrays.stream(configured.split(","))
                .map(String::trim)
                .filter(type -> !type.isEmpty())
                .collect(Collectors.toList());
        LOG.debug("Disabling image types in Chrome: {}", imageTypes);
        driver.executeCdpCommand("Emulation.setDisabledImageTypes", Map.of("imageTypes", imageTypes));
    }

    static final String BLINK_SETTINGS_PREFIX = "--blink-settings=";
    // Headless Chrome on Linux without an input device (i.e. Lambda, Docker, CI) reports (hover: none) and
    // (pointer: none), so styles inside '@media (hover: hover)' never apply when hovering. This emulates a mouse.
    // See https://github.com/microsoft/playwright/pull/3922
    static final String HOVER_EMULATION_BLINK_SETTINGS = "primaryHoverType=2,availableHoverTypes=2,primaryPointerType=4,availablePointerTypes=4";

    /**
     * Adds the hover emulation blink settings to the chrome parameters. Chrome only uses the last '--blink-settings'
     * switch, so the settings are merged into a user-supplied one, where the user's settings take precedence.
     */
    static List<String> withHoverEmulation(List<String> chromeParameters) {
        List<String> result = new ArrayList<>();
        boolean merged = false;
        for (String param : chromeParameters) {
            if (param.startsWith(BLINK_SETTINGS_PREFIX)) {
                result.add(BLINK_SETTINGS_PREFIX + HOVER_EMULATION_BLINK_SETTINGS + "," + param.substring(BLINK_SETTINGS_PREFIX.length()));
                merged = true;
            } else {
                result.add(param);
            }
        }
        if (!merged) {
            result.add(BLINK_SETTINGS_PREFIX + HOVER_EMULATION_BLINK_SETTINGS);
        }
        return result;
    }

    private static Map<String, Object> getMobileEmulationPropertiesForChrome(DeviceConfig device) {
        Map<String, Object> mobileEmulation = new HashMap<>();
        if (!device.deviceName.equalsIgnoreCase("MOBILE")) {
            mobileEmulation.put("deviceName", device.deviceName);
        } else {
            Map<String, Object> deviceMetrics = new HashMap<>();
            deviceMetrics.put("width", device.width);
            deviceMetrics.put("height", device.height);
            deviceMetrics.put("pixelRatio", device.pixelRatio);
            deviceMetrics.put("touch", true);
            mobileEmulation.put("deviceMetrics", deviceMetrics);
            if (device.userAgent != null) mobileEmulation.put("userAgent", device.userAgent);
        }
        return mobileEmulation;
    }

    private FirefoxProfile getFirefoxProfileWithDisabledAnimatedGifs() {
        FirefoxProfile firefoxProfileHeadless = new FirefoxProfile();
        firefoxProfileHeadless.setPreference("image.animation_mode", "none");
        return firefoxProfileHeadless;
    }

    public static List<ScreenshotContext> buildScreenshotContextListFromConfigAndState(RunStepConfig runStepConfig, JobConfig jobConfig) {
        List<ScreenshotContext> screenshotContextList = new ArrayList<>();
        Map<String, UrlConfig> urls = jobConfig.urls == null ? Collections.emptyMap() : jobConfig.urls;

        for (final Map.Entry<String, UrlConfig> urlConfigEntry : urls.entrySet()) {
            final UrlConfig urlConfig = urlConfigEntry.getValue();

            AtomicBoolean dontShareBrowser = new AtomicBoolean(false);
            urlConfig.devices.forEach(config -> {
                if (config.isMobile()) {
                    dontShareBrowser.set(true);
                }
            });

            for (final de.otto.jlineup.config.PathConfig pathConfig : urlConfig.paths) {
                final String path = pathConfig.path;
                final String pathTitle = pathConfig.title;
                //In most cases, there are no alternatingCookies
                //TODO: Look for a more beautiful distinction
                if (urlConfig.alternatingCookies.isEmpty()) {
                    screenshotContextList.addAll(
                            urlConfig.devices.stream()
                                    .flatMap(deviceConfig ->
                                            jobConfig.resolveEffectiveBrowsers(urlConfig, deviceConfig).stream().map(browserType ->
                                            new ScreenshotContext(prepareDomain(runStepConfig, urlConfig.url), path, deviceConfig,
                                                    urlConfig.cookies, runStepConfig.getBrowserStep(), urlConfig, getFullPathOfReportDir(runStepConfig), dontShareBrowser.get(), urlConfigEntry.getKey(), browserType, pathTitle)))
                                    .toList());
                } else {
                    screenshotContextList.addAll(
                            urlConfig.devices.stream()
                                    .flatMap(deviceConfig ->
                                            jobConfig.resolveEffectiveBrowsers(urlConfig, deviceConfig).stream().flatMap(browserType ->
                                            urlConfig.alternatingCookies.stream().map(alternatingCookies -> {
                                                ArrayList<Cookie> newCookies = urlConfig.cookies != null ? new ArrayList<>(urlConfig.cookies) : new ArrayList<>();
                                                newCookies.addAll(alternatingCookies);
                                                return new ScreenshotContext(prepareDomain(runStepConfig, urlConfigEntry.getValue().url), path, deviceConfig,
                                                        newCookies, runStepConfig.getBrowserStep(), urlConfig, getFullPathOfReportDir(runStepConfig), dontShareBrowser.get(), urlConfigEntry.getKey(), browserType, pathTitle);
                                            }))).toList());
                }
            }
        }
        return screenshotContextList;
    }

    public static List<ScreenshotContext> buildTestSetupContexts(RunStepConfig runStepConfig, JobConfig jobConfig) {
        return buildTestContexts(runStepConfig, jobConfig, true);
    }

    public static List<ScreenshotContext> buildTestCleanupContexts(RunStepConfig runStepConfig, JobConfig jobConfig) {
        return buildTestContexts(runStepConfig, jobConfig, false);
    }

    private static List<ScreenshotContext> buildTestContexts(RunStepConfig runStepConfig, JobConfig jobConfig, boolean setupPhase) {
        final List<ScreenshotContext> screenshotContextList = new ArrayList<>();
        final Map<String, UrlConfig> urls = jobConfig.urls == null ? Collections.emptyMap() : jobConfig.urls;
        for (final Map.Entry<String, UrlConfig> urlConfigEntry : urls.entrySet()) {
            final List<String> paths = setupPhase ? urlConfigEntry.getValue().setupPaths : urlConfigEntry.getValue().cleanupPaths;
            for (final String path : paths) {
                //TODO: alternatingCookies
                screenshotContextList.add(new ScreenshotContext(prepareDomain(runStepConfig, urlConfigEntry.getValue().url), path, deviceConfigBuilder().build(),
                        urlConfigEntry.getValue().cookies, runStepConfig.getBrowserStep(), urlConfigEntry.getValue(), getFullPathOfReportDir(runStepConfig), false, urlConfigEntry.getKey(), null));
            }
        }
        return screenshotContextList;
    }

    public static String getFullPathOfReportDir(RunStepConfig runStepConfig) {
        if (runStepConfig.getReportDirectory() == null) {
            return null;
        }
        return Paths.get(runStepConfig.getWorkingDirectory(), runStepConfig.getReportDirectory()).toAbsolutePath().toString();
    }

    public static String getFullPathToLogFile(RunStepConfig runStepConfig) {
        if (runStepConfig.getReportDirectory() == null) {
            return null;
        }
        return Paths.get(Objects.requireNonNull(getFullPathOfReportDir(runStepConfig)), LOGFILE_NAME).toAbsolutePath().toString();
    }

    public static String prepareDomain(final RunStepConfig runStepConfig, final String url) {
        String processedUrl = url;
        for (Map.Entry<String, String> replacement : runStepConfig.getUrlReplacements().entrySet()) {
            processedUrl = processedUrl.replace(replacement.getKey(), replacement.getValue());
        }
        return processedUrl;
    }

    public static String prependHTTPIfNotThereAndToLowerCase(String url) {
        String ret = url.toLowerCase();
        if (!url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("file://") && !url.startsWith("ftp://")) {
            ret = "http://" + ret;
        }
        return ret;
    }
}