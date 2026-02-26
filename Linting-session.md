## What is Linting?

Linting is the automated process of using `static analysis` tools—linters—to scan source code for programming errors, bugs, stylistic inconsistencies, and suspicious constructs.

---

## Why Linting Matters for Android Developers

As Android developers, we write code that needs to be:
- **Maintainable** - Code that other developers (or future you) can understand
- **Performant** - Efficient use of device resources
- **Secure** - Protected against common vulnerabilities
- **Bug-free** - Free from common programming mistakes

Linting helps achieve all these goals by catching issues **before** they reach production.

### Key Benefits

| Benefit | Description |
|---------|-------------|
| **Early Bug Detection** | Catch bugs during development, not in production |
| **Code Consistency** | Enforce coding standards across the team |
| **Performance Optimization** | Identify inefficient code patterns |
| **Security Improvements** | Detect potential security vulnerabilities |
| **Time Savings** | Automated checks replace manual code reviews |

---

## Android Lint Tool Overview

Android Lint is a static analysis framework built into the Android Gradle Plugin. It scans your Android project source files for potential bugs and optimization improvements.

### How Android Lint Works

```
App source files (.kt, .java, XML, icons, ProGuard)
         ↓
   lint.xml (optional config)
         ↓
   Lint tool (Gradle / IDE)
         ↓
   Issue report (Inspection Results / build/reports/lint-results-*.html)
```

### Running Lint in Android Studio

1. **From Menu**: **Code → Inspect Code** (then choose scope and profile)
2. **From Terminal**: `.\gradlew lint`
3. **Variant**: Lint checks the default variant; use e.g. `./gradlew lintRelease` for release. Lint is **not** run automatically as part of build—add it to CI if you want it on every build.

### Lint Issue Severity Levels

(As per [official Android Lint docs](https://developer.android.com/studio/write/lint)):

- **Error** – Must fix; can block build if `abortOnError` is true
- **Warning** – Should fix; may cause issues
- **Informational** – Suggestions for improvement
- **Fatal** – Highest severity; always reported
- **Ignore** / **Disable** – Issue not reported
- **Enable** – Explicitly turn on a check

---

## Common Android Lint Rules with Examples

### 1. Hardcoded Strings (HardcodedText)

**Problem**: Hardcoded strings make localization difficult

```kotlin
// ❌ Bad - Hardcoded string
val message = "Hello World"
textView.text = "Click here"
```

```kotlin
// ✅ Good - Using string resources
val message = getString(R.string.hello_world)
textView.setText(R.string.click_here)
```

### 2. Missing Null Check (MissingNullCheck)

**Problem**: Potential NullPointerException

```kotlin
// ❌ Bad - No null check
fun getName(user: User?) {
    println(user.name) // Crash if user is null
}
```

```kotlin
// ✅ Good - Safe null handling
fun getName(user: User?) {
    println(user?.name ?: "Unknown")
}
```

### 3. Unused Resources (UnusedResources)

**Problem**: Wasted APK size

```xml
<!-- ❌ Bad - Unused string resource -->
<string name="unused_string">This is never used</string>
```

Remove unused resources to reduce APK size.

### 4. View IDs Not Unique (UniqueIds)

**Problem**: Duplicate IDs cause unexpected behavior

```xml
<!-- ❌ Bad - Duplicate IDs -->
<Button android:id="@+id/btn_submit" />
<Button android:id="@+id/btn_submit" />
```

```xml
<!-- ✅ Good - Unique IDs -->
<Button android:id="@+id/btn_submit" />
<Button android:id="@+id/btn_cancel" />
```

### 5. Permission Missing (MissingPermission)

**Problem**: App crashes without required permissions

```kotlin
// ❌ Bad - No permission check
fun getLocation() {
    val location = locationManager.getLastKnownLocation()
}
```

```kotlin
// ✅ Good - Permission check
fun getLocation() {
    if (ContextCompat.checkSelfPermission(this, 
        Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
        val location = locationManager.getLastKnownLocation()
    }
}
```

### 6. Memory Leaks - Handler Leak (HandlerLeak)

**Problem**: Handler can cause memory leaks

```kotlin
// ❌ Bad - Handler as non-static inner class
class MyActivity : Activity() {
    private val handler = Handler() {
        // This can leak the Activity
    }
}
```

```kotlin
// ✅ Good - Use static handler or weak reference
class MyActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    
    private val runnable = Runnable {
        // Work to do
    }
    
    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
    }
}
```

### 7. Inefficient Layout (InefficientWeight)

**Problem**: Unnecessary layout performance issues

```xml
<!-- ❌ Bad - Redundant layout weights -->
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="match_parent">
    <TextView
        android:layout_width="0dp"
        android:layout_weight="1" />
    <TextView
        android:layout_width="0dp"
        android:layout_weight="1" />
</LinearLayout>
```

```xml
<!-- ✅ Good - Proper layout optimization -->
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="horizontal">
    <TextView
        android:layout_width="0dp"
        android:layout_weight="1" />
    <TextView
        android:layout_width="0dp"
        android:layout_weight="1" />
</LinearLayout>
```

---

## Additional Android Lint Rules

### 1. StaticFieldLeak (Static Field Leaks)
Static references to Context/View can cause memory leaks.
- Use WeakReference for static context references
- Avoid static view references

### 2. ParcelCreator (Missing Parcelable.Creator)
- Parcelable classes must include companion object CREATOR

### 3. MissingPermission (Missing Permissions)
- Check permissions before using protected APIs
- Handle permission denials gracefully

### 4. CommitTransaction (Uncommitted Transactions)
- Always commit or commitNow fragment transactions

### 5. Recycle (Unrecycled Resources)
- Always recycle TypedArray, Cursor, and other resources

### 6. UseValueOf (Using Constructor Instead of valueOf)
- Use `Integer.valueOf()` instead of `Integer()` for boxed types

### 7. StringFormatInvalid (Invalid String Format)
- Format specifiers must match argument types: `%d` for int, `%s` for String

### 8. StringFormatMatches (Format Mismatch)
- Number of format arguments must match format specifiers

### 9. UseSparseArrays (Sparse Arrays)
- Use SparseArray/SparseBooleanArray instead of HashMap<Integer,..>

### 10. HardcodedPassword (Hardcoded Password)
- Don't hardcode passwords or API keys in strings

### 11. SetJavaScriptEnabled (JavaScript in WebView)
- Only enable JavaScript in WebView when needed

### 12. AllowBackup (Backup Configuration)
- Explicitly configure allowBackup for sensitive data

### 13. ExportedContentProvider/Receiver/Service
- Declare if components are exported or use permissions

### 14. InsecureRandom (Secure Random)
- Use SecureRandom instead of Random for security

---

## Jetpack Compose Lint Rules

- **ComposeNaming**: Composable functions must start with uppercase
- **ComposeModifierMissing/Order**: Use proper modifier order (padding → size → layout)
- **ComposeStable**: Mark classes with @Stable for stable recomposition
- **RememberMissing**: Use remember for derived state
- **MutableStateSubstitution**: Use proper state pattern
- **ComposeKeyMissing**: Provide unique keys for list items
- **ComposeDispatcher**: Use withContext for dispatcher switching
- **RememberNotUsed**: Don't use remember for constants

---

## Android Rules

- **CoroutineDispatchers**: Use correct dispatcher (IO for blocking, Main for UI)
- **SuspendFunction**: Don't block without withContext
- **FlowOperator**: Use Flow operators instead of blocking
- **InjectInject**: Optional params before required in @Inject
- **EarlyReturn**: Use early return to reduce nesting
- **UnnecessaryLet**: Avoid unnecessary safe-call let
- **DataClassShouldBeImmutable**: Use val in data classes
- **VariableCouldBeVal**: Use val instead of var
- **UnusedPrivateMember**: Remove unused declarations
- **MagicNumber**: Use named constants
- **StringTemplate**: Use string interpolation

---

## Demo: Running Android Lint

**Reference:** [Improve your code with lint checks \| Android Developers](https://developer.android.com/studio/write/lint)

### Step 1: Run Lint

```bash
gradlew lint
```

### Step 2: View Lint Report

After running lint, open the report:

- **Path**: `app/build/reports/lint-results-debug.html` (or `lint-results-release.html` for release)
- Open in a browser to see issues with explanations and locations.

### Step 3: Configure Lint Options

In `app/build.gradle.kts` (Kotlin DSL):

```kotlin
android {
    lint {
        abortOnError = true       // stop build on errors
        checkReleaseBuilds = true  // Check release builds
        warningsAsErrors = false   // Set true to treat warnings as errors
        ignoreWarnings = false     // Set true to only report errors
        quiet = false              // Set true to reduce progress output
        checkDependencies = false  // Set true to lint dependencies too
        disable += "UnusedResources"  // Disable specific rules
        enable += "HardcodedText"      // Enable extra rules
        fatal += listOf("NewApi", "InlineMe")  // These always fail build
        baseline = file("lint-baseline.xml")   // Optional: baseline file
    }
}
```

Or in `lint.xml` (project root) to set severity per issue:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<lint>
    <issue id="HardcodedText" severity="error" />
    <issue id="IconMissingDensityFolder" severity="ignore" />
    <issue id="ObsoleteLayoutParam">
        <ignore path="res/layout/activation.xml" />
    </issue>
</lint>
```

To list all available issue IDs (standalone lint tool): `lint --list`

### Step 4: Suppress Lint Warnings (When Necessary)

```kotlin
@SuppressLint("HardcodedText")
fun example() {
    val text = "This is okay in this context"
}
```

Or in XML (add `xmlns:tools="http://schemas.android.com/tools"` to root):

```xml
<EditText
    android:id="@+id/editText"
    tools:ignore="HardcodedText" />
```

---

## Suppressing Lint Warnings

Sometimes you need to suppress lint warnings intentionally:

### In Code (Kotlin)

```kotlin
@SuppressLint("MissingPermission")
fun getLocation() {
    // Location code here
}
```

### In XML

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <item name="textView" tools:ignore="HardcodedText" />
</resources>
```

### In Gradle

```kotlin
// build.gradle.kts
lint {
    disable += "HardcodedText"
    disable += "MissingTranslation"
}
```

```groovy
// build.gradle (Groovy)
lint { disable 'HardcodedText', 'MissingTranslation' }
```

---

## Warnings Baseline (Official Doc)

When you have many existing issues, you can create a **baseline** so only *new* issues fail the build:

1. In `app/build.gradle.kts`: `lint { baseline = file("lint-baseline.xml") }`
2. Run lint (e.g. `gradlew lintDebug -Dlint.baselines.continue=true`); the tool creates `lint-baseline.xml`.
3. Commit the baseline; from then on, only issues not in the baseline are reported.
4. To refresh the baseline, delete `lint-baseline.xml` and run lint again.

**Note:** Baselines apply to batch/CI runs; in-editor checks do not use the baseline.

---

## Best Practices

1. **Run Lint Regularly** - Include in CI/CD pipeline
2. **Fix Issues Promptly** - Don't let technical debt accumulate
3. **Configure Wisely** - Customize rules for your project needs
4. **Use Gradle Properties** - Control lint behavior per build variant
5. **Review Suppressions** - Periodically review suppressed warnings

---

## Documentation and Resources

### Official Documentation
- [Android Lint Official Docs](https://developer.android.com/studio/write/lint)

### Tools & Configuration
- [Android Gradle Plugin Lint](https://developer.android.com/studio/build/gradle-tips#lint)

### Advanced Topics
- [Sonar](https://www.sonarsource.com/resources/library/why-linter/)
- [Detekt (Kotlin Linter)](https://detekt.github.io/detekt/)
- [KtLint (Kotlin Code Style)](https://github.com/pinterest/ktlint)

---

## Summary

Linting helps you:
- Write better, more maintainable code
- Catch bugs early in the development cycle
- Enforce team coding standards
- Improve app performance and security

---

## Session Flow (This Demo)

1. **Open** [Android Lint official doc](https://developer.android.com/studio/write/lint) and this project.
2. **Run** `gradlew lint` (Windows) or `./gradlew lint` (macOS/Linux) from project root.
3. **Open** `app/build/reports/lint-results-debug.html` and walk through reported issues (e.g. in `LintDemoScreen.kt`, `MainActivity.kt`, `res/values/strings.xml`). Use **EXPECTED-LINT-CASES.md** for a full list of expected cases and how `lint.xml` affects each.
4. **Show** how **lint.xml** affects the report: change one issue’s severity (e.g. `HardcodedText` from `error` to `ignore`), run lint again, and show the difference in the HTML report.
5. **Show** suppression: add `@SuppressLint("HardcodedText")` or `tools:ignore="HardcodedText"` and re-run lint.
6. **Show** config: edit `lint.xml` (e.g. uncomment `<ignore path="...">`) or `app/build.gradle.kts` lint block and re-run.
7. **(Optional)** Create a baseline: add `baseline = file("lint-baseline.xml")`, run lint, show that only new issues are reported.
