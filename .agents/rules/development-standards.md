# Rule: Android Development & UI Standards

## Overview

This rule sets the non-negotiable architecture, UI design, performance, accessibility, localization and build standards for all code generated or modified in this repository. Detailed patterns and component references are delegated to the skills in `.agents/skills/`. Priority when guidance conflicts: official Google skills, then `spark-jetpack`, then this file (see `AGENTS.md`).

---

## 1. Architecture

- **Current structure: a single Gradle module `:app`** (package `it.spark.app`). The layers are packages:
  - `presentation/`: Compose screens, components, theme, and ViewModels.
  - `domain/`: pure Kotlin models and use cases, with zero Android SDK dependencies.
  - `data/`: Room DAOs, repositories, and mappers.
- **Dependency direction:** presentation depends only on domain. It never accesses data or network DTOs directly.
- **Future modularization:** when the app grows into feature modules, use `:feature:<name>:domain`, `:feature:<name>:data`, `:feature:<name>:presentation`, plus shared `:core:*` modules. Features never depend on each other. Cross-feature models live in `:core:model` or `:core:domain`. Split a module only when a feature really exists.
- **MVI / UDF presentation pattern:**
  - Every screen defines an immutable `UiState`, a sealed `UiIntent`, and one-off `UiEffect`s, delivered through `Channel<UiEffect>(capacity = Channel.BUFFERED)`.
  - **Top-level tab ViewModels vs. ephemeral second-level ViewModels:** top-level tab ViewModels MUST be hoisted at the main tabs container (`MainTabsRoute`) and exposed with `stateIn(..., SharingStarted.Eagerly, initialValue = ...UiState(isLoading = true))`, paired with `!uiState.isLoading` guards on empty states so switching between tabs NEVER flashes empty states or zero KPI counters. Ephemeral second-level/detail ViewModels use `stateIn(..., SharingStarted.WhileSubscribed(5_000), ...)`.
  - In Compose, collect state with `collectAsStateWithLifecycle()` and effects with `LaunchedEffect`.
- **Data layer and offline-first SSOT:**
  - Repositories expose Room DAO `Flow<T>` as the single source of truth.
  - Map entities and DTOs to domain models (`toDomain()`) at the data boundary.
  - Wrap failures in typed domain errors (`Result<T, DomainError>`).
- **Type-safe navigation with Navigation 3:**
  - Every route MUST implement `NavKey` and be a `@Serializable` Kotlin object or class.
  - Use `NavDisplay` with the `entryProvider` DSL.
  - Keep navigation state across process death and rotation with `rememberNavigationState` (for apps with a bottom bar and several back stacks) or `rememberNavBackStack(startRoute)`.
  - Strictly forbidden: navigation driven by hand-made boolean flags (for example `var isSettingsOpen by remember`) or by monolithic `when {}` selectors.
- **Predictive Back Navigation (Android 13/14+ / API 33+):**
  - Applications MUST declare `android:enableOnBackInvokedCallback="true"` in the `<application>` tag of `AndroidManifest.xml` to enable system-level and in-app predictive back animations.
  - In Navigation 3, `NavDisplay` MUST configure `predictivePopTransitionSpec` alongside `popTransitionSpec` to smoothly animate screen transitions during back swipes.
  - In Compose sub-views, modal dialogs, and search overlays (`AppSearchView`), intercept back events via `BackHandler(enabled = ...)` or `PredictiveBackHandler`.
  - Legacy `Activity.onBackPressed()` and raw `KeyEvent.KEYCODE_BACK` overrides are strictly deprecated and forbidden because they lack gesture progress lifecycles (`OnBackAnimationCallback` / `BackEventCompat`).
- **Dependency injection:** Hilt, with `@HiltViewModel`, `@Inject`, `@Module` and `@Binds`, using constructor injection.
- **Official references:** for deep dives and code blueprints, consult the official Google skills in `.agents/skills/`, in particular `navigation-3` (type-safe navigation), `jetpack-compose-performance` (state stability) and `adaptive` (adaptive layouts).

---

## 2. Design System: Material 3 Expressive

- **Theme and motion (Mandatory M3 Expressive Springs Everywhere):**
  - Wrap the UI with `MaterialExpressiveTheme` and `MotionScheme.expressive()`. Every token returned by `MaterialTheme.motionScheme` (`fastSpatialSpec()`, `defaultSpatialSpec()`, `slowSpatialSpec()`, `fastEffectsSpec()`, `defaultEffectsSpec()`, `slowEffectsSpec()`) is a Material 3 Expressive `SpringSpec`.
  - **Mandatory screen transitions for EVERY screen:** every `NavDisplay` MUST configure `rememberSparkNavTransitions(topLevelRoutes)` and **always pass `sizeTransform = navTransitions.sizeTransform` directly to `NavDisplay`** (because Navigation 3 `1.0.0` `NavDisplay` overrides `ContentTransform.sizeTransform` if not passed to `NavDisplay` directly), alongside `transitionSpec`, `popTransitionSpec`, `predictivePopTransitionSpec`, and `modalMetadata` for vertical modals, driven **exclusively** by `MaterialTheme.motionScheme` springs:
    - **Single `MainTabsRoute` + `AnimatedContent` for Multi-Tab Apps (Canonical Pattern):** In apps with a bottom navigation bar (`NavigationBar` / `ExpressiveImpactNavigationBar`), keep a single `MainTabsRoute` entry inside `NavDisplay` for hierarchical pushes (`MainTabsRoute` → second-level screens such as `SettingsRoute`, detail/editor screens), and switch tabs inside `MainTabsRoute` via `AnimatedContent(targetState = selectedTab, transitionSpec = { navTransitions.tabContentTransform })` (`fadeIn(defaultEffectsSpec) + scaleIn(0.95f, defaultSpatialSpec)` togetherWith `fadeOut(fastEffectsSpec)`, `targetContentZIndex = 1f`, `SizeTransform(clip = false)`). Inside `MainTabsRoute`, a single `Scaffold` hosts the stationary `SparkTopAppBar` (with hoisted per-tab `LazyListState`s computing `isScrolled` synchronously and preserving scroll state, and contextual `SparkTopBarAction(visible = ...)`), preventing `SparkTopAppBar` duplication/scaling and `NavDisplay` `isPop` Z-order ghosting. Add `BackHandler(enabled = backStack.size == 1 && selectedTab != firstTab && !isSearchExpanded) { selectedTab = firstTab }` to return to the first tab.
    - When separate `NavKey` entries are used for top-level routes, `isTopLevelTabSwitch` inspects `(scene.previousEntries + scene.entries)` across **all three** `NavDisplay` specs (`transitionSpec`, `popTransitionSpec`, `predictivePopTransitionSpec`).
    - Hierarchical forward pushes use horizontal slide + fade (`targetContentZIndex = 1f`, `SizeTransform(clip = false)`); hierarchical pops and predictive back use reverse slide + fade with `targetContentZIndex = -1f` so the departing screen slides above the revealing parent.
    - Guard navigation push callbacks against duplicate rapid double-taps (`if (backStack.lastOrNull() != targetRoute) ...`).
  - Interactive micro-interactions, spatial transitions (movement, resizing, screen slides, navigation bar slide-out/in, pill padding), and effects transitions (color, alpha, fade) MUST use `MaterialTheme.motionScheme` tokens (`defaultSpatialSpec()`, `fastSpatialSpec()`, `defaultEffectsSpec()`, `fastEffectsSpec()`). Time-based `tween(...)` and hardcoded manual `spring(...)` calls are strictly forbidden.
- **App icon (Material Symbols, Filled):**
  - Every application MUST have an official adaptive icon (`ic_launcher` and `ic_launcher_round`), generated from a **Material Symbol with Fill active** (`FILL = 1`, Rounded style). See `spark-jetpack` section 16.
  - Built from `ic_launcher_background.xml` (a semantic M3 tone, for example `primaryContainer`) and `ic_launcher_foreground.xml` (a filled vector glyph in `onPrimaryContainer` or `primary`).
- **Dynamic semantic colors (zero hardcoded colors):**
  - NEVER hardcode colors. `Color(0xFF...)` is strictly forbidden in UI components.
  - Colors come strictly from `MaterialTheme.colorScheme.*`.
  - Always pair a container color with its `on<Role>` color (`onPrimaryContainer` on `primaryContainer`, `onSurface` on `surface`, and so on).
  - Use tonal surfaces (`surfaceContainerLowest` through `surfaceContainerHighest`) instead of elevation shadows.
  - Dividers and subtle borders use `outlineVariant`.
- **Multi-level scaffold and bar invariant:**
  - The application-level root `Scaffold` (or root overlay `Box`) hosts ONLY the bottom `NavigationBar` / `ExpressiveImpactNavigationBar` (`visible = isTopLevelDestination && !isSearchExpanded`) and the `SnackbarHost`, outside `NavDisplay` so the bottom bar stays stationary across tab switches and slides down smoothly when entering second-level screens or search.
  - Strictly forbidden: a `TopAppBar` or `when` / `if` conditionals in the root `Scaffold` to abruptly mount/unmount the navigation bar without `AnimatedVisibility`, or duplicating `SparkTopAppBar` inside each tab composable when using `MainTabsRoute`.
  - In multi-tab apps, `MainTabsRoute` owns the single top-level `Scaffold` with the stationary `SparkTopAppBar`, while each tab content composable receives `listState` and `contentPadding` (without duplicating `Scaffold`, `SparkTopAppBar`, or redundant section titles). Every second-level screen (Detail, Editor, Settings) owns its own `Scaffold` with `SparkSecondaryTopAppBar` (`MediumFlexibleTopAppBar`).
  - **WindowInsets and edge-to-edge:** `enableEdgeToEdge()` must always be active in `MainActivity.onCreate()`, accompanied by `window.isNavigationBarContrastEnforced = false` (SDK 29+) to eliminate system scrim overlays. The root `Scaffold` passes `contentWindowInsets = WindowInsets(0.dp)`. When using the floating dock (`ExpressiveImpactNavigationBar`), `NavDisplay` MUST use `Modifier.fillMaxSize()` WITHOUT `Modifier.padding(bottom = innerPadding.calculateBottomPadding())` so child screens draw edge-to-edge behind the floating dock. Bottom spacing is allocated strictly via `contentPadding` on scrollable lists (`LazyColumn`), NEVER via `Modifier.padding(innerPadding)` on the list container.
- **Expressive components and opt-in:**
  - Annotate with `@OptIn(ExperimentalMaterial3ExpressiveApi::class)`.
  - **Three FAB variants, and the medium default (invariant):**
    1. **Standard FAB (56×56 dp):** `RoundedCornerShape(16.dp)`, 24dp icon. For ordinary actions or compact spaces.
    2. **Medium FAB (68×68 dp):** `RoundedCornerShape(20.dp)`, 30dp icon. **THIS IS THE MANDATORY DEFAULT.**
    3. **Large FAB (96×96 dp):** `RoundedCornerShape(28.dp)`, 36dp icon. Use **ONLY** when the action is the crucial, central action of the screen.
  - **NO TEXT IN FABs:** FABs never contain text. Extended FABs with a text label are strictly forbidden. Each FAB contains only a centered icon.
  - **Anti-capsule / squircle:** never use capsule or pill shapes (`CircleShape` or 50% radius) on FABs. Use only the proportional squircle shape.
  - **Elevation exception:** FABs keep the default M3 elevation of `MediumFloatingActionButton`. The no-shadow rule above applies to cards and containers, not to FABs.
  - **Secondary navigation bar tabs (rightmost `+` in top bar):** on any bottom-navigation tab other than the first tab, if the FAB simply adds a single item (instead of acting as an expandable `FloatingActionButtonMenu` with sub-actions), omit the floating FAB and place an `Icons.Rounded.Add` (`+`) action inside `SparkTopAppBar`'s trailing `SparkTopBarActionGroup`, strictly in the **rightmost (last)** position. Keep a floating FAB on the first tab, or on secondary tabs when an expandable `FloatingActionButtonMenu` is required.
- **Typography (Classic and Impact styles):**
  - The standard font is **Google Sans Flex** ([Google Fonts specimen](https://fonts.google.com/specimen/Google+Sans+Flex)), bundled locally as a variable font in `res/font/google_sans_flex.ttf`, for offline, zero-latency rendering.
  - The 30 M3 styles (15 Baseline + 15 Emphasized) are the type scale. See `spark-jetpack` section 6.
  - Two archetypes, chosen during the discovery interview (see `grill-me`):
    1. **Classic style:** standard M3 roles on `GoogleSansFlexFontFamily`. For enterprise and form-heavy apps.
    2. **Impact style:** six-axis parametric typography (`wght`, `wdth`, `ROND`, `GRAD`), Bento hero cards with large numbers, quick-metric strips, contextual greetings, and pill tags. For consumer, wellness and lifestyle apps. Full specifications in `spark-jetpack` section 21.
- **Navigation bar, two archetypes (invariant):**
  - **Classic style:** standard M3 `NavigationBar`, 3 to 5 destinations, icons always visible (outlined when inactive, filled when active), compact pill indicator, label below.
  - **Impact style: Floating Pill Dock:**
    - **Floating pill container:** compact capsule (`shape = CircleShape`), `surfaceContainer` tonal surface, centered at the bottom with breathing room (no background gradient overlay). Content smoothly scrolls underneath without visible rectangular clipping.
    - **Icon only on tap:** inactive destinations show ONLY the text (no icon). The icon of the active destination appears ONLY WHEN IT IS TAPPED, to the left of the text, inside the active pill (`surfaceContainerHighest`).
    - **Native animations & Disappearance (Motion-Physics):** drive both horizontal pill padding (`14.dp + 4.dp * clampedFraction`) and the icon slot width (`28.dp * clampedFraction`) from a single `selectionFraction` animated with `MaterialTheme.motionScheme.defaultSpatialSpec<Float>()` and clamped (`coerceIn(0f, 1f)`). Inside `Box(Modifier.width(28.dp * clampedFraction).height(20.dp).clipToBounds(), Alignment.CenterEnd)`, render `Row(Modifier.requiredWidth(28.dp))` with `Icon(20.dp)` using `Modifier.graphicsLayer { alpha = iconAlpha; scaleX = iconScale; scaleY = iconScale }` (`fastSpatialSpec<Float>()` scale `0.65f -> 1f`, `defaultEffectsSpec<Float>()` alpha) and `Spacer(8.dp)`. Never use `.animateContentSize` on the outer dock `Row`, `AnimatedVisibility(expandHorizontally)` on the icon slot, or dynamic `FontWeight` changes (`fontWeight = FontWeight.Normal`, `maxLines = 1`, `softWrap = false`). Container/content colors animate with `MaterialTheme.motionScheme.defaultEffectsSpec<Color>()`. Switching between top-level navigation bar sections uses `AnimatedContent` inside `MainTabsRoute` with `navTransitions.tabContentTransform` (`fadeIn(defaultEffectsSpec) + scaleIn(0.95f, defaultSpatialSpec)` togetherWith `fadeOut(fastEffectsSpec)`, `targetContentZIndex = 1f`, `SizeTransform(clip = false)`). When the Expressive Navigation Bar hides or reappears (`visible: Boolean`), it animates downward with `slideOutVertically(defaultSpatialSpec, targetOffsetY = { it }) + fadeOut(fastEffectsSpec)` and `slideInVertically(defaultSpatialSpec, initialOffsetY = { it }) + fadeIn(fastEffectsSpec)`.
    - **Maximum of 4 items (ABSOLUTE PROHIBITION OF FALLBACK):** this style accepts 2 to 4 destinations. Falling back to a 5-item bar is strictly forbidden. The information architecture and the flows MUST be condensed into at most 4 main sections.
- **Mandatory circular back button:** in detail and sub-screens, the back button MUST ALWAYS sit in a circular container: `Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.size(40.dp))` with `Icons.AutoMirrored.Rounded.ArrowBack` (`CircularBackButton`).
- **Default Spark! Top App Bar (`SparkTopAppBar` + `SparkTopBarActionGroup`):**
  - Every **top-level (first-level)** screen MUST use `SparkTopAppBar` as the default app bar:
    - **Leading slot (optional menu outside search bar):** render a standalone `Icons.Rounded.Menu` `IconButton` (`48.dp`, `onSurface`, outside the search pill) **ONLY** when the app or screen actually has a navigation drawer/menu (`onMenuClick != null`). Never add or fabricate a menu icon when it is not needed.
    - **Center slot — Search mode (when search is available):** a `56.dp` `CircleShape` pill with container color `MaterialTheme.colorScheme.surfaceContainerHigh` and a clean text-only placeholder (`ExpressiveType.searchBarPlaceholder`, `FlexSearchBarFont` `wght = 520, wdth = 104f, roundness = 75f`, `16.sp`, no icon inside the pill). The placeholder MUST be localized in both EN and IT using `"Search <domain items>"` / `"Cerca <elementi>"` (e.g., `"Search recipes"` / `"Cerca ricette"`, never generic `"Search..."`). Search MUST ALWAYS live exclusively in `SparkTopAppBar`—never inline inside screen body content (such as below a title or below Bento KPI cards).
    - **App-wide persistent search rule:** if search is needed on any screen—even a secondary tab or sub-section (such as an Inventory/Catalog tab)—promote it to a **persistent app-wide search bar** in `SparkTopAppBar` across **every top-level screen** of the app (hosted once in `MainTabsRoute`'s single `Scaffold` with shared `AppSearchView`). Display section titles or greetings below `SparkTopAppBar` in the screen body.
    - **Center slot — Title fallback mode (only for top-level screens when the entire app has no search):** replace the search pill with the app name (root/home) or screen name in restrained expressive typography (`ExpressiveType.appBarTitle`, `FlexAppBarTitleFont` `wght = 650, wdth = 104f, roundness = 65f`, `23.sp`, without extra `FontWeight.Bold`). When the search bar is not used—and especially when there is no leading element on the left (such as a menu icon)—the title MUST be **left/start-aligned (`Alignment.Start`, `16.dp` start padding)**, **NEVER centered** (do NOT center-align the title and do NOT use `CenterAlignedTopAppBar`).
    - **Trailing slot — Connected Action Group (`SparkTopBarActionGroup`):** group `1..3` right-aligned tonal icon buttons (`48.dp × 48.dp`, `2.dp` spacing inside visible items, `surfaceContainerHigh` / `onSurface`, or `secondaryContainer` / `onSecondaryContainer` when `isActive = true`). Connected buttons use `24.dp` outer corners and `8.dp` inner corners computed over **visible actions only** (`SparkTopBarAction.visible`), morphing smoothly via `fastSpatialSpec<Dp>()` + `AnimatedVisibility(expandHorizontally/shrinkHorizontally)` as contextual actions appear/disappear (e.g. a secondary tab's rightmost `+` button `Icons.Rounded.Add`, which MUST ALWAYS be the **rightmost (last)** item in `actions`).
  - **Mandatory SearchView on selection:** tapping the search pill MUST ALWAYS open the full-screen search view (`AppSearchView`) with automatic keyboard focus (`FocusRequester.requestFocus()` + `keyboardController.show()`), back arrow, focused input field, clear button, divider, recent searches (`History` icon), live filtering, `BackHandler` integration, and `MaterialTheme.motionScheme.fastEffectsSpec()`.
- **Default Second-Level & Settings App Bar — Medium Flexible (`SparkSecondaryTopAppBar` / `MediumFlexibleTopAppBar`):**
  - All **second-level screens** (detail screens, sub-screens) and the **Settings screen** (`SettingsScreen`) MUST use **Medium Flexible** (`SparkSecondaryTopAppBar`, built on `androidx.compose.material3.MediumFlexibleTopAppBar`) instead of Small `TopAppBar` or `LargeTopAppBar`.
  - Configure `TopAppBarDefaults.exitUntilCollapsedScrollBehavior()`, bind `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` to the screen's `Scaffold`, include `CircularBackButton` (`40.dp` circle in `surfaceContainerHigh`), optional `subtitle`, and optional trailing `SparkTopBarActionGroup`.
  - Color transitions smoothly from `surface` at rest to `surfaceContainer` on scroll; `title` uses `fontFamily = FlexAppBarTitleFont` without hardcoded `fontSize` so `MediumFlexibleTopAppBar` interpolates size natively from expanded (`112.dp` / `136.dp` with subtitle) to collapsed (`64.dp`).
- **Grouped list standard (unified card blocks):**
  - Related list items are grouped inside one container card (`shape = RoundedCornerShape(16.dp)`), separated by `HorizontalDivider(color = outlineVariant)`, with left icon badges in squircles (about 40dp).
- **Mandatory default heights for app bars:**
  - Never compress or shorten an app bar. Use the standard M3 heights: `72.dp` for `SparkTopAppBar` (with a `56.dp` inner search pill), `112.dp` expanded (`136.dp` with subtitle) collapsing to `64.dp` for `MediumFlexibleTopAppBar` (`SparkSecondaryTopAppBar`), and `152.dp` only when an explicit `LargeFlexibleTopAppBar` / `LargeTopAppBar` hero header is needed.
  - App bars always span the full width of the window (`fillMaxWidth()`).
- **Mandatory settings screen and Spark section (invariant):**
  - Every application MUST provide a dedicated Settings screen, reachable from the profile avatar or the settings button in the top bar.
  - **Spark section (ALWAYS):** the last section of every Settings screen that is created or modified MUST be the Spark section, titled in the device language through string resources (English "Built with Spark!", Italian "Realizzata con Spark!"). It is a grouped card with three interactive entries that open an external URL with `Intent.ACTION_VIEW`:
    1. **Project GitHub:** `https://github.com/leonardo-mais/Spark`.
    2. **Andrea Sorge:** subtitle "Architecture & build", link `https://github.com/Sorgandri03`.
    3. **Leonardo Maistrello:** subtitle "UI & UX", link `https://github.com/leonardo-mais`.
    This requirement is permanent.
- **Strict prohibitions:**
  - Do NOT import Material 2 components from `androidx.compose.material.*`. The icon set `androidx.compose.material.icons.*` is allowed.
  - Do NOT use flat Material 3 designs with sharp default corners or rigid linear animations.
  - Do NOT use `tween(...)`, `keyframes(...)`, `snap(...)`, hardcoded manual `spring(...)` values, or un-animated screens / `NavDisplay` blocks missing `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec`. Every screen transition and UI animation MUST use Material 3 Expressive springs from `MaterialTheme.motionScheme`.
  - Do NOT make an app bar shorter than its default height.
  - Do NOT use custom Canvas or Bezier wave separators. Use tonal containers (`surfaceContainerLow`, `surfaceContainer`) and `HorizontalDivider(color = outlineVariant)`.
  - Do NOT use a single monolithic Scaffold with conditional top and bottom bars.
  - Do NOT place inline search bars inside screen body content (for example below page headers, below Bento KPI cards, or inside `LazyColumn`). Search ALWAYS lives exclusively in `SparkTopAppBar` and remains persistent across all top-level screens whenever any screen in the app includes search.
  - **ZERO EMOJI POLICY:** do NOT use emoji anywhere in the app: UI, Compose code, resources (titles, descriptions, empty states, chips, buttons, notifications, dialogs, or `strings.xml`). Represent visual concepts only with official Material vector icons or Material Symbols.
- **Component signatures and references:** before writing UI components, consult the `spark-jetpack` skill to verify the official signatures and the anti-hallucination rules. **Priority:** official Google skills > `spark-jetpack` > this file.

---

## 3. Compose Performance & Recomposition Hygiene

- **UiState stability:** annotate UI state data classes with `@Immutable` or `@Stable`, and make sure every property is an immutable primitive, data class, or persistent collection. This lets the Compose compiler skip recompositions.
- **Lazy collections (`LazyColumn` / `LazyRow`):**
  - ALWAYS provide a stable key: `items(items, key = { it.id })`.
  - Provide `contentType = { ... }` in heterogeneous lists, to enable item reuse.
- **Composition-phase optimization:**
  - Use `derivedStateOf` for state computed from frequently changing observables (scroll offset, live filtering, enabled-button criteria).
  - Defer state reads with lambda modifiers (`Modifier.offset { ... }`, `Modifier.graphicsLayer { ... }`) so animations skip composition and, when possible, layout.

---

## 4. State Restoration & UI Resilience

- **Process death and configuration changes:**
  - Ephemeral input (partially typed text, search drafts, active filters) MUST survive process death and screen rotation.
  - Use `rememberSaveable` for UI-local state, or `SavedStateHandle` inside the ViewModel.
- **The four fundamental UI states:** every screen MUST explicitly handle all four:
  1. **Loading:** render `LinearWavyProgressIndicator` or `CircularWavyProgressIndicator`, or a `LoadingIndicator`.
  2. **Empty:** a meaningful illustration or message, with a clear call to action.
  3. **Content:** the standard data display.
  4. **Error:** a user-friendly explanation with a retry action (`Button` or `SnackbarAction`).
  - Never show blank screens, unhandled exceptions, or silent failures.

---

## 5. Privacy, Contextual Permissions & Modern Android APIs

- **Contextual permission requests:**
  - NEVER request permissions on cold start or at app launch.
  - Request runtime permissions only in response to an explicit user action, with a clear rationale dialog when needed.
  - Handle refusal gracefully: offer a fallback, or guide the user to system settings, without infinite prompt loops.
- **Android 13/14+ capabilities:**
  - **Notifications:** check and request `POST_NOTIFICATIONS` before sending alerts.
  - **Photo and media picker:** use the Android Photo Picker (`ActivityResultContracts.PickVisualMedia`). Do not request broad `READ_EXTERNAL_STORAGE` or `READ_MEDIA_*` permissions.

---

## 6. Accessibility (A11y) & Inclusive Usability

- **Minimum touch target:** every interactive element (buttons, icon buttons, switches, chips) MUST have an effective touch target of at least **48×48 dp** (`Modifier.minimumInteractiveComponentSize()`).
- **Semantic content descriptions:**
  - Informative and interactive icons or images MUST provide a localized `contentDescription = stringResource(...)`.
  - Purely decorative icons next to visible text MUST set `contentDescription = null`, so TalkBack does not read them twice.
- **Dynamic font scaling:**
  - ALWAYS use `sp` units for text sizes, never `dp`.
  - Layouts must adapt and must not clip or truncate text at 130%–200% system font scale.

---

## 7. Localization & System Formatting (i18n)

- **Zero hardcoded strings:**
  - Hardcoded user-visible strings in composables (`Text("Save")`) are strictly forbidden. All UI copy MUST use `stringResource(R.string.<id>)`. This includes content descriptions.
  - **Language strategy:** English is the default, in `res/values/strings.xml`. Other languages live in `res/values-<code>/strings.xml` (for example `values-it/strings.xml` for Italian), and Android selects them from the device language. Every new key MUST be added to every locale file that the project ships.
  - Repository files (rules, skills, documentation, code comments) are written in English, regardless of the app locales.
- **System-aware formatters:**
  - Never concatenate or format dates, times, currencies or numbers by hand with static punctuation.
  - Use system formatters (`DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)`, `NumberFormat.getCurrencyInstance()`, and so on) so the device locale conventions apply.
- **Zero emoji invariant:** UI copy and localized resources (`strings.xml`, every locale) must NEVER contain emoji. Use Material Symbols or vector drawables for icons.

---

## 8. Build & Delivery Invariants

- **Build tooling:** `./gradlew testDebugUnitTest`, `./gradlew assembleDebug` and `./gradlew assembleRelease` are the build entry points.
- **Universal root `/apk` delivery:**
  - ALL APK outputs (debug, release, local scripts, CI/CD) MUST be placed in `<projectRoot>/apk/`.
  - Naming convention: `apk/<AppName>-v<versionName>-b<versionCode>-<buildType>.apk`.
  - Print the SHA-256 checksum, size and date when an APK is generated.
- **Continuous release:**
  - Release automation is `./release-agent` (a wrapper around `scripts/release.sh`). Usage: `./release-agent [patch|minor|major] -m "Release notes"`.
  - The agent runs `./release-agent` through the shell whenever a version bump, an Obtainium feed update or a release is requested. The user is never asked to run release commands by hand.
- **Signing:** release builds use the project release keystore (v2 signing scheme), with its credentials read from the environment as described in section 9. If the keystore or a password is missing, the release build fails. There is no fallback to the debug key.

---

## 9. Secrets & Sensitive Data (invariant)

- **Never in clear text in code or in the repository:** passwords, tokens, API keys, signing credentials (keystore path, alias, passwords) and private URLs must NEVER appear in sources, `build.gradle.kts`, `gradle.properties`, scripts, documentation or tests.
- **Only environment variables or a local `.env` file:** read sensitive values with `System.getenv(...)` or from a local `.env` file. The repository stores only a template without values (`.env.example`).
- **No fallback to real values:** when a secret is missing, the build MUST fail with a clear message (for example `requireNotNull(System.getenv("..."))`). It must never fall back to a default secret value.
- **Keystores:** `*.jks` and `*.keystore` files are never committed (they are in `.gitignore`).
- **Logs and responses:** never print or report secret values.
