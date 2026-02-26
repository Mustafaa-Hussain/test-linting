# Expected Lint Cases in `lint-results-debug.html`

This document lists the **expected issues** in this demo project so you can walk through the report and show how `lint.xml` affects the linting process.

## How to generate the report

```bash
# Windows
.\gradlew lint

# macOS / Linux
./gradlew lint
```

Open: **`app/build/reports/lint-results-debug.html`**

---

## Expected cases by category

### 1. **HardcodedText** (severity: **error** in `lint.xml`)

| Location | What to show |
|----------|----------------|
| `LintDemoScreen.kt` | `"Click me"`, `"This should start with uppercase"`, `"Button"`, `"Welcome, " + name`, `"Total: $total"`, `"Hello World"`, `"Value: $neverReassigned"`, `"Hello"` |
| `MainActivity.kt` | `"Hello $name!"` in `Greeting` |
| `res/layout/demo_lint_layout.xml` | `"This is hardcoded label"`, `"Submit"` on Button |

**Effect of lint.xml:** Set to `error` → these appear as **Errors** and can fail the build if `abortOnError = true`.

---

### 2. **UnusedResources** (severity: **warning** in `lint.xml`)

| Resource | File |
|----------|------|
| `unused_string`, `another_unused`, `un_used_string` | `res/values/strings.xml` |
| `unused_demo_color` | `res/values/colors.xml` |
| `demo_lint_layout.xml` (if never inflated) | `res/layout/` |

**Effect of lint.xml:** Set to `warning` → reported as Warnings. Change to `ignore` to hide; change to `error` to fail the build.

---

### 3. **ComposableNaming** (severity: **warning**)

| Location | Issue |
|----------|--------|
| `LintDemoScreen.kt` | `fun lowercaseComposable()` should be `LowerCaseComposable()` (uppercase first letter) |

**Effect of lint.xml:** Set to `warning` → appears in report. Set to `ignore` to suppress.

---

### 4. **StringTemplate** (severity: **informational**)

| Location | Issue |
|----------|--------|
| `LintDemoScreen.kt` → `StringTemplateDemo()` | `"Welcome, " + name` should be `"Welcome, $name"` |

**Effect of lint.xml:** Set to `informational` → appears as suggestion. Change to `warning` or `error` to escalate.

---

### 5. **VariableCouldBeVal** (severity: **informational**)

| Location | Issue |
|----------|--------|
| `LintDemoScreen.kt` → `VariableCouldBeValDemo()` | `var neverReassigned` is never reassigned → should be `val` |

**Effect of lint.xml:** Same as above; severity controls how prominently it appears.

---

### 6. **Unused variable / parameter**

May appear as **UnusedVariable**, **UnusedParameter**, or similar depending on IDE/AGP:

| Location | Issue |
|----------|--------|
| `UnusedParameterDemo(name: String)` | Parameter `name` is never used |
| `UnusedVariableDemo()` | `unusedLocal` is never used |

---

### 7. **Modifier order / Compose (if available)**

| Location | Issue |
|----------|--------|
| `ModifierOrderDemo()` | Modifier order: `.size().padding().fillMaxSize()` – order can affect layout; lint may suggest padding before size. |

---

## How `lint.xml` affects the report

| Action in lint.xml | Effect on report |
|--------------------|------------------|
| `<issue id="HardcodedText" severity="error" />` | All HardcodedText appear as **Errors** (red, count in “Errors” summary). |
| `<issue id="UnusedResources" severity="warning" />` | Unused resources appear as **Warnings** (yellow). |
| `<issue id="TypographyQuotes" severity="ignore" />` | TypographyQuotes issues **do not appear** in the report. |
| `<ignore path="res/values/strings.xml" />` inside an issue | That issue is **not** reported for the specified file(s). |

**Demo flow:**

1. Run `.\gradlew lint` and open `lint-results-debug.html`.
2. Point out **Errors** (e.g. HardcodedText) and **Warnings** (e.g. UnusedResources, ComposableNaming).
3. Change one issue in `lint.xml` (e.g. `HardcodedText` from `error` to `ignore`), run lint again → that category disappears or moves to a different severity.
4. Uncomment the `<ignore path="...">` block for UnusedResources and run again → only that file is excluded for that rule.

---

## Quick reference: severity in lint.xml

| Severity | In report |
|----------|-----------|
| `fatal` | Highest; always reported as error. |
| `error` | Errors; can fail build. |
| `warning` | Warnings. |
| `informational` | Info/suggestions. |
| `ignore` | Not reported. |

See [Android Lint docs](https://developer.android.com/studio/write/lint) for the full list of issue IDs and options.
