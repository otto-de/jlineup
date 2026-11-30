# Configuration

JLineup has many configuration options. A JLineup cycle with it's _before_ and _after_ steps is called _job_ throughout
this documentation. Job configuration settings can be separated between two scopes, _global_ and _site_. Some of the
options can be used in global as well as in site scope for convenience.

Site specific settings always have precedence over global settings with the same name.

### Format

A JLineup job config can be written in **YAML** (recommended) or **JSON**. Additionally to JSON standard, JLineup can work with line or multiline comments in it's config. `// comment` or `/* comment */` are ok. Also ok are [trailing commas](https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Trailing_commas).

For JLineup CLI, the default config file search order is: `lineup.yaml`, `lineup.yml`, `lineup.json`.
The format is detected automatically from the file extension. A different path can be specified with the
`--config` option.

If using the web server variant, you have to POST the config via REST API (using `Content-Type: application/json` or `Content-Type: application/yaml`).

### Basic config

A basic configuration with default settings can look as simple as this:

```yaml
urls: https://www.otto.de
```

<details>
<summary>JSON</summary>

```json
{
  "urls": {
    "https://www.otto.de": {
    }
  }
}
```
</details>
 
This config leads JLineup to https://www.otto.de. All other settings like window size, timeouts etc. stay default.

What about those __global__ and __site__ settings?

```yaml
urls:
  https://www.otto.de:
    ->: SITE SETTINGS GO HERE
->: GLOBAL SETTINGS GO HERE
```

<details>
<summary>JSON</summary>

```json
{
  "urls": {
    "https://www.otto.de": {
        "->": "SITE SETTINGS GO HERE"
    }
  },
  "->": "GLOBAL SETTINGS GO HERE"
}
```
</details>
    
### Example

This basic example shows the concept of global and url settings:

```yaml
urls:
  http://www.otto.de:
    paths:
    - /
    devices:
    - width: 800
      height: 600
    max-scroll-height: 50000
  https://www.example.com:
    paths:
    - /
    - somepath
    devices:
    - width: 800
      height: 600
    - width: 1000
      height: 800
    max-scroll-height: 10000
browser: chrome
wait-after-page-load: 1
```

<details>
<summary>JSON</summary>

```json
{
  "urls": {
    "http://www.otto.de": {
      "paths": [
        "/"
      ],
      "devices" : [{
        "width" : 800,
        "height" : 600
      }],
      "max-scroll-height":50000
    },
    "https://www.example.com": {
      "paths": [
        "/",
        "somepath"
      ],
      "devices" : [{
        "width" : 800,
        "height" : 600
      },{
        "width" : 1000,
        "height" : 800
      }],
      "max-scroll-height":10000
    }
  },
  "browser": "chrome",
  "wait-after-page-load": 1
}
```
</details>
    
As you can see, _paths_, _devices_ and _max-scroll-height_ are configured on url level, the _browser_ and the _wait-after-page-load_
options are global for all sites in this job.

### Full configuration

This is a full configuration with example values:

```yaml
urls:
  https://www.example.com:
    setup-paths:
    - /internal/do/some/setup
    cleanup-paths:
    - /internal/do/some/cleanup
    paths:
    - /
    - someOtherPath
    max-diff: 0.0
    cookies:
    - name: exampleCookieName
      value: exampleValue
      domain: https://www.example.com
      path: /
      expiry: "1970-01-01T01:00:01+0100"
      secure: true
    env-mapping:
      live: www
    local-storage:
      exampleLocalStorageKey: value
    session-storage:
      exampleSessionStorageKey: value
    devices:
    - width: 800
      height: 600
    - width: 1000
      height: 800
    - width: 1200
      height: 1000
    max-scroll-height: 100000
    wait-after-page-load: 0.0
    wait-after-scroll: 0.0
    wait-for-no-animation-after-scroll: 0.0
    warmup-browser-cache-time: 0.0
    wait-for-fonts-time: 0.0
    javascript: "console.log('This is JavaScript!')"
    style: ".some-selector { display: none !important; }"
    hide-images: false
    http-check:
      enabled: false
    ignore-anti-aliasing: false
    max-anti-alias-color-distance: 2.3
    ignore-compression-artifacts: false
    ignore-image-content: false
    strict-color-comparison: false
    max-color-distance: 2.3
    wait-for-selectors:
    - .wait-for-class
    wait-for-selectors-timeout: 20.0
    fail-if-selectors-not-found: false
    remove-selectors:
    - "#remove-id"
    hover-selector: ".hover-class"
    wait-after-hover: 0.0
    flaky-tolerance: 0
browser: Chrome
before-label: Before
after-label: After
wait-after-page-load: 0.0
page-load-timeout: 120
report-format: 2
screenshot-retries: 0
flaky-tolerance: 0
threads: 0
compare-threads: 0
timeout: 600
debug: false
log-to-file: false
check-for-errors-in-log: true
http-check:
  enabled: false
```

<details>
<summary>JSON</summary>

```json
{
  "urls": {
    "https://www.example.com": {
      "setup-paths": ["/internal/do/some/setup"],
      "cleanup-paths": ["/internal/do/some/cleanup"],
      "paths": [
        "/",
        "someOtherPath"
      ],
      "max-diff": 0.0,
      "cookies": [
        {
          "name": "exampleCookieName",
          "value": "exampleValue",
          "domain": "https://www.example.com",
          "path": "/",
          "expiry": "1970-01-01T01:00:01+0100",
          "secure": true
        }
      ],
      "env-mapping": {
        "live": "www"
      },
      "local-storage": {
        "exampleLocalStorageKey": "value"
      },
      "session-storage": {
        "exampleSessionStorageKey": "value"
      },
      "devices" : [ {
        "width" : 800,
        "height" : 600
      }, {
        "width" : 1000,
        "height" : 800
      }, {
        "width" : 1200,
        "height" : 1000
      } ],
      "max-scroll-height": 100000,
      "wait-after-page-load": 0.0,
      "wait-after-scroll": 0.0,
      "wait-for-no-animation-after-scroll": 0.0,
      "warmup-browser-cache-time": 0.0,
      "wait-for-fonts-time": 0.0,
      "javascript": "console.log(\u0027This is JavaScript!\u0027)",
      "style": ".some-selector { display: none !important; }",
      "hide-images": false,
      "http-check": {
        "enabled": false
      },
      "ignore-anti-aliasing": false,
      "max-anti-alias-color-distance": 2.3,
      "ignore-compression-artifacts": false,
      "ignore-image-content": false,
      "strict-color-comparison": false,
      "max-color-distance": 2.3,
      "wait-for-selectors": [
        ".wait-for-class"
      ],
      "wait-for-selectors-timeout": 20.0,
      "fail-if-selectors-not-found": false,
      "remove-selectors": [
        "#remove-id"
      ],
      "hover-selector": ".hover-class",
      "wait-after-hover": 0.0,
      "flaky-tolerance": 0
    }
  },
  "browser": "Chrome",
  "before-label": "Before",
  "after-label": "After",
  "wait-after-page-load": 0.0,
  "page-load-timeout": 120,
  "report-format": 2,
  "screenshot-retries": 0,
  "flaky-tolerance": 0,
  "threads": 0,
  "compare-threads": 0,
  "timeout": 600,
  "debug": false,
  "log-to-file": false,
  "check-for-errors-in-log": true,
  "http-check": {
    "enabled": false
  }
}
```
</details>

---

## Reference

What are all those options about? Here are all the details.

---
            
### `browser`

 Defines which browser is used for the JLineup job. The chosen browser has to be installed on the used system.
 
 JLineup downloads a webdriver, but it doesn't install a real browser during runtime! 

 If you need to test with **multiple browsers** in a single run, use [`browsers`](#browsers) (plural) instead.
 The singular `browser` option is still supported for backwards compatibility and is equivalent to
 `browsers: [<value>]`. If both `browser` and `browsers` are set, `browsers` takes precedence.
 
 * Scope: Global
 * Type: String
 * Possible Values: `Chrome`, `Firefox`, `Chrome-Headless`, `Firefox-Headless`, `Webkit-Headless`
 * Default: `"Chrome-Headless"`
 * Example:
   ```yaml
   browser: Chrome-Headless
   ```
   <details>
   <summary>JSON</summary>

   `"browser": "Chrome-Headless"`
   </details>

---

### `browsers`

 Defines one or more browsers to use for the JLineup job. Each URL/path/device combination will be
 screenshotted with every browser in the list, producing separate screenshot contexts per browser.
 
 The `browsers` option supports a **three-level cascade**: it can be set at the global level, overridden
 per URL (site level), and further overridden per device. The most specific level always wins — there is
 no merging between levels.

 **Mobile emulation override:** If a device uses mobile emulation (`device-name` is not `DESKTOP` or
 `MOBILE`), the browser is forced to `Chrome-Headless` regardless of the `browsers` list, because only
 Chrome supports mobile device emulation.

 * Scope: Global, Site, or Device
 * Type: List of Strings
 * Possible Values: `Chrome`, `Firefox`, `Chrome-Headless`, `Firefox-Headless`, `Webkit-Headless`
 * Default: Not set (falls back to singular `browser` option, which defaults to `Chrome-Headless`)
 * Examples:

   **Global — test with two browsers:**
   ```yaml
   browsers:
   - chrome-headless
   - firefox-headless
   urls:
     https://www.example.com:
       paths:
       - /
   ```

   **Per-URL override:**
   ```yaml
   browsers:
   - chrome-headless
   - firefox-headless
   urls:
     https://www.example.com:
       paths:
       - /
       # This URL is tested with WebKit instead of the global list
       browsers:
       - webkit-headless
   ```

   **Per-device override:**
   ```yaml
   browsers:
   - chrome-headless
   - firefox-headless
   urls:
     https://www.example.com:
       paths:
       - /
       devices:
       - width: 1280
         height: 1024
       # This device is only tested with WebKit
       - width: 800
         height: 600
         browsers:
         - webkit-headless
   ```

   <details>
   <summary>JSON</summary>

   ```json
   {
     "browsers": ["chrome-headless", "firefox-headless"],
     "urls": {
       "https://www.example.com": {
         "paths": ["/"]
       }
     }
   }
   ```
   </details>

 Since: 5.4.0

---

### `urls`

 JLineup job settings for one or multiple sites have to be configured as subdocument here
 
 * Scope: Global
 * Type: Document
 * Default: None - ***urls*** is a mandatory config option
 * Example:
   ```yaml
   urls:
     https://www.otto.de: {}
   ```
   <details>
   <summary>JSON</summary>

   `"urls": { "https://www.otto.de": {} }`
   </details>
            
---

### `paths`         
               
 These paths are appended to the current site url and screenshotted individually.
 Each path can be specified as a plain string, or as an object with `path` and `title` fields.
 When a title is provided, it is displayed in the report as a human-readable label above the path.
                                 
 * Scope: Site
 * Type: List of Strings or PathConfig objects
 * Default: `[ "" ]`
 * Example:
   ```yaml
   paths:
   - /
   - someOtherPath
   - path: /settings/account
     title: "Account Settings"
   ```
   <details>
   <summary>JSON</summary>

   `"paths": [ "/", "someOtherPath", { "path": "/settings/account", "title": "Account Settings" } ]`
   </details>


---

### `window-widths` *(deprecated)*
  
 **Deprecated since JLineup 4.0.0.** Use [`devices`](#devices) instead, which replaces both `window-widths` and `window-height`.
  
 Every path in the site config will be screenshotted in these given window-widths of the browser.
 
* Scope: Site
* Type: List of integers
* Unit: Pixels
* Default: `[ 800 ]`
* Example:
  ```yaml
  window-widths:
  - 600
  - 800
  - 1000
  ```
  <details>
  <summary>JSON</summary>

  ```json
  "window-widths": [
      600,
      800,
      1000
    ]
  ```
  </details>
      
---
 
### `max-diff`

 This is the maximum accepted difference of a single screenshot of the current site. If the difference is
 greater than the configured maximum, then the failing url + path + window-width combination AND the complete JLineup
 job are marked as erroneous.
 
 The difference of every single screenshot at every scrolling position is calculated as a percentage between 0% (0.0) 
 and 100% (1.0) which means that every pixel of the two compared images is different.
 
 *Advice:* This option should be handled with care. I strongly suggest a value of 0.0 (which is default) because every
 accepted pixel difference could be *any* unintended change - which should be looked at by a human being! A CI job can't
 decide what change is intended or not through simply accept a percentage of pixel differences. 
 
 * Scope: Site or Global
 * Type: Float
 * Default: `0.0`
 * Min: `0.0`
 * Max: `1.0`
 * Example:
   ```yaml
   max-diff: 0.01
   ```
   <details>
   <summary>JSON</summary>

   `"max-diff": 0.01`
   </details>
 
---
                 
### `cookies`

 A list of cookies that are set on the site. A cookie document can simply consist of `name` and `value`.
 Alternatively, you can specify a full cookie with `name`, `value`, `domain`, `path`, `expiry` and `secure`.
 See the example for details. The expiration time has to be written as ISO8601 string.

 * Scope: Site
 * Type: List of cookie documents
 * Default: `{}`
 * Example:
   ```yaml
   cookies:
   - name: exampleCookieName
     value: exampleValue
     domain: https://www.example.com
     path: /
     expiry: "1970-01-01T01:00:01+0100"
     secure: true
   - name: anotherCookie
     value: anotherValue
   ```
   <details>
   <summary>JSON</summary>

   ```json
   "cookies": [
      {
        "name": "exampleCookieName",
        "value": "exampleValue",
        "domain": "https://www.example.com",
        "path": "/",
        "expiry": "1970-01-01T01:00:01+0100",
        "secure": true
      },
      {
        "name": "anotherCookie",
        "value": "anotherValue"
      }
   ]
   ```
   </details>
---

### `alternating-cookies`

This feature is helpful if you wish to test different sets of cookies for a site.
A list of lists of cookies that are set on the site. A cookie document can simply consist of `name` and `value`.
Alternatively, you can specify a full cookie with `name`, `value`, `domain`, `path`, `expiry` and `secure`.
See the `cookies` example for details. The expiration time has to be written as ISO8601 string.
If you want to see the different cookies in the HTML report, you can specify `show-in-report` for them.

* Scope: Site
* Type: List of lists of alternating cookie documents
* Default: `{}`
* Example:
  ```yaml
  alternating-cookies:
  - - name: cookieA1
      value: A1
      show-in-report: true
    - name: cookieA2
      value: A2
      show-in-report: true
  - - name: cookieB1
      value: B1
      show-in-report: true
    - name: cookieB2
      value: B2
      show-in-report: true
  ```
  <details>
  <summary>JSON</summary>

  ```json
  "alternating-cookies": [[{
    "name": "cookieA1",
    "value": "A1",
    "show-in-report": true
  },{
    "name": "cookieA2",
    "value": "A2",
    "show-in-report": true
  }],[{
    "name": "cookieB1",
    "value": "B1",
    "show-in-report": true
  },{
    "name": "cookieB2",
    "value": "B2",
    "show-in-report": true
  }]]
  ```
  </details>
---

### `local-storage`

 Sets key value pairs to the local storage of the site
 * Scope: Site
 * Type: Map
 * Default: Empty
 * Example:
   ```yaml
   local-storage:
     exampleLocalStorageKey: exampleLocalStorageValue
   ```
   <details>
   <summary>JSON</summary>

   `"local-storage": { "exampleLocalStorageKey": "exampleLocalStorageValue" }`
   </details>
      
---
      
### `session-storage`

 Sets key value pairs to the session storage of the site
 * Scope: Site
 * Type: Map
 * Default: Empty
 * Example:
   ```yaml
   session-storage:
     exampleSessionStorageKey: exampleSessionStorageValue
   ```
   <details>
   <summary>JSON</summary>

   `"session-storage": { "exampleSessionStorageKey": "exampleSessionStorageValue" }`
   </details>
      
---      
      
### `max-scroll-height`

 When using Chrome or Firefox, JLineup scrolls the page like a normal browser user, because that's the way the web
 works today. Nearly no page fits the screen, and modern pages tend to grow to huge sizes. To not scroll endlessly on
 large pages, there is a maximum value.
 
 * Scope: Site
 * Type: Integer
 * Unit: Pixels
 * Default: `50000`
 * Example:
   ```yaml
   max-scroll-height: 100000
   ```
   <details>
   <summary>JSON</summary>

   `"max-scroll-height": 100000`
   </details>
 
--- 
 
### `wait-after-page-load`

 On modern web pages with JavaScript and asynchronous loading mechanisms, it's hard to tell when a page is really 
 loaded completely. JLineup uses Selenium under the hood. Selenium's get() method blocks until the browser/page fires
 an onload event (files and images referenced in the html have been loaded, but there might be JS calls that load more
 stuff dynamically afterwards). This option waits for the specified amount of time after this onload event was fired.
 This value should be chosen carefully by observing the time your screenshotted page needs until it's complete.
 
 If your reports show half loaded pages, you should increase the value until this does not happen any more. If you set
 it too high, you waste time in your runs.
 
 * Scope: Site or Global
 * Type: Float
 * Unit: Seconds
 * Default: `0`
 * Example:
   ```yaml
   wait-after-page-load: 3.5
   ```
   <details>
   <summary>JSON</summary>

   `"wait-after-page-load": 3.5`
   </details>
 
 ---
 
### `wait-after-scroll`

 If your reports show half loaded artifacts in lower parts of the page, you should increase this value until this does
 not happen any more. If you set it too high, you increase the time for site scrolling drastically. As long as your page
 does not load content dynamically during scrolling, you can keep this very low or at default.
 
 * Scope: Site
 * Type: Float
 * Unit: Seconds
 * Default: `0`
 * Example:
   ```yaml
   wait-after-scroll: 1.1
   ```
   <details>
   <summary>JSON</summary>

   `"wait-after-scroll": 1.1`
   </details>
 
---

### `scroll-distance-factor`

 This factor is used to calculate the distance that is scrolled vertically before each screenshot. The formula is:
 
 `scroll-distance = viewport-height * scroll-distance-factor`
 
 So with a viewport height of 800 pixels and a scroll-distance-factor of 0.5, JLineup would scroll 400 pixels
 in each step and take screenshots until the maximum scroll height or the end of the page is reached.
 
 This can be helpful if your site loads or renders content dynamically during scrolling, and you want to have 
 more granular scrolling steps.
 
 * Scope: Site
 * Type: Float
 * Default: `1.0`
 * Example:
   ```yaml
   scroll-distance-factor: 0.5
   ```
   <details>
   <summary>JSON</summary>

   `"scroll-distance-factor": 0.5`
   </details>
 
 Since: 4.14.2

---
 
### `warmup-browser-cache-time`

 If this value is greater than 0, JLineup simply loads the page prior to the screenshot run and waits the specified
 amount of seconds to fill the browser cache with everything that can be cached during page load. It can be helpful
 to have a prewarmed cache while doing the first screenshots of a site in a run.

 * Scope: Site
 * Type: Float
 * Unit: Seconds
 * Default: `0`
 * Example:
   ```yaml
   warmup-browser-cache-time: 5
   ```
   <details>
   <summary>JSON</summary>

   `"warmup-browser-cache-time": 5`
   </details>
 
--- 
 
### `javascript`

 This is a mighty option. You can specify and run any given JavaScript after loading the page and prior to making the
 screenshots. This can be used for various things, like throwing things out of the DOM by id or class, replacing images etc.
 Be creative but careful :D
 
 Since JLineup 4.2.0, the JavaScript can be enriched with a special function:
 `jlineup.sleep(int milliseconds)`
 You can mix this into your JavaScript to have real execution pauses, without having to write additional
 async/await or setTimeout functions. This only works in simple, procedural JavaScript blocks, for example in click sequences.
 Don't use it inside of function definitions, only in top level code.
 
 * Scope: Site
 * Type: String
 * Default: `null`
 * Example:
   ```yaml
   javascript: "console.log('This is JavaScript!')"
   ```
   <details>
   <summary>JSON</summary>

   `"javascript": "console.log('This is JavaScript!')"`
   </details>
 
---

### `style`

 You can inject a custom CSS stylesheet into the page before screenshots are taken. The CSS is added as a `<style>`
 element in the document's `<head>`. This is useful for hiding dynamic content, disabling animations, or overriding
 styles that would cause false positives in visual regression tests.

 The style is injected after the custom `javascript` is executed but before `hide-images` and `remove-selectors`
 are processed.

 * Scope: Site
 * Type: String (CSS)
 * Default: `null`
 * Example:
   ```yaml
   style: ".ad-banner { display: none !important; } * { transition: none !important; animation: none !important; }"
   ```

   In YAML, multiline CSS is easy to write:

   ```yaml
   style: |
     .ad-banner { display: none !important; }
     .dynamic-content { visibility: hidden !important; }
     * {
       transition: none !important;
       animation: none !important;
     }
   ```
   <details>
   <summary>JSON</summary>

   `"style": ".ad-banner { display: none !important; } * { transition: none !important; animation: none !important; }"`
   </details>

 Since 5.2.0
 
---

### `http-check`

 It may be required to check connectivity to a page by checking a http return code before making screenshots of it.
 Real browsers don't report a return code to Selenium, because Selenium looks at a page from a user perspective.
 JLineup can make this extra check for any desired http return codes.
 
 This can be helpful, if you want to fail a JLineup job if the page shows a 404. If the *before* and *after* run are
 done on a non-reachable page without a HTTP check, the job would return no error - both error pages are 
 visually identical.
 
 If `enabled` is set to true, all return codes that are not in the whitelist of allowed codes are regarded as failure.
 If you don't explicitly specify allowed codes in the http-check document, there is a default list of these accepted 
 HTTP return codes: `200,202,204,205,206,301,302,303,304,307,308`

 Additionally, you can setup `error-signals`, which accepts a list of strings. If one of those strings appears in the
 body of the checked page, the job also returns an error. This is helpful, if your page returns one of the allowed codes,
 but isn't in the desired state (It was introduced to check for a "sorry"-page that did return a HTTP 200). 
 
 * Scope: Site or Global
 * Type: Document
 * Default: `{ "enabled": false, "allowed-codes": [ 200,202,204,205,206,301,302,303,304,307,308 ], "error-signals":[] }`
 * Example:
   ```yaml
   http-check:
     enabled: true
     allowed-codes:
     - 200
     - 202
     - 204
     - 205
     - 206
     error-signals:
     - error1
     - error2
   ```
   <details>
   <summary>JSON</summary>

   ```json
   "http-check": {
     "enabled": true,
     "allowed-codes": [
       200,
       202,
       204,
       205,
       206
     ],
     "error-signals":["error1","error2"]
   }
   ```
   </details>
            
---
    
### `env-mapping`

 This is a convenience option that can replace parts of the domain that are specified in the config before making
 screenshots.
 
 This can be nice if you want to replace environments that are generated into your lineup config that don't match the 
 real site url. One Example: At OTTO, the generated live step would result in a generated url like https://live.otto.de,
 which is in reality reachable under https://www.otto.de.   
                  
 * Scope: Site
 * Type: Map
 * Default: `{}`
 * Example:
   ```yaml
   env-mapping:
     live: www
   ```
   <details>
   <summary>JSON</summary>

   `"env-mapping": { "live": "www" }`
   </details>
---

### `hide-images`

 This option can be used to hide all images on the page before making screenshots. This can be useful, if you only
 want to check the layout, but not the possibly changing content of pictures on a site.

 * Scope: Site
 * Type: Boolean
 * Default: `false`
 * Example:
   ```yaml
   hide-images: true
   ```
   <details>
   <summary>JSON</summary>

   `"hide-images": true`
   </details>
 
---

### `wait-for-selectors`

 Instead of waiting for a fixed time until your page may be loaded, you can specify certain CSS selectors that should
 be in the DOM until JLineup starts to make screenshots. The `wait-for-page-load` will happen afterwards.
 
 * Scope: Site
 * Type: Set of Strings
 * Default: `null`
 * Example:
   ```yaml
   wait-for-selectors:
   - .wait-for-class
   - "#wait-for-id"
   ```
   <details>
   <summary>JSON</summary>

   `"wait-for-selectors": [ ".wait-for-class", "#wait-for-id" ]`
   </details>
 
  Since: 4.1.0

---

### `wait-for-selectors-timeout`

 If you use `wait-for-selectors` to check if your page is loaded, this is the time that will be waited for until all
 selectors have been found. If the selector(s) didn't appear in time, it depends on `fail-if-selectors-not-found` if
 JLineup will throw an error or goes on with screenshots regardless of the missing DOM objects. 

 * Scope: Site
 * Type: Float
 * Unit: Seconds
 * Default: 15
 * Example:
   ```yaml
   wait-for-selectors-timeout: 20.0
   ```
   <details>
   <summary>JSON</summary>

   `"wait-for-selectors-timeout": 20.0`
   </details>
 
  Since: 4.1.0

---

### `fail-if-selectors-not-found`

 See `wait-for-selectors-timeout` above. Also applies to `hover-selector`: If enabled, the run fails if the element
 to hover isn't found or can't be hovered.

  * Scope: Site
  * Type: Boolean
  * Default: false
  * Example:
    ```yaml
    fail-if-selectors-not-found: true
    ```
    <details>
    <summary>JSON</summary>

    `"fail-if-selectors-not-found": true`
    </details>

 Since: 4.1.0

---

### `remove-selectors`

 You can specify a set of CSS selectors that will be used to remove all nodes found by these selectors from the DOM.
 This is useful if you have content on your site that you don't want in your screenshot comparison. Real life cases
 are animated things, third party content you can't control or content that changes on every call.
 
 The remove operation happens after `wait-for-page-load` and `wait-for-selectors` are finished.
 
 Note: Advanced replacements of dom objects can be realized using the `javascript` feature.
 
 * Scope: Site
 * Type: Set of Strings
 * Default: `null`
 * Example:
   ```yaml
   remove-selectors:
   - "#remove-id"
   - .remove-class
   ```
   <details>
   <summary>JSON</summary>

   `"remove-selectors": [ "#remove-id", ".remove-class" ]`
   </details>
 
 Since: 4.1.0

---

### `hover-selector` (Experimental feature)

 You can specify a CSS selector of an element to hover over with the pointer before the screenshots of a page are
 taken. This is useful for comparing the `:hover` state of navigation menus, buttons, cards or other interactive
 elements. If the selector matches multiple elements, only the first one is hovered.

 JLineup uses Selenium WebDriver Actions to move the pointer to the center of the element. These are input events
 of the browser itself (also in headless mode), so CSS `:hover` pseudo-classes apply, unlike with events dispatched
 by JavaScript.

 The hover happens after page load, `javascript`, `style`, `remove-selectors` and the scroll to the top of the
 page. The page height is measured after the hover, so i.e. opened dropdowns are included. After the screenshots of
 the page are taken, the pointer is moved back to 0,0 of the viewport, where it is at the start of a browser
 session, so the hover doesn't affect the following pages.

 If the element isn't found or can't be hovered, a warning is logged and the screenshots are taken without hover.
 With `fail-if-selectors-not-found: true`, the run fails instead.

 Limitations:
 * The element should be visible at the top of the page (without scrolling). Depending on the browser, an element
   outside the viewport is scrolled into view (and the screenshots don't start at the top of the page), or it can't
   be hovered at all.
 * The pointer stays at the same position of the viewport while JLineup scrolls down the page for the next
   screenshots. The browser then applies `:hover` to the element that is under the pointer after scrolling, so the
   hover is only reliable in the first screenshot. Use `max-scroll-height` to limit the screenshots to the top of the
   page if needed.
 * Devices that emulate touch input (i.e. mobile devices) may not apply `:hover` styles.

 * Scope: Site
 * Type: String (CSS selector)
 * Default: `null`
 * Example:
   ```yaml
   hover-selector: ".main-nav > li:first-child"
   ```
   <details>
   <summary>JSON</summary>

   `"hover-selector": ".main-nav > li:first-child"`
   </details>

 Since: 6.5.0

---

### `wait-after-hover` (Experimental feature)

 Time to wait in seconds (0 to 20) after hovering over the `hover-selector` element before the screenshots are taken. This
 gives CSS transitions or hover animations time to finish. There's no wait if the hover failed.

 * Scope: Site
 * Type: Float
 * Unit: Seconds
 * Default: `0`
 * Example:
   ```yaml
   wait-after-hover: 0.25
   ```
   <details>
   <summary>JSON</summary>

   `"wait-after-hover": 0.25`
   </details>

 Since: 6.5.0

---

### `wait-for-fonts-time`

 If your web fonts load too slow, there may be cases that your page is rendered without a default alternate font,
 which is replaced by the loaded font during a screenshot run. You can explicitly wait for font loading with this
 option.
 
 This should be rarely needed. 

 * Scope: Site
 * Type: Float
 * Unit: Seconds
 * Default: 0
 * Example:
   ```yaml
   wait-for-fonts-time: 3
   ```
   <details>
   <summary>JSON</summary>

   `"wait-for-fonts-time": 3`
   </details>
 
---            
            
### `ignore-anti-aliasing`

 Browsers use anti-aliasing to render smooth fonts, rounded edges, svgs etc. Sometimes, the rendering is not
 deterministic between to renderings of an identical web page. JLineup can ignore differences that are caused by
 anti-aliased pixels. Use this, if JLineup detects differences at edges, that can't be spotted by human eyes
 in the before and after screenshots.
 
 * Scope: Site
 * Type: Boolean
 * Default: `false`
 * Example:
   ```yaml
   ignore-anti-aliasing: true
   ```
   <details>
   <summary>JSON</summary>

   `"ignore-anti-aliasing": true`
   </details>
 
 Since: 4.0.0
 
---

### `max-anti-alias-color-distance`

 Tolerance of the anti-aliasing detection of [`ignore-anti-aliasing`](#ignore-anti-aliasing). A different pixel only
 counts as anti-aliased if its darkest or brightest neighbor is not anti-aliased itself. This value is the color
 tolerance (CIEDE2000) that is used when JLineup checks if those neighbors have the same color. Higher values detect
 more pixels as anti-aliased, `0` is the strictest setting.
 Only used if [`ignore-anti-aliasing`](#ignore-anti-aliasing) is enabled.

 * Scope: Site
 * Type: Float
 * Default: `2.3`
 * Example:
   ```yaml
   max-anti-alias-color-distance: 3.5
   ```
   <details>
   <summary>JSON</summary>

   `"max-anti-alias-color-distance": 3.5`
   </details>

 Since: 4.11.0

---

### `ignore-compression-artifacts`

 Lossy image formats (JPEG, WebP, AVIF) produce small, noisy pixel differences if the same source image is encoded
 twice. This happens i.e. if an image CDN serves the same image from different nodes or providers, which encode it
 independently. The difference is invisible for the human eye, but JLineup detects it, so the comparison becomes flaky.

 With this option, JLineup accepts a different pixel as compression artifact if its own color distance is at most
 `max-pixel-color-distance` and the average colors of the surrounding square (see `radius`) are closer than the
 maximum color distance. Compression noise cancels out in the average, real changes like text, shifted content or
 changed colors don't. Accepted pixels are shown in dark cyan in the difference image.

 Very faint changes (i.e. a 1px line in nearly the same color) may be accepted as well.

 The option is either a boolean, which enables the detection with default values, or a document with these
 settings. A document is enabled, unless it contains `enabled: false`.

 | Setting                    | Type    | Default | Description                                                                                                                                                                                                                                                                                                                       |
 |----------------------------|---------|---------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
 | `enabled`                  | Boolean | `true`  | Allows to keep the settings, but switch the detection off.                                                                                                                                                                                                                                                                        |
 | `radius`                   | Integer | `20`    | The radius (in pixels) of the square around a different pixel, whose average colors are compared. A radius of 20 means a 41x41 pixel square. Bigger values accept stronger noise (i.e. in photos with hair or fabric), but also average out more of small real changes. At the screenshot borders, the square is shifted inward, so it always has the full size. |
 | `max-pixel-color-distance` | Float   | `20`    | Different pixels with a higher color distance (CIEDE2000) than this are never accepted as compression artifacts.                                                                                                                                                                                                                  |
 | `texture-tolerance`        | Float   | `0`     | Busy image areas (hair, fabric, faces) contain stronger compression noise, and changes there are harder to see. With a value greater than 0, the accepted color distance of the averages grows with the local lightness variation: `max-color-distance + texture-tolerance * lightness standard deviation`. See below.            |

 `texture-tolerance` can be combined with a smaller `radius`, i.e. `7` with a tolerance of `0.15`, but it also lowers
 the sensitivity for real color changes in busy areas. On real reports, the default radius without texture
 tolerance worked better.

 * Scope: Site
 * Type: Boolean or Document
 * Default: `false`
 * Example:
   ```yaml
   ignore-compression-artifacts: true
   ```
   ```yaml
   ignore-compression-artifacts:
     radius: 12
     max-pixel-color-distance: 15
     texture-tolerance: 0.15
   ```
   <details>
   <summary>JSON</summary>

   ```json
   "ignore-compression-artifacts": true
   ```
   ```json
   "ignore-compression-artifacts": {
     "radius": 12,
     "max-pixel-color-distance": 15,
     "texture-tolerance": 0.15
   }
   ```
   </details>

 Since: 6.4.0

---

### `ignore-image-content`

 Accepts differences inside images whose URL and position didn't change, i.e. images that were re-encoded by a CDN
 or exchanged in a CMS under the same URL. Layout, text and everything on top of images is still compared. Use it if
 your test is about the page and not about the content of its images.

 For every screenshot, JLineup takes a second screenshot in which all images are replaced by a fine black and white
 checkerboard (without changing the layout), and records the URLs and areas of all images of the page. A different
 pixel is only accepted if all of the following is true:

 * The screenshots without images are identical in both runs (with the usual comparison settings, inside of image
   areas even pixel by pixel). So changed layout, text, badges or other overlays on images are always reported.
 * The pixel lies inside an image element in both runs.
 * The page has the same set of image URLs in both runs. If they differ, nothing is accepted and the report shows a
   neutral note with the changed URLs. If the page looks identical anyway (i.e. after a refactoring), it passes.

 The result with this option never contains more differences than without it. Accepted pixels are shown in dark orange in
 the difference image. The report has a switch between the screenshots with and without images, for all contexts in
 the filter bar and for a single context in its header.

 Covered are `img`, `input type=image`, SVG `image` and CSS `background-image` and `border-image` (also on `::before`
 and `::after` and in open shadow roots). Videos, canvas, iframes, `content: url()`, `list-style-image` and
 `mask-image` are compared as usual.

 Both steps have to run with the option. It takes two more screenshots per scroll position: the one without images,
 and one after restoring the images. If the page changed in between (i.e. by an animation), the screenshot without
 images isn't used for this position. The option has no effect together with [`hide-images`](#hide-images).

 While the option is active, the page scrollbar is hidden during the whole capture, because Chrome's overlay
 scrollbar fades out about a second after scrolling and would otherwise differ between the screenshots with and
 without images.

 * Scope: Site
 * Type: Boolean
 * Default: `false`
 * Example:
   ```yaml
   ignore-image-content: true
   ```
   <details>
   <summary>JSON</summary>

   `"ignore-image-content": true`
   </details>

 Since: 6.4.0

---

### `strict-color-comparison`

 By default, JLineup compares screenshots in a non-strict mode that takes into account that some slight color 
 differences look same for the human eye. To check this, the CIEDE2000 metric is used.
 See https://en.wikipedia.org/wiki/Color_difference for details.
  
 If you don't want this, you can enable the strict color comparison which checks for exactly identical RGB values.
 
 * Scope: Site
 * Type: Boolean
 * Default: `false`
 * Example:
   ```yaml
   strict-color-comparison: true
   ```
   <details>
   <summary>JSON</summary>

   `"strict-color-comparison": true`
   </details>
 
 Since: 4.0.0

---

### `max-color-distance`

 The maximum color distance (CIEDE2000) of two different pixels that still look the same for the human eye. Pixels
 with a lower distance are not reported as difference and are shown in dark blue in the difference image. The default of
 `2.3` is the just noticeable difference. See https://en.wikipedia.org/wiki/Color_difference for details.

 [`ignore-compression-artifacts`](#ignore-compression-artifacts) uses this value as the limit for the average colors
 of the surrounding area.

 It has no effect together with [`strict-color-comparison`](#strict-color-comparison).

 * Scope: Site
 * Type: Float
 * Default: `2.3`
 * Example:
   ```yaml
   max-color-distance: 5
   ```
   <details>
   <summary>JSON</summary>

   `"max-color-distance": 5`
   </details>

 Since: 4.0.0

---

### `devices`

 In older versions, you just could define a global window height and several window widths for your JLineup run.
 To be backwards compatible, this still works, but you should prefer the newer `devices` option.

 Device config allows you to use custom pixel-ratio and mobile emulation in Chrome, and it brings custom user agents.

 The device name "DESKTOP" is generic and leads to the default behavior which works in all browsers: You can specify
 window width and height and the user agent of the used browser is used.

 If you want mobile emulation in Chrome, just specify "MOBILE" as device name. Chrome will be in mobile emulation mode
 for this config. You can also use the device names that Chrome shows in Dev Tools when doing mobile emulation manually,
 like "iPhone X". See https://chromedriver.chromium.org/mobile-emulation for more details on this feature.

 Other browsers ignore this feature and just use window size and user agent.

 * Scope: Site
 * Type: List
 * Default:
   ```yaml
   devices:
   - device-name: DESKTOP
     width: 800
     height: 800
   ```
 * Examples:
   
   ```yaml
   devices:
   - device-name: iPhone X
   ```

   ```yaml
   devices:
   - device-name: MOBILE
     width: 600
     height: 1200
     pixel-ratio: 2.0
     user-agent: My special mobile
   - device-name: DESKTOP
     width: 600
     height: 1200
     user-agent: My special user agent string
     touch: true
   ```

   <details>
   <summary>JSON</summary>

   ```json
   "devices":[
       { 
           "device-name": "DESKTOP",
           "width": 800,
           "height": 800
       }
   ]
   ```

   ```json
   "devices":[
       {
           "device-name": "iPhone X"
       }
   ]
   ```

   ```json
   "devices":[
       { 
           "device-name": "MOBILE",
           "width": 600,
           "height": 1200,
           "pixel-ratio": 2.0,
           "user-agent": "My special mobile"
       },{ 
           "device-name": "DESKTOP",
           "width": 600,
           "height": 1200,
           "user-agent": "My special user agent string",
           "touch": true 
       }
   ]
   ```
   </details>

Since: 4.0.0

---

### `setup-paths`         
               
 These paths are called before doing the JLineup screenshot run.
 You can use this to setup test data at your target service.
 The cookies that are used for the screenshots are also used for these calls.
                                 
 * Scope: Site
 * Type: List of Strings
 * Default: `null`
 * Example:
   ```yaml
   setup-paths:
   - /some/setup/path
   - /some/other/setup/path
   ```
   <details>
   <summary>JSON</summary>

   `"setup-paths": [ "/some/setup/path", "/some/other/setup/path" ]`
   </details>
 
Since: 4.2.0

---

### `cleanup-paths`         
               
 These paths are called after doing the JLineup screenshot run.
 You can use this to cleanup test data at your target service.
 The cookies that are used for the screenshots are also used for these calls.
                                 
 * Scope: Site
 * Type: List of Strings
 * Default: `null`
 * Example:
   ```yaml
   cleanup-paths:
   - /some/cleanup/path
   - /some/other/cleanup/path
   ```
   <details>
   <summary>JSON</summary>

   `"cleanup-paths": [ "/some/cleanup/path", "/some/other/cleanup/path" ]`
   </details>
 
Since: 4.2.0

---

### `page-load-timeout`

 This value is passed through to Selenium for loading the pages. From the Selenium docs:
 
    Sets the amount of time to wait for a page load to complete before throwing an error.
    If the timeout is negative, page loads can be indefinite.
    
 This timeout can help to not wait indefinitely when there are connectivity or page loading problems.
    
 * Scope: Global
 * Type: Integer
 * Unit: Seconds
 * Default: `120`
 * Example:
   ```yaml
   page-load-timeout: 180
   ```
   <details>
   <summary>JSON</summary>

   `"page-load-timeout": 180`
   </details>
  
--- 

### `name`

 You can define a name for your specific JLineup job. The name is shown in the report and on the jobs overview
 page if you use the web version of JLineup.
 
 * Scope: Global
 * Type: String
 * Default: `null`
 * Example:
   ```yaml
   name: Cool name for my JLineup Job
   ```
   <details>
   <summary>JSON</summary>

   `"name": "Cool name for my JLineup Job"`
   </details>
 
---

### `before-label` and `after-label`

 The labels of the 'before' and 'after' screenshots in the HTML reports: column header, image links, slider, zoom view
 and the click-through view. Useful if the screenshots of both steps aren't simply "before" and "after" a change, e.g.
 if a stored reference is compared with the current state of a website.
 Blank values fall back to the defaults. The command line parameters [`--before-label` and `--after-label`](CLI.md)
 override the values of the config.

 * Scope: Global
 * Type: String
 * Default: `Before` and `After`
 * Example:
   ```yaml
   before-label: Reference
   after-label: Current
   ```
   <details>
   <summary>JSON</summary>

   `"before-label": "Reference", "after-label": "Current"`
   </details>

--- 
 
### `window-height` *(deprecated)*

 **Deprecated since JLineup 4.0.0.** Use [`devices`](#devices) instead, which replaces both `window-widths` and `window-height`.

 This is the height of the browser window which JLineup uses.
 
 * Scope: Global
 * Type: Integer
 * Unit: Pixels
 * Default: `800`
 * Example:
   ```yaml
   window-height: 1000
   ```
   <details>
   <summary>JSON</summary>

   `"window-height": 1000`
   </details>
 
---
 
### `report-format`

 This is a deprecated option to switch to an older JSON report format, which is not that useful. Shouldn't be used any
 more and will be removed in the future.
 
 * Scope: Global
 * Type: Integer
 * Range: `1` or `2`
 * Default: `2`
 * Example:
   ```yaml
   report-format: 2
   ```
   <details>
   <summary>JSON</summary>

   `"report-format": 2`
   </details>
 
---

### `screenshot-retries`

 __This option should be used with care. Better don't use it at all. It *may* help in a flaky environment, but it's better
 to fix the flakiness then to use this option.__
 
 JLineup makes screenshots for every permutation of `url` + `path` + `device` + `browser` + `alternating-cookies`. Internally, this combination is 
 called a **screenshot context**. If you specify retries and there is any error during screenshotting one of those
 contexts, this context is retried until a maximum of specified retries is reached. 
   
  * Scope: Global
  * Type: Integer
  * Default: `0`
  * Example:
    ```yaml
    screenshot-retries: 2
    ```
    <details>
    <summary>JSON</summary>

    `"screenshot-retries": 2`
    </details>
  
--- 

### `flaky-tolerance`

 Some pages render slightly differently at certain device resolutions due to timing, lazy loading, or other
 non-deterministic behavior. Instead of failing the whole run, `flaky-tolerance` lets you auto-accept a failing
 screenshot context if enough other device resolutions for the **same page** pass with zero difference.

 Two screenshot contexts are considered "siblings" if they share the same **URL sub-path** and the same set of
 **cookies** — only the device configuration (width, height, device-name) differs between
 them.

 The value specifies the **minimum number of passing sibling contexts** required to auto-accept a failing one.
 For example, with `flaky-tolerance: 2`, a context that shows a difference will still be accepted if at least
 2 other device resolutions of the same page passed with zero difference.

 When a context is auto-accepted, the run **passes**, but the HTML report highlights it with an amber
 `[flaky - accepted]` label so you can investigate.

 This option can be set globally and overridden per URL. A per-URL value takes precedence over the global value
 when it is non-default (non-zero).

 *Advice:* Use this as a safety net for known-flaky device resolutions, not as a substitute for fixing the root
 cause. A value of `0` (default) disables flaky tolerance entirely — this is the recommended setting for most
 projects.

 * Scope: Site or Global
 * Type: Integer
 * Default: `0`
 * Example:
   ```yaml
   # Global setting
   flaky-tolerance: 2

   # Per-URL override
   urls:
     https://www.example.com:
       flaky-tolerance: 3
   ```
   <details>
   <summary>JSON</summary>

   `"flaky-tolerance": 2`
   </details>

 Since: 5.3.0

--- 

### `threads`

 If you specify multiple urls, paths or devices in your config, JLineup can run multiple browser instances in 
 parallel to speed up the job. Keep in mind, that memory and CPU requirements increase when multiple browsers are opened
 at the same time.
 
 If you use the CLI version, this simply sets the number of threads. Although the default is `0`, JLineup uses at least 
 one thread, so `0` or `1` make no difference in that case.
 
 The `0` has another meaning for the web server version, because a maximum of allowed threads per job is configured in
 the web server properties. If the job config says `0` (which is default), the job uses the maximum of allowed
 threads. You can override this through setting an explicit value. If your job configuration value is
 greater than the maximum in the web server properties, the latter wins - so your job cannot use more threads than the
 server allows. Simply leave this configuration at default until you have special requirements for this particular job.
 
 * Scope: Global
 * Type: Integer
 * Default: `0`
 * Example:
   ```yaml
   threads: 2
   ```
   <details>
   <summary>JSON</summary>

   `"threads": 2`
   </details>
 
--- 
 
### `compare-threads`

 Number of threads that compare the screenshots after they were taken (`after` and `compare` steps). Each thread
 compares one screenshot at a time, so memory requirements grow with the number of threads and the size of the
 screenshots. JLineup reduces the number of threads automatically if the available memory (JVM heap) is not
 sufficient for the configured number.

 This is independent of [`threads`](#threads), which sets the number of browsers. `0` (default) means one thread per
 CPU core. The result of the comparison and the order of the report don't depend on this setting.

 In the web server version, the screenshots that are compared at the same time by all jobs together are limited by
 [`jlineup.max-compare-threads`](WEB.md#jlineupmax-compare-threads).

 The CLI option `--compare-threads` overrides this setting.

 * Scope: Global
 * Type: Integer
 * Default: `0`
 * Example:
   ```yaml
   compare-threads: 4
   ```
   <details>
   <summary>JSON</summary>

   `"compare-threads": 4`
   </details>

--- 

### `timeout`

 This is a *global* and *hard* timeout for the whole JLineup job. If the job isn't finished after this time, it fails.
 This can help to end stalled jobs. Of course, a job shouldn't stall, but there may be rare cases
 (which should be fixed!) - this timeout can help to not have an indefinite wait for JLineup in your pipeline in those 
 cases.
 
 * Scope: Global
 * Type: Integer
 * Unit: Seconds
 * Default: `600`
 * Example:
   ```yaml
   timeout: 300
   ```
   <details>
   <summary>JSON</summary>

   `"timeout": 300`
   </details>
 
--- 
 
### `debug`

 This option is for CLI only. If you set this to true, JLineup logs on `DEBUG` level. Can be useful for the CLI version, if you track down strange
 behavior or bugs - or if you simply want to know which steps JLineup is doing in detail.
     
 * Scope: Global
 * Type: Boolean
 * Default: `false`
 * Example:
   ```yaml
   debug: true
   ```
   <details>
   <summary>JSON</summary>

   `"debug": true`
   </details>
 
--- 

### `log-to-file`

 This option is for CLI only. The job output is logged to the file `jlineup.log` in the current working directory if 
 specified.
 
 * Scope: Global
 * Type: Boolean
 * Default: `false`
 * Example:
   ```yaml
   log-to-file: true
   ```
   <details>
   <summary>JSON</summary>

   `"log-to-file": true`
   </details>
 
--- 
 
### `check-for-errors-in-log`

 This option only works for Chrome/Chromium. If there is any error logged to the Chrome console and this setting is
 set to `true`, an error is raised for this screenshot and the run fails.
 
 * Scope: Global
 * Type: Boolean
 * Default: `false`
 * Example:
   ```yaml
   check-for-errors-in-log: false
   ```
   <details>
   <summary>JSON</summary>

   `"check-for-errors-in-log": false`
   </details>
 
 ---

 [Back to Main page](../README.md)
