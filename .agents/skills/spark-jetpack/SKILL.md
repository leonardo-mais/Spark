---
name: spark-jetpack
description: Official guidelines for UI design using Material 3 Expressive in Jetpack Compose. Defines the 30 typography styles (Baseline + Emphasized), HCT color tokens (including Fixed and Surface Containers), MotionScheme physics, exact component mapping, and architectural patterns for Android apps.
---

# Material 3 Expressive UI Design Skill

This document defines the design constraints, token semantics, and implementation rules required to generate or review interfaces that are 100% compliant with **Material 3 Expressive** in **Jetpack Compose** on Android.

---

## 1. Fundamental Principles of Material 3 Expressive

* **Typographic and Formal Boldness:** Distinct contrasts between rounded geometries, organic shapes (`MaterialShapes`), controlled asymmetries, and a 30-style typographic scale (15 Baseline + 15 Emphasized) powered by Google Sans Flex.
* **Tonal Surfaces Over Shadows:** Depth is expressed exclusively through the 5 tonal levels of `Surface Container` (`Lowest`, `Low`, `Standard`, `High`, `Highest`), eliminating the use of drop shadows (`Modifier.shadow`, `shadowElevation`) or legacy elevation-based `tonalElevation` for content hierarchy.
* **Motion Physics (Motion Scheme):** Spatial animations employ physical springs (`Spring`) with natural subtle overshoot provided by `MaterialTheme.motionScheme`, while color and opacity transitions use non-bouncing curves (`EffectsSpec`). Motion animation **MUST** be applied for every transition.
* **Semantic Adaptability:** No color, shape, or dimension must be hardcoded; every visual element must draw strictly from `MaterialTheme` tokens.

Official resources:
* [Building with M3 Expressive](https://m3.material.io/blog/building-with-m3-expressive)
* [M3 Expressive Motion Theming](https://m3.material.io/blog/m3-expressive-motion-theming)
* [Material 3 Components Spec](https://m3.material.io/components)
* [M3 Color & Token System](https://m3.material.io/styles/color/the-color-system/tokens)
* [Jetpack Compose Material 3 API Reference](https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary)
* [AndroidX Material3 Release Notes](https://developer.android.com/jetpack/androidx/releases/compose-material3)

---

## 2. Jetpack Compose Prerequisites & Dependencies

Expressive components reside in the `androidx.compose.material3` package and require modern versions of Material 3:
* **Minimum Gradle Dependency:** `androidx.compose.material3:material3:1.4.0-alpha14` (or `1.4.0+` / updated BOM).
* **Mandatory Opt-In:** All Expressive components and themes require the annotation:
  ```kotlin
  @OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
  ```
  Apply this annotation at the Composable function level or at the file level (`@file:OptIn(...)`).
* **Theme Setup:** Initialize the UI hierarchy with `MaterialExpressiveTheme` (which sets `MotionScheme.expressive()` by default):
  ```kotlin
  @OptIn(ExperimentalMaterial3ExpressiveApi::class)
  @Composable
  fun SparkAppTheme(
      colorScheme: ColorScheme,
      content: @Composable () -> Unit
  ) {
      MaterialExpressiveTheme(
          colorScheme = colorScheme,
          motionScheme = MotionScheme.expressive(),
          typography = SparkExpressiveTypography,
          shapes = SparkShapes,
          content = content
      )
  }
  ```

---

## 3. Component Selection Matrix & Reference Protocol (Zero Hallucinations)

> **CRITICAL AGENT RULE:** Before writing any Composable, verify the exact API name in `androidx.compose.material3` using the table below. For advanced implementation details, signatures, and parameters, you **MUST** read the local documents in [`./references/`](./references/README.md) using dedicated file-reading tools:

* [**Navigation & Toolbars** (`./references/navigation.md`)](./references/navigation.md) — TopAppBars, FloatingToolbars, NavigationBar, WideNavigationRail, Drawer, Tabs (individual specs in `./references/components/app-bars.md`, `navigation-bar.md`, `toolbars.md`, `floating-bar.md`, `tabs.md`)
* [**Actions & Buttons** (`./references/actions.md`)](./references/actions.md) — Common Buttons, SplitButtonLayout, ButtonGroup, IconButtons, Medium/Large FABs, FAB Menu (individual specs in `./references/components/floating-action-buttons-fabs.md`, `split-button.md`, `button-groups.md`, `icon-buttons.md`)
* [**Inputs & Selection** (`./references/inputs.md`)](./references/inputs.md) — OutlinedTextField, Sliders, Switch, Checkbox, Radio, Date & Time Pickers (individual specs in `./references/components/text-fields.md`, `sliders.md`, `switch.md`, `date-picker.md`, `time-picker.md`)
* [**Containment & Surfaces** (`./references/containment-surfaces.md`)](./references/containment-surfaces.md) — Cards, GroupedListCard, Bottom/Side Sheets, Dialogs, Menus, SearchBar / AppSearchView, Tooltips (individual specs in `./references/components/cards.md`, `search.md`, `bottom-sheets.md`, `dialogs.md`)
* [**Display & Feedback** (`./references/display-feedback.md`)](./references/display-feedback.md) — Lists, Grids, Carousel, Chips, Wavy Progress Indicators, LoadingIndicator, Badges, Snackbar (individual specs in `./references/components/progress-indicator.md`, `loading-indicator.md`, `carousel.md`, `chips.md`, `lists.md`)

### 3.1 Quick Mapping: Use Case $\rightarrow$ Official M3 Expressive Composable

| Use Case / UI Intent | Official Composable (`androidx.compose.material3`) | Signature / Critical Usage Notes |
| :--- | :--- | :--- |
| **Linear Determinate / Indeterminate Progress** | `LinearWavyProgressIndicator` | Use lambda `progress = { floatValue }` for determinate, omit `progress` for indeterminate. **NEVER** write `WavyLinearProgressIndicator`. |
| **Circular Wavy Progress** | `CircularWavyProgressIndicator` | Use lambda `progress = { floatValue }` or indeterminate overload. **NEVER** write `WavyCircularProgressIndicator`. |
| **Short Wait / Loading (Morphing)** | `LoadingIndicator` / `ContainedLoadingIndicator` | Replaces the traditional circular spinner for expressive loading states featuring shape morphing. |
| **Floating Primary Action (Default)** | `MediumFloatingActionButton` | **Mandatory default** (68dp, squircle `20.dp`, icon `30.dp`). Icon only, never text. |
| **Monumental Primary Action** | `LargeFloatingActionButton` | Only for crucial hero actions (96dp, squircle `28.dp`, icon `36.dp`). Icon only, never text. |
| **Expandable FAB with Sub-Actions** | `FloatingActionButtonMenu` + `ToggleFloatingActionButton` | Replaces manual mini-FAB stacks. Contains `FloatingActionButtonMenuItem`. |
| **Dual Button (Primary Action + Contextual Menu)** | `SplitButtonLayout` | Use `leadingButton = { SplitButtonDefaults.LeadingButton(...) }` and `trailingButton = { SplitButtonDefaults.TrailingButton(...) }`. |
| **Connected Button Group / Selection** | `ButtonGroup` | Replaces `SegmentedButton`. Uses nested `ToggleButton` or `IconToggleButton` with shape morphing on press. |
| **Contextual Floating Toolbar** | `HorizontalFloatingToolbar` / `VerticalFloatingToolbar` | Supports `FloatingToolbarDefaults.vibrantFloatingToolbarColors()` or `standardFloatingToolbarColors()`, with optional integrated FAB. |
| **Tablet / Foldable / Desktop Navigation** | `WideNavigationRail` / `ModalWideNavigationRail` | Replaces the legacy fixed `NavigationRail` when expandable labels are required. |
| **Image Carousel / Expressive Cards** | `HorizontalMultiBrowseCarousel` / `HorizontalUncontainedCarousel` | Requires `rememberCarouselState { itemCount }`. |
| **Default Spark! Top App Bar (Top-Level)** | `SparkTopAppBar` + `SparkTopBarActionGroup` + `AppSearchView` | Section 14 & 21.8: `surfaceContainerHigh` search pill (or `ExpressiveType.appBarTitle` fallback when the app has no search), optional outside menu icon only when needed, and connected `48.dp` trailing action buttons. |
| **Default Second-Level & Settings App Bar** | `SparkSecondaryTopAppBar` (`MediumFlexibleTopAppBar`) | Section 13 & 21.8: Mandatory default (`112.dp`–`136.dp` → `64.dp`) for detail/sub-screens and Settings, with `exitUntilCollapsedScrollBehavior()`, `CircularBackButton`, and optional `SparkTopBarActionGroup`. |

---

## 4. Anti-Hallucination Rules (Negative Constraints)

Strictly adhere to the following conversion table:

| ❌ NEVER USE (Deprecated / Hallucinated) | ✅ ALWAYS USE (Jetpack Compose M3 Expressive) | Notes |
| :--- | :--- | :--- |
| `MaterialTheme.colors.*` | `MaterialTheme.colorScheme.*` | `colors` belongs to Material 2 |
| `Divider(...)` | `HorizontalDivider(...)` or `VerticalDivider(...)` | `Divider` is deprecated in M3 |
| `BottomNavigation` / `BottomNavigationItem` | `NavigationBar` or `ExpressiveImpactNavigationBar` | M2 deprecated |
| `SegmentedButton` / `SingleChoiceSegmentedButtonRow` | `ButtonGroup` or `SplitButtonLayout` | M3 Expressive favors Connected Button Groups |
| `WavyLinearProgressIndicator` *(Incorrect name!)* | `LinearWavyProgressIndicator(progress = { ... })` | Mind the word order in the real API |
| `WavyCircularProgressIndicator` *(Incorrect name!)* | `CircularWavyProgressIndicator(progress = { ... })` | Mind the word order in the real API |
| `LinearProgressIndicator(progress = 0.5f)` | `LinearWavyProgressIndicator(progress = { 0.5f })` | `progress` **MUST** always be a lambda `() -> Float` |
| `SplitButton(...)` *(Non-existent!)* | `SplitButtonLayout(leadingButton = ..., trailingButton = ...)` | Exact Composable name in M3 1.4+ |
| `CircleShape` or 50% radius on FAB | `MediumFloatingActionButton` with `RoundedCornerShape(20.dp)` | FAB squircle: NEVER create pills or 50% circles |
| `ExtendedFloatingActionButton` with text | `MediumFloatingActionButton` or `LargeFloatingActionButton` (icon only) | Absolute ban on text labels inside FABs |
| `Modifier.shadow(...)`, `shadowElevation`, `tonalElevation` | `containerColor = MaterialTheme.colorScheme.surfaceContainer*` | Use the 5 Surface Container tiers, never elevation/shadows |
| `MaterialTheme.typography.h1..h6`, `body1`, `subtitle1` | `display*`, `headline*`, `title*`, `body*`, `label*` (and `*Emphasized`) | Use the 30 official M3 Expressive styles |
| `MaterialTheme.shapes.pill` or `shapes.circle` | `CircleShape` (`androidx.compose.foundation.shape.CircleShape`) | `shapes.pill` does not exist in Compose |
| `Color(0xFF...)` or `.copy(alpha = ...)` on containers | `MaterialTheme.colorScheme.<role>` | Alpha on containers breaks WCAG contrast |
| Hardcoded strings (`Text("Save")`) | `Text(stringResource(R.string.save))` | Dual-language EN + IT mandatory (`Rule 7`) |
| Emojis in UI (e.g., 💊, 🏠, ⚠️, 🎉, 👤, 📦) | Material Vector Icons (`Icons.*`, Material Symbols XML) | **ABSOLUTE BAN ON EMOJIS IN APPS** |
| Inline search bar/pill inside screen body or `LazyColumn` (e.g. below title or Bento KPI strip) | `SparkTopAppBar` (Search mode) + `AppSearchView` | Search MUST ALWAYS live in `SparkTopAppBar` and stay persistent across all top-level screens whenever any screen uses search |
| `tween(...)`, `keyframes(...)`, hardcoded `spring(...)`, or un-animated `NavDisplay` | `MaterialTheme.motionScheme.*` springs + `rememberSparkNavTransitions` | All 6 `MotionScheme.expressive()` tokens are `SpringSpec`s; every screen transition MUST use them across `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec` |

> **🚫 ABSOLUTE BAN ON EMOJIS IN APPLICATIONS (Zero Emoji Policy):**
> Inserting emoji characters or symbols anywhere in the application's user interface is strictly prohibited (whether in Compose layout files, `strings.xml`, titles, descriptions, buttons, cards, chips, notifications, or empty states). Any iconic or visual concept must be represented **EXCLUSIVELY** via official Material vector icons (`androidx.compose.material.icons.*` or vector XML Material Symbols).

---

## 5. Dynamic Color System (HCT) & Surface Hierarchy

The interface strictly consumes semantic tokens from `MaterialTheme.colorScheme` based on the perceptually uniform HCT (Hue, Chroma, Tone) color space.

### 5.1 Semantic Mapping of Color Roles

| Semantic Role | Usage Context |
| :--- | :--- |
| `primary` / `onPrimary` | Key action with maximum visual prominence (FAB, primary buttons, active indicators). |
| `primaryContainer` / `onPrimaryContainer` | Medium-prominence areas with strong affinity to primary actions (tonal FABs, hero banners). |
| `secondary` / `onSecondary` | Supporting secondary elements (active filters, selected toggles). |
| `secondaryContainer` / `onSecondaryContainer` | Classic `NavigationBar` pill indicator, selected chips, related containers. |
| `tertiary` / `onTertiary` | Creative contrasting accents to balance UI elements or highlight new features. |
| `tertiaryContainer` / `onTertiaryContainer` | Badges, promotional pills, positive state indicators, and secondary KPIs. |
| `primaryFixed` / `primaryFixedDim` / `onPrimaryFixed` | *(M3 Expressive)* Roles maintaining the exact same tone across both Light and Dark themes. Ideal for hero cards or invariant brand accents. Equivalent tokens exist for `secondaryFixed*` and `tertiaryFixed*`. |
| `error` / `onError` / `errorContainer` / `onErrorContainer` | Critical error states, depleted inventory, alerts, or destructive actions. Never apply alpha to `errorContainer`. |
| `outline` | High-contrast boundaries (3:1) for text fields (`OutlinedTextField`), unselected chips, or focus rings. |
| `outlineVariant` | Subtle separators (`HorizontalDivider` / `VerticalDivider`) and low-contrast decorative borders. |
| `inverseSurface` / `inverseOnSurface` / `inversePrimary` | Snackbars, high-contrast tooltips, or contextual banners inverted against the active theme. |
| `scrim` | Modal backdrop veil behind BottomSheets, Dialogs, or Navigation Drawers. |

**Fundamental Pairing Rule:** ALWAYS pair every container with its corresponding `on<Role>` token (e.g., `onPrimaryContainer` on `primaryContainer`, `onErrorContainer` on `errorContainer`, `onSurface` on `surfaceContainer*`), or use `contentColorFor(containerColor)`.

### 5.2 Tonal Hierarchy of Surfaces (The 5 Surface Containers)

In M3 Expressive, shadows (`shadowElevation`) and dynamic `tonalElevation` are **NOT** used to separate cards; hierarchy is governed strictly by surface tokens:

| Surface Token | Hierarchical Role and Use Case |
| :--- | :--- |
| `surface` | Default screen baseline background (`Scaffold` `containerColor`) and `TopAppBar` at rest (`scroll = 0`). |
| `surfaceDim` | Dimmed baseline background for secondary areas or split-screen layouts on large displays. |
| `surfaceBright` | Brightest surface across both Light and Dark themes for elevated highlights requiring maximum contrast. |
| `surfaceContainerLowest` | Container with minimal separation (cards nested inside another card on light themes). |
| `surfaceContainerLow` | Container for grouped lists (`GroupedListCard`) and Classic `NavigationBar` (subtler contrast: darker in dark theme, lighter in light theme). |
| `surfaceContainer` | Standard default value for Bento cards, Floating Pill Dock, Bottom Sheets, and scrolled `SparkTopAppBar`. |
| `surfaceContainerHigh` | Elements requiring immediate prominence: `SparkTopAppBar` search pill and connected trailing action buttons (`SparkTopBarActionGroup`), scrolled standard `TopAppBar`, circular back buttons, Dialogs. |
| `surfaceContainerHighest` | Maximum tonal contrast: active pill in Floating Dock, filled input fields, inactive tracks of `LinearWavyProgressIndicator`, interactive chips. |

---

## 6. Expressive Typography (30 M3 Styles + 6-Axis Google Sans Flex)

The official and mandatory font is **Google Sans Flex**, bundled locally in `res/font/google_sans_flex.ttf` (zero latency, 100% offline support), featuring 6 variable axes (`wght`, `wdth`, `slnt`, `opsz`, `GRAD`, `ROND`).

### 6.1 The 30 Official Roles of `MaterialTheme.typography` (15 Baseline + 15 Emphasized)

Material 3 Expressive expands the typographic scale from 15 to 30 native styles. Every classic role (`Large`, `Medium`, `Small`) features an `*Emphasized` counterpart (with heavier weight and expressive width/roundness) to direct visual focus without introducing arbitrary non-standard styles:

* **Display:** `displayLarge` / `displayLargeEmphasized` (57sp), `displayMedium` / `displayMediumEmphasized` (45sp), `displaySmall` / `displaySmallEmphasized` (36sp) — Hero numbers and monumental metrics.
* **Headline:** `headlineLarge` / `headlineLargeEmphasized` (32sp), `headlineMedium` / `headlineMediumEmphasized` (28sp), `headlineSmall` / `headlineSmallEmphasized` (24sp) — Page headings, contextual greetings, and key sections.
* **Title:** `titleLarge` / `titleLargeEmphasized` (22sp), `titleMedium` / `titleMediumEmphasized` (16sp), `titleSmall` / `titleSmallEmphasized` (14sp) — Card headings, TopAppBars, dialogs, and list groups.
* **Body:** `bodyLarge` / `bodyLargeEmphasized` (16sp), `bodyMedium` / `bodyMediumEmphasized` (14sp), `bodySmall` / `bodySmallEmphasized` (12sp) — Reading copy, subtitles, and inline emphasized values.
* **Label:** `labelLarge` / `labelLargeEmphasized` (14sp), `labelMedium` / `labelMediumEmphasized` (12sp), `labelSmall` / `labelSmallEmphasized` (11sp) — Buttons, tabs, chips, badges, and micro-copy.

### 6.2 Dynamic Variable-Axis Typography (High-Impact Style)

In the High-Impact Style (*Stile d'Impatto*), Google Sans Flex is controlled directly via its 6 parametric axes:

| Axis | Parameter | Range | Aesthetic Function in the Interface |
| :--- | :--- | :--- | :--- |
| `wght` | Weight | `1..1000` | Ultra-bold weights (`800–850`) for hero metrics and selected states; `480` for inactive dates. |
| `wdth` | Width | `25f..151f` | `115f` for expansive hero numbers; `108f` for scannable headings. |
| `ROND` | Roundness | `0f..100f` | `100f` shapes font stroke terminals into organic rounded pills; `0f` for crisp geometry. |
| `GRAD` | Grade | `0..100` | Adjusts optical density on dark surfaces or badges without altering text width. |
| `slnt` | Slant | `-10f..0f` | Dynamic optical slant. |
| `opsz` | Optical Size | `6..144` | Proportional contrast adjustment between micro-labels and oversized numbers. |

#### Code Blueprint: `Type.kt` & `ExpressiveType`

```kotlin
package it.spark.app.presentation.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.sp
import it.spark.app.R

@OptIn(ExperimentalTextApi::class)
fun flexFont(
    weight: Int = 400,
    width: Float = 100f,
    roundness: Float = 0f,
    grade: Int = 0,
    slant: Float = 0f
): FontFamily = FontFamily(
    Font(
        resId = R.font.google_sans_flex,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(weight),
            FontVariation.width(width),
            FontVariation.grade(grade),
            FontVariation.slant(slant),
            FontVariation.Setting("ROND", roundness)
        )
    )
)

// Precomputed top-level font families to guarantee Compose Skippability:
val FlexHeroNumericFont = flexFont(weight = 820, width = 115f, roundness = 100f)
val FlexHeadlineFont = flexFont(weight = 750, width = 108f, roundness = 80f)
val FlexAppBarTitleFont = flexFont(weight = 650, width = 104f, roundness = 65f)
val FlexSubheadingFont = flexFont(weight = 600, width = 102f, roundness = 60f)
val FlexDateSelectedFont = flexFont(weight = 850, width = 112f, roundness = 100f)
val FlexDateUnselectedFont = flexFont(weight = 480, width = 100f, roundness = 0f)
val FlexClockTimeFont = flexFont(weight = 650, width = 100f, roundness = 50f)
val FlexChipLabelFont = flexFont(weight = 650, width = 105f, roundness = 60f)
val FlexBadgeAlertFont = flexFont(weight = 800, width = 110f, roundness = 80f, grade = 50)
val FlexStatValueFont = flexFont(weight = 780, width = 112f, roundness = 90f)

object ExpressiveType {
    val heroGiant = TextStyle(fontFamily = FlexHeroNumericFont, fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = (-0.5).sp)
    val heroLarge = TextStyle(fontFamily = FlexHeroNumericFont, fontSize = 38.sp, lineHeight = 44.sp, letterSpacing = (-0.25).sp)
    val heroMedium = TextStyle(fontFamily = FlexStatValueFont, fontSize = 28.sp, lineHeight = 34.sp)
    val greetingHeadline = TextStyle(fontFamily = FlexHeadlineFont, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.2).sp)
    val appBarTitle = TextStyle(fontFamily = FlexAppBarTitleFont, fontSize = 23.sp, lineHeight = 28.sp, letterSpacing = (-0.15).sp)
    val dateStripSelected = TextStyle(fontFamily = FlexDateSelectedFont, fontSize = 20.sp, lineHeight = 24.sp)
    val dateStripUnselected = TextStyle(fontFamily = FlexDateUnselectedFont, fontSize = 17.sp, lineHeight = 22.sp)
    val clockTag = TextStyle(fontFamily = FlexClockTimeFont, fontSize = 14.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp)
    val statLabel = TextStyle(fontFamily = FlexSubheadingFont, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp)
    val badgeAlert = TextStyle(fontFamily = FlexBadgeAlertFont, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.1.sp)
}
```

---

## 7. Shape System (`Shapes` & `MaterialShapes`)

M3 Expressive relies on the deliberate contrast between rounded geometric shapes and expressive silhouettes (`MaterialShapes`):

| Abstract Token | Base Radius | Mapping in Jetpack Compose | Usage Example |
| :--- | :--- | :--- | :--- |
| **None** | `0.dp` | `RectangleShape` | Full screen, full-width expanded sheets |
| **Extra Small** | `4.dp` | `MaterialTheme.shapes.extraSmall` | Compact tooltips, dense context menus |
| **Small** | `8.dp` | `MaterialTheme.shapes.small` | Compact chips, rectangular badges |
| **Medium** | `12.dp` | `MaterialTheme.shapes.medium` | Secondary cards, internal icon boxes |
| **Large (Squircle)** | `16.dp–20.dp` | `MaterialTheme.shapes.large` / `RoundedCornerShape(20.dp)` | Medium FAB (**MANDATORY DEFAULT**), Bento Cards, Grouped Lists |
| **Extra Large** | `28.dp` | `MaterialTheme.shapes.extraLarge` | Large FAB (crucial actions), Bottom Sheets, Modal Dialogs |
| **Full / Pill** | `50%` | `CircleShape` | Compact buttons, Search Bar, Floating Pill Dock, Back Button (**NEVER** for FAB) |
| **Expressive Shapes** | Polygonal / Curved | `MaterialShapes.<Shape>.toShape()` | Profile avatars, hero badges, icon containers in empty states (e.g., `Cookie9Sided`, `Sunny`, `Clover4Leaf`) |

> **⚠️ ABSOLUTE RULE FOR THE 3 FABS (MEDIUM DEFAULT & STRICTLY NO TEXT):**
> 1. **Three official variants:** `FloatingActionButton` (`56.dp`, `16.dp` radius, `24.dp` icon), `MediumFloatingActionButton` (`68.dp`, `20.dp` radius, `30.dp` icon) [**ABSOLUTE DEFAULT**], `LargeFloatingActionButton` (`96.dp`, `28.dp` radius, `36.dp` icon [for crucial actions only]).
> 2. **STRICTLY NO TEXT:** It is strictly forbidden to embed text labels inside a FAB (never use `ExtendedFloatingActionButton` with text). Only a centered icon is permitted.
> 3. **Anti-Pill:** Radius must maintain proportional squircle dimensions. **NEVER** apply `CircleShape` at 50% to FABs.
> 4. **Elevation exception:** FABs keep the default M3 elevation of the component. The no-shadow rule above applies to cards and containers, not to FABs.
> 5. **Secondary Navigation Tab Simple-Add Rule:** On any bottom-navigation tab other than the first tab, if the FAB simply adds a single item (rather than acting as an expandable `FloatingActionButtonMenu`), do **not** render a floating FAB—place it as an `Icons.Rounded.Add` (`+`) button inside `SparkTopAppBar`'s trailing `SparkTopBarActionGroup`, strictly in the **rightmost (last)** position. Keep a floating FAB on the first tab, or on secondary tabs when a `FloatingActionButtonMenu` is needed.

---

## 8. Spacing and Structural Grid

* **Base Module:** `8.dp` grid system (with `4.dp` increments for micro-elements).
* **Horizontal Screen Padding:** `16.dp` on smartphones (Compact), scalable to `24.dp` on tablets/foldables (Medium / Expanded).
* **Component Gap:** `8.dp–10.dp` between cards within the same Bento grid; `16.dp–24.dp` between distinct semantic sections.
* **Minimum Touch Target:** Every clickable element must guarantee a minimum interactive bounding box of `48.dp x 48.dp` (`Modifier.minimumInteractiveComponentSize()`).

---

## 9. Bottom Navigation Patterns: Classic Standard vs. High-Impact

The bottom navigation bar varies based on the aesthetic archetype selected during the Discovery Interview:

### 9.1 Classic Style: Standard Navigation Bar

When the application adopts the Classic Style (3 to 5 destinations):
1. **Dynamic Icon State (Outlined vs. Filled):**
   * Destination **NOT selected**: Open-stroke icon (`Outlined`, e.g., `Icons.Outlined.Home`). No tonal indicator.
   * Destination **SELECTED**: Solid icon (`Filled`, e.g., `Icons.Filled.Home`), enclosed within the pill indicator (`secondaryContainer`).
2. **Typography:** Label rendered using `MaterialTheme.typography.labelMediumEmphasized` when selected and `labelMedium` when unselected. Inactive text color: `onSurfaceVariant`; active text color: `onSurface`.
3. **Container Color (Refined Dynamic Contrast):**
   * The navigation bar container uses `MaterialTheme.colorScheme.surfaceContainerLow` (or dynamically `if (isSystemInDarkTheme()) surfaceContainerLow else surfaceContainerLowest`).
   * This establishes a cleaner tonal hierarchy: darker in Dark Mode and lighter in Light Mode compared to standard `surfaceContainer`.

### 9.2 High-Impact Style: Floating Pill Dock Navigation Bar (Maximum 4 Elements - No Fallback)

In the High-Impact Style, the navigation bar adopts the Floating Pill Dock structure (`ExpressiveImpactNavigationBar`):
1. **Floating Pill Dock:** Capsule container (`shape = CircleShape`), tonal background `surfaceContainer` (without artificial drop shadows), horizontally centered at the bottom with breathing room (`padding(bottom = 16.dp, horizontal = 16.dp)`).
2. **Dynamic Icon on Click (Animated Entry Only on Selected Tab):**
   * Tab **NOT Selected**: Displays **STRICTLY TEXT ONLY** for the section (no icon visible!). Color: `onSurfaceVariant`.
   * Tab **SELECTED**: Enclosed within an active pill (`surfaceContainerHighest` or `secondaryContainer`). The section icon **APPEARS ONLY WHEN CLICKED**, positioned to the left of the text label.
3. **Native M3 Expressive Animations (MotionScheme Physics):**
   * Icon appearance/disappearance and pill resizing use native `MaterialTheme.motionScheme` tokens (`fastSpatialSpec()` for spatial expansion/resizing and `fastEffectsSpec()` for color/alpha transitions).
4. **Expressive Navigation Bar Disappearance / Reappearance Animation (Slide Down + Fade Out with Motion-Physics Spring):**
   * When the `ExpressiveImpactNavigationBar` (or the navigation bar in general) hides—for instance when entering secondary/detail screens, full-screen views, or when scrolling down (`adaptive` skill Step 2.1)—and reappears, it **MUST** animate using `AnimatedVisibility` with a downward vertical slide (`slideOutVertically` / `slideInVertically`) paired with `fadeOut` / `fadeIn` driven by bouncy/spring **M3 Expressive Motion-Physics**:
     - **Disappearance (`exit`):** `slideOutVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(), targetOffsetY = { fullHeight -> fullHeight }) + fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec())`
     - **Reappearance (`enter`):** `slideInVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(), initialOffsetY = { fullHeight -> fullHeight }) + fadeIn(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec())`
     - Here, `MaterialTheme.motionScheme.defaultSpatialSpec()` (or `spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)` / `dampingRatio = 0.7f, stiffness = 380f`) provides the signature bouncy motion-physics spring feel on vertical translation, while `fastEffectsSpec()` handles the non-bouncing opacity fade.
5. **Strict Limit of Maximum 4 Elements (ABSOLUTE PROHIBITION OF FALLBACK):**
   * Supports a strict maximum of 4 elements (`require(items.size in 2..4)`).
   * **NO FALLBACK:** Falling back to the standard 5-element bar is strictly prohibited. The application's information architecture MUST be condensed upfront into at most 4 core destinations.
6. **Floating Overlay Rule (Zero Gradient, Zero Hard Boxes & Edge-to-Edge):**
   * The floating dock container sits directly over the content without a background gradient overlay, extending through the navigation bar insets (`.navigationBarsPadding()`).
   * **Critical Overlay Rule:** `NavDisplay` MUST use `Modifier.fillMaxSize()` WITHOUT `Modifier.padding(bottom = innerPadding.calculateBottomPadding())` so child screens draw edge-to-edge behind the floating dock. Never clip `NavDisplay` at the top of the dock, which would create an artificial solid opaque rectangular box.
7. **Section-to-Section Transition (M3 Expressive Spring Fade-Through + Subtle Scale):**
   * Switching between top-level navigation bar sections in `NavDisplay` uses an asymmetric **M3 Expressive spring fade-through with subtle scale** (`fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) + scaleIn(0.96f, MaterialTheme.motionScheme.defaultSpatialSpec())` togetherWith `fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())`, with `targetContentZIndex = 1f` and `SizeTransform(clip = false)`), applied consistently across `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec` via ancestor-based `isTopLevelTabSwitch` (handled automatically by `rememberSparkNavTransitions`). This eliminates mid-fade background bleed-through and prevents nested-tab or back-swipe slide glitches.

### 9.3 Fixed Expressive Bottom Action Button (Single Primary Action on Secondary Screens)

When a secondary or detail screen has strictly ONE primary user action (e.g., "Start cooking!", "Start workout", "Confirm Order", "Export Report"):
1. **Singular Focus (No Multiple FABs):** Do not place mini-FAB stacks or multiple conflicting buttons. Anchor a prominent, full-width Expressive button at the bottom of the screen (`Alignment.BottomCenter`).
2. **Soft Progressive Gradient Protection Mask:**
   * Exactly like the floating navigation bar, wrap the button inside a full-width `Box` with `Brush.verticalGradient(0.00f to Transparent, 0.20f to surface(0.08f), 0.40f to surface(0.25f), 0.60f to surface(0.52f), 0.80f to surface(0.82f), 1.00f to surface(0.98f))`.
   * Extends through system bars via `.navigationBarsPadding()` with comfortable padding (`start = 24.dp, end = 24.dp, top = 28.dp, bottom = 16.dp`).
3. **Button Specifications:**
   * Fixed height of `56.dp` and `fillMaxWidth()`.
   * Rounded squircle shape (`RoundedCornerShape(16.dp)` or `CircleShape`).
   * Semantic colors: `containerColor = MaterialTheme.colorScheme.primary`, `contentColor = MaterialTheme.colorScheme.onPrimary`, with zero artificial shadow (`defaultElevation = 0.dp`).
   * Leading action icon (`24.dp`, e.g., `Icons.Rounded.PlayArrow`) paired with bold text in `MaterialTheme.typography.titleMedium`.
4. **Scroll Inset Allocation:** Screens containing this button must apply bottom content padding to their `LazyColumn` (e.g., `contentPadding = PaddingValues(bottom = 96.dp + innerPadding.calculateBottomPadding())`) so content is never trapped behind the button.

---

## 10. Dynamic Dashboards & Expressive Layouts

Primary dashboards must adhere to the following dynamic conventions:
1. **Dynamic Expressive Header:**
   * Contextual greeting (`ContextualGreetingHeader`) in `ExpressiveType.greetingHeadline` or `MaterialTheme.typography.headlineMediumEmphasized`.
   * User profile avatar or Settings icon positioned inside `SparkTopAppBar`'s trailing connected button group (`SparkTopBarActionGroup`).
2. **2x2 Bento Grid for Quick Actions ("Your Tools"):**
   * A 2x2 grid composed of 4 compact cards (`surfaceContainer` or `surfaceContainerHigh`) with squircle corners at `16.dp–20.dp`.
   * Each card contains an easily recognizable Material vector icon and a readable label in `titleSmallEmphasized` or `labelLargeEmphasized`.
3. **Structured Section Separation:**
   * Clean tonal transition based on surface containers (`surfaceContainer` / `surfaceContainerLow`) or an `HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)`.
   * **ABSOLUTE BAN ON CUSTOM WAVE SEPARATORS (Zero Canvas/Bezier):** Never draw custom wavy dividers with `Canvas` to partition sections; the only approved waves are those intrinsic to the official `LinearWavyProgressIndicator` and `CircularWavyProgressIndicator` components.

---

## 11. Mandatory Settings Screen (System Invariant)

Every application **MUST ALWAYS** include a dedicated, accessible Settings Screen using **Medium Flexible** (`SparkSecondaryTopAppBar` / `MediumFlexibleTopAppBar`) with `CircularBackButton` and `TopAppBarDefaults.exitUntilCollapsedScrollBehavior()`:
* **Primary Entry Point:** Profile avatar or Settings button inside `SparkTopAppBar`'s trailing `SparkTopBarActionGroup` (`Icons.Outlined.AccountCircle` or `Icons.Outlined.Settings`).
* **Minimum Required Sections:**
  1. **Data & Demo Management:** Options to reset/reload demo data (seed) and export system configuration.
  2. **Notifications & Automations:** Switches controlling status alerts, push notifications, and automation triggers.
  3. **Info & Version:** App version, build number, and Material 3 Expressive compliance note.
  4. **Application Built with Spark! / Realizzata con Spark! (Binding Final Section - ALWAYS Rule):**
     * Every Settings screen must ALWAYS conclude with a grouped card dedicated to Spark (`GroupedListCard`).
     * **Section Title:** Strictly localized (`"Realizzata con Spark!"` in Italian, `"Built with Spark!"` in English via `stringResource`).
     * **Mandatory Interactive Entries (launched via `Intent.ACTION_VIEW`):**
       1. **Project GitHub:** Link to `https://github.com/leonardo-mais/Spark` (with code/GitHub icon).
       2. **Andrea Sorge:** Subtitle `"Architettura e build"` / `"Architecture & build"`, link to `https://github.com/Sorgandri03`.
       3. **Leonardo Maistrello:** Subtitle `"UI e UX"`, link to `https://github.com/leonardo-mais`.

---

## 12. Grouped Lists Pattern (Unified Block Container Cards)

Lists of correlated items (settings, transactions, devices, passes) must adopt the Block Container Card pattern (`GroupedListCard`, Section 21.7):
1. **Unified Container Card:**
   * A single `Surface` or `Card` for each thematic group: `shape = RoundedCornerShape(20.dp)`, background `MaterialTheme.colorScheme.surfaceContainerLow` or `surfaceContainer`.
   * Section title placed outside at the top-left in `MaterialTheme.typography.titleSmallEmphasized` (`primary` or `onSurfaceVariant` color).
2. **Internal Separators:**
   * Insert an `HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)` between consecutive items within the card. No external row margins.
3. **Variant with Icons:**
   * Icon on the left housed in a squircle box (`RoundedCornerShape(12.dp)` or `CircleShape`, `40.dp`) with semantic tonal fill (`primaryContainer`, `secondaryContainer`, `surfaceContainerHighest`).
   * Text hierarchy: Main title in `titleMedium` / `bodyLargeEmphasized` + subtitle in `bodySmall` (`onSurfaceVariant`).
   * Trailing element: numeric value, `Switch`, `Checkbox`, or chevron icon.
4. **Text-Only Variant:**
   * Streamlined rows with `16.dp` horizontal padding and `14.dp` vertical padding, clear typography, and surface-wide click ripple.

---

## 13. Second-Level & Settings Default (`MediumFlexibleTopAppBar`) & Circular Back Button

### 13.1 Medium Flexible Default & Scrolling Color Transition

App bars (`SparkTopAppBar`, `SparkSecondaryTopAppBar` / `MediumFlexibleTopAppBar`, `TopAppBar`, `LargeFlexibleTopAppBar`, `LargeTopAppBar`):
1. **Mandatory Default for Second-Level Screens & Settings:** All second-level screens (detail, sub-screens) and the Settings screen (`SettingsScreen`) **MUST** use **Medium Flexible** (`SparkSecondaryTopAppBar` backed by `androidx.compose.material3.MediumFlexibleTopAppBar`) instead of Small `TopAppBar` or `LargeTopAppBar`. It expands to `112.dp` (`136.dp` with subtitle) and collapses smoothly to `64.dp`, rendering `title` with `fontFamily = FlexAppBarTitleFont` (without hardcoded `fontSize` so native expanded-to-collapsed font scaling is preserved).
2. **At Top of Page (`Scroll = 0`):** Same color as the screen baseline background (`containerColor = MaterialTheme.colorScheme.surface`), appearing flush with the layout.
3. **During Scrolling (`On Scroll`):** Smooth tonal transition to `MaterialTheme.colorScheme.surfaceContainer` (or `surfaceContainerHigh`).
4. **Mandatory Wiring:** With top-level `SparkTopAppBar`, pass `isScrolled = isScrolled` (`remember { derivedStateOf { listState.canScrollBackward } }`). With `SparkSecondaryTopAppBar` (`MediumFlexibleTopAppBar`) on second-level screens and Settings, provide `scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()` and bind `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` to the screen's `Scaffold`.

### 13.2 Mandatory Circular Back Button

On secondary or detail screens, the back navigation button **MUST ALWAYS AND WITHOUT EXCEPTION** be enclosed within a circular `surfaceContainerHigh` container (`CircularBackButton`, `40.dp`).

```kotlin
IconButton(
    onClick = onNavigateBack,
    modifier = Modifier
        .padding(start = 8.dp)
        .size(40.dp),
    colors = IconButtonDefaults.filledIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    )
) {
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = stringResource(R.string.back)
    )
}
```

---

## 14. Default Spark! Top App Bar (`SparkTopAppBar`) & Mandatory Full-Screen SearchView

`SparkTopAppBar` (Section 21.8) is the **mandatory default Top App Bar** for Spark! applications, providing a unified layout across both search-enabled and non-search screens:

* **Three-Slot Structure (`72.dp` height, full width):**
  * **Leading (Optional Menu Outside Search Bar):** A standalone `Icons.Rounded.Menu` `IconButton` (`48.dp`, `onSurface`, outside the search pill) rendered **ONLY** when the app or screen actually provides a navigation drawer/menu (`onMenuClick != null`). **STRICT PROHIBITION:** Never add or fabricate a menu button if the screen has no drawer/menu. (Second-level screens and Settings use `SparkSecondaryTopAppBar` with `CircularBackButton`).
  * **Center — Search Mode (when search is available):** A full pill (`CircleShape`, fixed height `56.dp`) with container color `MaterialTheme.colorScheme.surfaceContainerHigh` and clean text-only placeholder (`bodyLarge`, `onSurfaceVariant`, no icon inside the pill).
    * **Mandatory Contextual Localized Placeholder (EN + IT):** The placeholder MUST always state `"Search <domain items>"` in English (`res/values/strings.xml`, e.g., `"Search recipes"`, `"Search notes"`) and `"Cerca <elementi>"` in Italian (`res/values-it/strings.xml`, e.g., `"Cerca ricette"`, `"Cerca note"`). Never use a generic `"Search..."` / `"Cerca..."`.
  * **Center — Title Fallback Mode (only for top-level screens when the entire app has no search):** Replace the search pill with the app name (root/home) or screen name rendered in restrained expressive typography (`ExpressiveType.appBarTitle`, `FlexAppBarTitleFont` `wght = 650, wdth = 104f, ROND = 65f`, `23.sp`, without extra `FontWeight.Bold`), with an optional subtle `subtitle` (`labelSmall`, `primary`). Second-level screens and Settings use `SparkSecondaryTopAppBar` (`MediumFlexibleTopAppBar`).
  * **Trailing — Connected Action Button Group (`SparkTopBarActionGroup`):** Up to `3` right-aligned tonal `48.dp × 48.dp` icon buttons (`surfaceContainerHigh` / `onSurface`, or `secondaryContainer` / `onSecondaryContainer` when `isActive = true`) separated by `2.dp` spacing. When `actions.size == 1`, the button renders as a `48.dp` circle; when `actions.size >= 2`, outer ends use `24.dp` radius and inner corners use `8.dp` (morphing smoothly via `MaterialTheme.motionScheme.fastSpatialSpec()` on press or active state).
    * **Rightmost `+` Add Action on Secondary Tabs:** On screens other than the first tab of the bottom navigation bar, if the primary add action simply adds a single item (rather than expanding a `FloatingActionButtonMenu`), move it out of a floating FAB into `SparkTopBarActionGroup` as `Icons.Rounded.Add`, strictly in the **rightmost (last)** slot of `actions`. Keep a floating FAB on the first tab or when an expandable `FloatingActionButtonMenu` is required.
* **Strict Top-Bar Placement & App-Wide Persistence:**
  * **Absolute Ban on Inline Search Bars:** Search MUST ALWAYS reside exclusively in the center slot of `SparkTopAppBar`. Placing an inline search field or pill inside the scrollable screen body (such as below a page title, below Bento KPI cards, or inside a `LazyColumn`) is strictly forbidden.
  * **Persistent Promotion Across All Top-Level Screens:** If search is needed anywhere in the application—even if it originally belongs to a secondary tab or sub-section (e.g., an Inventory or Catalog tab)—promote it to a **persistent app-wide search bar** inside `SparkTopAppBar` across **every top-level screen** of the app (sharing hoisted search state and `AppSearchView`, while each screen still owns its own `Scaffold` per Section 18). Any section heading or `ContextualGreetingHeader` renders in the content body below `SparkTopAppBar`.
* **Mandatory Full-Screen SearchView Expansion (`AppSearchView`):**
  * Tapping the search pill must expand a full-screen modal search view featuring: automatic keyboard focus on open (`FocusRequester.requestFocus()` + `keyboardController.show()` without requiring a second tap), top-left circular back button, active text field with Clear button (`Icons.Rounded.Close`), `HorizontalDivider`, recent search history (`Icons.Rounded.History`), live filtered results grouped in cards, automatic handling of the system back gesture (`NavigationBackHandler` or `BackHandler`), and standard M3 Expressive effects transition (`MaterialTheme.motionScheme.fastEffectsSpec()`).
* **Inviolable Height Rule:** Never compress a `TopAppBar`. Respect standard M3 height metrics (`72.dp` for `SparkTopAppBar` with internal `56.dp` pill, `112.dp` expanded / `136.dp` with subtitle collapsing to `64.dp` for `MediumFlexibleTopAppBar` / `SparkSecondaryTopAppBar`, `64.dp` for standard `TopAppBar`, `152.dp` only for explicit `LargeTopAppBar`).

---

## 15. M3 Expressive Motion Physics (`MotionScheme`), Official Android Skill Animations & Micro-Interactions

In Material 3 Expressive, **every screen transition and UI animation MUST use physical springs from `MaterialTheme.motionScheme` (`MotionScheme.expressive()`)**—time-based `tween(...)`, `keyframes(...)`, and hardcoded manual `spring(...)` parameters are strictly forbidden. Every one of the 6 `MotionScheme.expressive()` tokens is a native `SpringSpec`:

1. **Spatial Springs (Movement, Expansion, Resizing, Morphing, Scale, Bar Sliding):**
   * `MaterialTheme.motionScheme.fastSpatialSpec()` (`dampingRatio = 0.6f, stiffness = 800f`) — smaller elements (navigation pills, pill horizontal padding, switches, buttons, FAB press scale, icons).
   * `MaterialTheme.motionScheme.defaultSpatialSpec()` (`dampingRatio = 0.8f, stiffness = 380f`) — screen slides, subtle tab-switch scale, container movements, layout shifts, card transitions, and navigation bar show/hide animations.
   * `MaterialTheme.motionScheme.slowSpatialSpec()` (`dampingRatio = 0.8f, stiffness = 200f`) — full-screen shared bounds or hero expansions.
   * **Prohibition of sluggish springs:** Never use `stiffness < 200f` or hardcoded `spring(...)` literals.
2. **Effects Springs (Color, Alpha, Fades):**
   * `MaterialTheme.motionScheme.fastEffectsSpec()` (`dampingRatio = 1.0f, stiffness = 3800f`), `defaultEffectsSpec()` (`dampingRatio = 1.0f, stiffness = 1600f`), and `slowEffectsSpec()` (`dampingRatio = 1.0f, stiffness = 800f`) — critically damped springs (`dampingRatio = 1.0f`, strictly zero overshoot) for color, alpha, and fade transitions. Never use `tween(...)` for fades or color animations.
3. **Expressive Navigation Bar Disappearance & Reappearance (Downward Slide + Fade Out with Motion-Physics):**
   * Whenever the `ExpressiveImpactNavigationBar` (or bottom navigation bar) is hidden or shown, it **MUST** animate downward (`slideOutVertically` towards `targetOffsetY = { it }`) combined with `fadeOut`, using `MaterialTheme.motionScheme.defaultSpatialSpec()` and `fastEffectsSpec()`:
     ```kotlin
     AnimatedVisibility(
         visible = isNavBarVisible,
         enter = slideInVertically(
             animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
             initialOffsetY = { fullHeight -> fullHeight }
         ) + fadeIn(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()),
         exit = slideOutVertically(
             animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
             targetOffsetY = { fullHeight -> fullHeight }
         ) + fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec())
     ) { ... }
     ```
4. **Mandatory Screen & Navigation Bar Transition Rules (Zero Glitches):**
   * **Every Screen Animated via `rememberSparkNavTransitions(topLevelRoutes)`:** Every `NavDisplay` MUST wire `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec` (plus `modalMetadata` for vertical modal screens) driven by `MaterialTheme.motionScheme` springs. Never leave `NavDisplay` with unconfigured defaults or partial specs.
   * **Ancestor-Based Tab-Switch Detection (`isTopLevelTabSwitch`):** Never check only `entries.lastOrNull() in topLevelRoutes` (which breaks when a tab holds nested detail screens) and never omit `predictivePopTransitionSpec` (which breaks "exit through home" back swipes from secondary tabs). `isTopLevelTabSwitch` inspects the last top-level ancestor in `initialState` and `targetState` across all 3 specs (`transitionSpec`, `popTransitionSpec`, `predictivePopTransitionSpec`).
   * **Explicit Z-Index & Unclipped Bounds:** Always set `SizeTransform(clip = false)` so spring overshoot is never clipped, `targetContentZIndex = 1f` on forward push and tab switches, and `targetContentZIndex = -1f` on backward pop/predictive pop so the departing screen slides cleanly over the revealing parent.
   * **Smooth Pill Padding & Double-Tap Guard:** In `ExpressiveImpactNavigationBar`, animate horizontal pill padding with `animateDpAsState(..., fastSpatialSpec<Dp>())` alongside `expandHorizontally(expandFrom = Alignment.Start)` so the pill never snaps on frame 1; guard push callbacks (`if (backStack.lastOrNull() != route) ...`) to prevent duplicate screen pushes.
   * **Predictive Back Gesture Animations (`navigation-event/SKILL.md`):** Rely on `rememberSparkNavTransitions` / `predictivePopTransitionSpec` for destinations, and `NavigationBackHandler` + `rememberNavigationEventState` for custom overlay predictive back animations.
   * **Performance Phase Deferral (`jetpack-compose-performance/references/animation.md`):**
     - Defer animated alpha, scale, and rotation reads to the Draw phase via `Modifier.graphicsLayer { alpha = animatedAlpha; scaleX = ... }`.
     - Defer animated pixel offsets to the Layout phase via `Modifier.offset { IntOffset(x = animatedOffsetPx, y = 0) }` and size transitions via `Modifier.layout` or `Modifier.animateBounds(lookaheadScope)`.
     - Pass lambda providers (`() -> Float`, `() -> IntOffset`) to custom animated composables instead of raw state values, and gate `Modifier.sharedBounds` / `Modifier.sharedElement` in lazy lists behind `Modifier.onVisibilityChanged`.
5. **State Layers:**
   * Hover (`8%`), Focus (`10%` + outline ring), Press/Ripple (`10%`), Drag (tonal level increment from `surfaceContainer` to `surfaceContainerHigh`).

---

## 16. Application Icon from Material Symbols (Adaptive Scaling & Tinted Icons)

Every application must feature an official adaptive launcher icon derived from the Material Symbols Rounded catalog with active Fill (`FILL = 1`), mathematically scaled to prevent mask clipping and fully equipped for Android 13+ Themed / Tinted Icons:

1. **Geometric Canvas & Safe-Zone Dimensions:**
   * **Adaptive Canvas:** Full dimensions are strictly `108dp x 108dp` (`viewportWidth="108"`, `viewportHeight="108"`).
   * **Safe Area:** Android launchers apply circular, squircle, or rounded-square masks that clip the outer `18dp` on all sides. The safe-zone diameter is `66dp`.
   * Symbol Glyphs must be scaled to an inner optical bounding box of **`48dp` to `54dp`** centered exactly at `(54dp, 54dp)`. Never exceed `56dp` to prevent edges from being clipped by circular masks.
2. **Precise Scaling & Centering Math for Material Symbols:**
   * Wrap the `<path>` inside a `<group>` with explicit scaling and centering translations:
   * **For `24x24` Viewport (standard Google Material Symbols XML):**
     - Target `48dp` glyph: `scaleX="2.0" scaleY="2.0" translateX="30" translateY="30"`.
     - Target `54dp` glyph: `scaleX="2.25" scaleY="2.25" translateX="27" translateY="27"`.
     - Formula: $\text{translation} = \frac{108 - (24 \times \text{scale})}{2}$.
   * **For `960x960` Viewport (SVG / Font-derived glyphs from Material Symbols):**
     - Target `48dp` glyph: `scaleX="0.050" scaleY="0.050" translateX="30" translateY="30"`.
     - Target `54dp` glyph: `scaleX="0.05625" scaleY="0.05625" translateX="27" translateY="27"`.
     - Formula: $\text{translation} = \frac{108 - (960 \times \text{scale})}{2}$.
3. **Themed / Tinted App Icons Support (Android 13+ / API 33+):**
   * Mandatory `<monochrome>` layer: Both `res/mipmap-anydpi-v26/ic_launcher.xml` and `res/mipmap-anydpi-v26/ic_launcher_round.xml` MUST declare the `<monochrome>` tag referencing the foreground drawable:
     ```xml
     <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
         <background android:drawable="@drawable/ic_launcher_background" />
         <foreground android:drawable="@drawable/ic_launcher_foreground" />
         <monochrome android:drawable="@drawable/ic_launcher_foreground" />
     </adaptive-icon>
     ```
   * The vector glyph must use a single solid fill (`fillColor="@color/ic_launcher_foreground_color"`) without complex multi-colored layers so Android can dynamically tint it seamlessly.
4. **Color Tokens:**
   * Background (`ic_launcher_background.xml`): Solid M3 semantic tone (e.g., `primaryContainer` or brand primary surface).
   * Foreground (`ic_launcher_foreground.xml`): Vector glyph tinted with semantic `onPrimaryContainer` or `primary`.
5. **Manifest Wiring:**
   * Configure both `android:icon="@mipmap/ic_launcher"` and `android:roundIcon="@mipmap/ic_launcher_round"` in `AndroidManifest.xml`.

---

## 17. Pre-Delivery Verification Checklist for the Agent

1. **Exact API Names:** Did you use `LinearWavyProgressIndicator`, `CircularWavyProgressIndicator`, `SplitButtonLayout`, and `MediumFloatingActionButton` without inverted naming?
2. **Zero Hardcoded Colors, Strings, or Container Alpha:** Did you use only `MaterialTheme.colorScheme.<role>` (without `.copy(alpha = ...)` on containers) and `stringResource(R.string.*)` (EN + IT)?
3. **Zero Emoji Policy:** Did you ensure complete absence of emoji characters across Compose code and `strings.xml`, using Material vector icons exclusively?
4. **3-FAB System Rule & Secondary-Tab Add:** Did you use `MediumFloatingActionButton` (`68dp`, `20.dp` squircle, `30.dp` icon) as the default without text, and on secondary navigation bar tabs (other than the first tab) move simple single-item add actions (not `FloatingActionButtonMenu`) to the **rightmost** `+` button in `SparkTopBarActionGroup`?
5. **Archetype Navigation Bar & Disappearance Animation:** Classic Style $\rightarrow$ `NavigationBar` (3–5 tabs, `surfaceContainerLow` container). High-Impact Style $\rightarrow$ `ExpressiveImpactNavigationBar` (max 4 tabs, no fallback, animated icon + `animateDpAsState` pill padding on click using `fastSpatialSpec()`, no background gradient, M3 Expressive Spring Fade-Through + Subtle Scale on tab switches via `rememberSparkNavTransitions`, and downward slide via `slideOutVertically { it } + fadeOut` with `MaterialTheme.motionScheme.defaultSpatialSpec()`).
6. **Single-Action Secondary Screens:** If a secondary or detail page has a single primary action (e.g., "Start cooking!"), did you implement `ExpressivePrimaryActionButton` with the soft vertical gradient overlay mask?
7. **Edge-to-Edge & System Bars (Zero Black Boxes):** Did you set `window.isNavigationBarContrastEnforced = false` in `MainActivity` for SDK 29+ and wrap the root in `Surface(color = MaterialTheme.colorScheme.surface)`?
8. **Typography:** Did you verify local Google Sans Flex (`res/font/google_sans_flex.ttf`), all 30 M3 styles (`*Emphasized`), and `ExpressiveType` for the High-Impact Style?
9. **Dashboard & Lists:** Did you include a contextual Header, Bento Grid, `GroupedListCard` with `HorizontalDivider(color = outlineVariant)`, and zero custom `Canvas` waves?
10. **Default `SparkTopAppBar` & `SparkSecondaryTopAppBar` (`MediumFlexibleTopAppBar`):** Did you use `SparkTopAppBar` with `SparkTopBarActionGroup` (`48.dp` connected buttons, keeping any secondary-tab simple `+` add action strictly rightmost) on top-level screens, and `SparkSecondaryTopAppBar` (`MediumFlexibleTopAppBar` with `exitUntilCollapsedScrollBehavior()`, `nestedScroll`, and `CircularBackButton` in `surfaceContainerHigh`) as the default on all second-level screens and Settings?
11. **Search Bar Placement, App-Wide Persistence & SearchView:** Are there zero inline search bars inside screen bodies (`LazyColumn`, under titles, or below Bento KPI cards), does search always live in `SparkTopAppBar` (`56.dp` `surfaceContainerHigh` pill with contextual EN+IT placeholder opening `AppSearchView`), and—when any tab/screen uses search—is `SparkTopAppBar` Search mode persistent across all top-level screens?
12. **Settings & Spark! Section:** Is the Settings screen present with `SparkSecondaryTopAppBar` (`MediumFlexibleTopAppBar`) and the mandatory closing card `"Realizzata con Spark!"` / `"Built with Spark!"` with the 3 GitHub links?
13. **Multi-Level Scaffold & Navigation 3:** Does the root `Scaffold` contain only the bottom bar/snackbar (with `contentWindowInsets = WindowInsets(0.dp)`), with `NavDisplay` taking `Modifier.fillMaxSize()` behind the floating bar (without `Modifier.padding(bottom = ...)`), while each destination screen manages its own `Scaffold` and uses `contentPadding` for scrollable lists?
14. **Adaptive & Tinted Icon:** Is the Material Symbol glyph correctly scaled (`48dp–54dp` inside `108dp` canvas) and does `<adaptive-icon>` declare `<monochrome android:drawable="@drawable/ic_launcher_foreground" />`?
15. **Mandatory M3 Expressive Spring Animations & Predictive Back:** Did you eliminate all `tween(...)` and hardcoded `spring(...)` calls, wire `rememberSparkNavTransitions(topLevelRoutes)` across ALL `NavDisplay` specs (`transitionSpec`, `popTransitionSpec`, `predictivePopTransitionSpec`, plus `modalMetadata` for vertical modals) using ancestor-based `isTopLevelTabSwitch`, set `android:enableOnBackInvokedCallback="true"` in `AndroidManifest.xml`, and defer per-frame animation reads to `Modifier.graphicsLayer` / `Modifier.offset`?

---

## 18. Multi-Level Scaffold Architecture & WindowInsets Handling (Zero Black Boxes & Zero Opaque Rectangles)

To eliminate black boxes around system bars, floating bars, disappearing components, or layout jumps during transitions:

1. **Streamlined Root Scaffold & Overlay Architecture:**
   * Houses **ONLY** the bottom navigation bar (`NavigationBar` or `ExpressiveImpactNavigationBar`) and the `SnackbarHost`.
   * Set `contentWindowInsets = WindowInsets(0.dp)` when delegating insets to child screens. **NEVER** place a `TopAppBar` in the root `Scaffold`.
   * **CRITICAL OVERLAY RULE FOR FLOATING DOCKS:** When using `ExpressiveImpactNavigationBar` or floating bottom bars, `NavDisplay` **MUST** take `Modifier.fillMaxSize()` **WITHOUT** applying `Modifier.padding(bottom = innerPadding.calculateBottomPadding())`. Applying bottom padding to `NavDisplay` hard-clips the screen above the bar, leaving an empty opaque rectangular area at the bottom.
   * Inset breathing room is delegated strictly to child screens by passing bottom padding into `contentPadding` on `LazyColumn` (e.g. `contentPadding = PaddingValues(bottom = 16.dp + innerPadding.calculateBottomPadding())`).
2. **Dedicated Scaffold per Child Screen:**
   * Each screen destination (`HomeScreen`, `DetailScreen`, `SettingsScreen`) maintains its own `Scaffold` (`SparkTopAppBar` on top-level screens, `SparkSecondaryTopAppBar` / `MediumFlexibleTopAppBar` on second-level screens and Settings), consuming its `innerPadding` exactly once.
   * Scrollable lists (`LazyColumn`, `LazyRow`): **NEVER** apply `Modifier.padding(innerPadding)` to the list container (which clips the container above bars and creates hard rectangular cuts). **ALWAYS** apply insets via `contentPadding = PaddingValues(top = innerPadding.calculateTopPadding() + 16.dp, bottom = innerPadding.calculateBottomPadding() + 16.dp, ...)` and consume insets with `Modifier.consumeWindowInsets(innerPadding)`.
3. **Edge-to-Edge & Navigation Bar Contrast Elimination:**
   * `enableEdgeToEdge()` must always be active in `MainActivity.onCreate()`.
   * **MANDATORY:** Set `window.isNavigationBarContrastEnforced = false` in `MainActivity.onCreate()` for SDK 29+. This eliminates the dark/black protective translucent scrim that Android automatically applies over the navigation bar in edge-to-edge mode.
4. **Baseline Surface Protection (Zero Black Window Leaks):**
   * Always wrap the root `setContent` composable in `Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface)`.
   * Set `android:windowBackground` to `@android:color/transparent` in `themes.xml`.

---

## 19. Jetpack Navigation 3 Integration & Fluid Official Android Transitions

Every application adopts **Jetpack Navigation 3** (`.agents/skills/navigation-3`):

1. **Type-Safe Routes (`NavKey`):** All routes are `@Serializable data object` or `@Serializable data class` implementations of `NavKey`.
2. **`NavDisplay` and `entryProvider` DSL:** Map each `NavKey` to its Composable via `entryProvider { entry<RouteKey> { ... } }`, maintaining multiple back stacks (`rememberNavigationState` / `rememberNavBackStack`) for top-level navigation tabs so state survives configuration changes and process death.
3. **Mandatory M3 Expressive Spring Screen Transitions (`rememberSparkNavTransitions`):**
   * **Every Screen & Every Spec Animated:** Every `NavDisplay` MUST use `rememberSparkNavTransitions(topLevelRoutes)` (Section 15 & `SparkNavTransitions.kt`), driven exclusively by `MaterialTheme.motionScheme` springs (zero `tween(...)`, zero hardcoded `spring(...)`):
     ```kotlin
     val topLevelRoutes = remember { TOP_LEVEL_ROUTES.keys }
     val navTransitions = rememberSparkNavTransitions(topLevelRoutes = topLevelRoutes)

     NavDisplay(
         entries = navigationState.toDecoratedEntries(entryProvider),
         onBack = { navigator.goBack() },
         transitionSpec = navTransitions.transitionSpec,
         popTransitionSpec = navTransitions.popTransitionSpec,
         predictivePopTransitionSpec = navTransitions.predictivePopTransitionSpec,
         entryProvider = entryProvider {
             // For full-screen vertical modal destinations:
             // entry<ModalRoute>(metadata = navTransitions.modalMetadata) { ... }
         }
     )
     ```
   * **How `SparkNavTransitions` prevents navigation-bar & screen transition glitches:**
     - **Tab switches (all 3 specs including `predictivePopTransitionSpec`):** Uses ancestor-based `isTopLevelTabSwitch` across `initialState` and `targetState` (correctly handling nested tab back stacks and "exit through home" back swipes) with M3 Expressive Spring Fade-Through + Subtle Scale (`0.96f -> 1f`, `targetContentZIndex = 1f`, `SizeTransform(clip = false)`).
     - **Hierarchical forward & back/predictive pop:** Horizontal slide + fade with `SizeTransform(clip = false)`, `targetContentZIndex = 1f` on forward push, and `targetContentZIndex = -1f` on pop/predictive-pop.
     - **Per-destination vertical modal overrides (`modalMetadata`):** Built with `NavDisplay.transitionSpec { ... } + NavDisplay.popTransitionSpec { ... } + NavDisplay.predictivePopTransitionSpec { _ -> ... }` using `defaultSpatialSpec()` and `defaultEffectsSpec()` / `fastEffectsSpec()`.
   * **Scenes:** Use `BottomSheetSceneStrategy` and `DialogSceneStrategy` (and `ListDetailSceneStrategy` / `SupportingPaneSceneStrategy` on large screens) for modal and multi-pane surfaces.
4. **Predictive Back Navigation (`navigation-event` & Android 13–16+):**
   * Declare `android:enableOnBackInvokedCallback="true"` in the `<application>` tag of `AndroidManifest.xml` to allow system-level back gesture dispatching and cross-activity previews.
   * `NavDisplay` must always configure `predictivePopTransitionSpec` alongside `popTransitionSpec` so the swipe gesture progressively previews the previous screen.
   * Overlay and modal surfaces (`AppSearchView`, custom sheets) intercept gestures using `NavigationBackHandler` + `rememberNavigationEventState` (from `.agents/skills/navigation-event`) or `BackHandler` / `PredictiveBackHandler`.
   * Legacy `Activity.onBackPressed()` is strictly forbidden.

---

## 20. Progressive Disclosure & Official Modules Integration (official Google skills)

Before authoring critical architectural or subsystem code, consult the official Google Android modules and recipes on-demand in [`.agents/skills/`](../ATTRIBUTION.md) using file-reading tools:

| Operational Domain | Official Module & Direct Recipe Paths in `.agents/skills/` | Consultation & Integration Notes |
| :--- | :--- | :--- |
| **Navigation 3 & Multiple Back Stacks** | • [`navigation-3/SKILL.md`](../navigation-3/SKILL.md)<br>• [`.../recipes/multiple-backstacks.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/multiple-backstacks.md)<br>• [`.../recipes/common-ui.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/common-ui.md)<br>• [`.../recipes/modular-hilt.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/modular-hilt.md)<br>• [`.../recipes/animations.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/animations.md)<br>• [`.../recipes/conditional-transitions.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/conditional-transitions.md)<br>• [`.../recipes/bottomsheet.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/bottomsheet.md) | Use for `NavKey`, `NavDisplay`, `entryProvider`, multi-backstack state persistence (`rememberNavigationState`), Hilt modularization, and destination animations (`transitionSpec`, `popTransitionSpec`, `predictivePopTransitionSpec`). **Keep `spark-jetpack`'s Multi-Level Scaffold and Bottom Bar UI components.** |
| **Predictive Back & Navigation Events** | • [`navigation-event/SKILL.md`](../navigation-event/SKILL.md)<br>• [`.../handle-back.md`](../navigation-event/references/android/guide/navigation/navigation-event/handle-back.md) | Use for `NavigationBackHandler`, `rememberNavigationEventState`, `NavigationEventTransitionState.InProgress` gesture progress animations, and `rememberNavigationEventDispatcherOwner` scoping. |
| **Compose Performance, Stability & Animation Deferral** | • [`jetpack-compose-performance/SKILL.md`](../jetpack-compose-performance/SKILL.md)<br>• [`.../references/animation.md`](../jetpack-compose-performance/references/animation.md)<br>• [`.../references/state-and-stability.md`](../jetpack-compose-performance/references/state-and-stability.md)<br>• [`.../references/lazy-layouts.md`](../jetpack-compose-performance/references/lazy-layouts.md) | Mandatory patterns for phase-deferred animations (`Modifier.graphicsLayer { }`, `Modifier.offset { }`, `Modifier.animateBounds`), `@Immutable`/`@Stable`, avoiding backwards writes, `derivedStateOf`, and `LazyColumn` stable `key` + `contentType`. |
| **Material 3 Adaptive & Multi-Pane** | • [`adaptive/SKILL.md`](../adaptive/SKILL.md)<br>• [`.../navigation-3/recipes/material-listdetail.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/material-listdetail.md)<br>• [`.../navigation-3/recipes/material-supportingpane.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/material-supportingpane.md) | Consult for `ListDetailSceneStrategy`, `SupportingPaneSceneStrategy`, hiding navigation bars on scroll/detail, adaptive column grids, and `@FormFactorPreviews`. **Note:** On compact phones, always preserve `spark-jetpack`'s `ExpressiveImpactNavigationBar` or Classic `NavigationBar` instead of replacing the root Scaffold with `NavigationSuiteScaffold`. |
| **Edge-to-Edge & System Insets** | • [`edge-to-edge/SKILL.md`](../edge-to-edge/SKILL.md) | Consult for `enableEdgeToEdge()`, IME soft-keyboard insets (`WindowInsetsRulers.Ime` / `WindowInsets.ime`), and `consumeWindowInsets`. Combine with Section 18 (`Multi-Level Scaffold` & `isNavigationBarContrastEnforced = false`). |
| **Runtime Permissions & Privacy** | • [`android-permissions-security/SKILL.md`](../android-permissions-security/SKILL.md) | Contextual runtime permission flows, rationale handling, Android Photo Picker (`PickVisualMedia`), and `POST_NOTIFICATIONS`. |
| **Intent Security & Deep Links** | • [`android-intent-security/SKILL.md`](../android-intent-security/SKILL.md)<br>• [`.../navigation-3/recipes/deeplinks-uriarguments.md`](../navigation-3/references/android/guide/navigation/navigation-3/recipes/deeplinks-uriarguments.md) | Safe external `Intent.ACTION_VIEW` launching (including the Settings Spark! links), `FileProvider` sharing, and deep link validation. |
| **CameraX, Widgets, Styles & Testing** | • [`camerax/SKILL.md`](../camerax/SKILL.md)<br>• [`glance-canonical-layouts/SKILL.md`](../glance-canonical-layouts/SKILL.md)<br>• [`styles/SKILL.md`](../styles/SKILL.md)<br>• [`testing-setup/SKILL.md`](../testing-setup/SKILL.md) | Consult on-demand when the app requires camera capture, Home Screen Glance widgets, `Modifier.styleable` state animations, or automated test configuration during the Iterative Loop. |

### 20.1 Domain-Scoped Priority Hierarchy (Conflict Resolution Rule)

To prevent contradictions between generic Google snippets in official Google skills and Spark's visual identity:
1. **For UI Design System, Theme (`MaterialExpressiveTheme`), Color Tokens, Typography, App Bars, Multi-Level Scaffold, and Archetypes (Classic vs. High-Impact):**
   $$\text{1. spark-jetpack} \;\longrightarrow\; \text{2. development-standards.md} \;\longrightarrow\; \text{3. official Google skills}$$
   *(Never let generic examples in official Google skills override `spark-jetpack`'s Multi-Level Scaffold, `ExpressiveImpactNavigationBar`, 3-FAB rule, or `MaterialExpressiveTheme`).*
2. **For Architectural Mechanics, Navigation 3 State & Recipes, Compose Recomposition Performance, System Insets/IME, and Security/Permissions:**
   $$\text{1. official Google skills} \;\longrightarrow\; \text{2. spark-jetpack} \;\longrightarrow\; \text{3. development-standards.md}$$

---

## 21. Design Archetypes & Official Code Blueprints

The aesthetic archetype is determined in alignment with the user during the Planning Interview (`planning-interview.md`):

### 21.1 Archetype Comparison Matrix

| UI/UX Dimension | Classic Style (Rigorous M3 Expressive) | High-Impact Style (Expressive Dynamic) |
| :--- | :--- | :--- |
| **Experiential Goal** | Sobriety, high information density, maximum scannability and efficiency. | "WOW" effect, emotional engagement, monumental hierarchy, and dynamic motion. |
| **Target Use Cases** | Utilities, B2B management apps, inventory trackers, dense input forms, technical finance. | Consumer apps, personal tracking, health & wellness, smart home, habit trackers. |
| **Navigation Bar** | Standard M3 `NavigationBar` (3–5 tabs, `surfaceContainerLow` container, `secondaryContainer` pill). | Floating Pill Dock (`ExpressiveImpactNavigationBar`, max 4 items, icon only on active tab, no gradient overlay). |
| **Typography** | The 30 official M3 roles (Baseline + `*Emphasized`) on `GoogleSansFlexFontFamily`. | 6-axis `flexFont` (`wght`, `wdth`, `ROND`, `GRAD`) + `ExpressiveType` utility object. |
| **Hero Display / KPI** | Standard M3 card with `headlineMediumEmphasized` (28sp) and subtitle. | `BentoHeroCard` with giant numerals (`48sp` `heroGiant`), fraction counter, percentage pill, and `LinearWavyProgressIndicator`. |
| **Dashboard & Statistics** | Grouped lists with standard icons and right-aligned values. | `QuickMetricsBentoStrip` across 3 columns with scannable `38sp` numerals (`heroLarge`). |
| **TopAppBar & Greetings** | `SparkTopAppBar` (`ExpressiveType.appBarTitle` or search pill) + `SparkTopBarActionGroup`. | `SparkTopAppBar` (search pill or `ExpressiveType.appBarTitle`) + `SparkTopBarActionGroup` + `ContextualGreetingHeader` (localized greeting + formatted system date). |
| **Dates & Temporal Selectors** | Standard 16sp day numbers with conventional circular indicator. | Dynamic numerals: unselected `480 wght` (`0 ROND`); selected `850 wght`, `112 wdth`, `100 ROND`. |

### 21.2 Code Blueprint: `BentoHeroCard` (High-Impact Style)

```kotlin
package it.spark.app.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.spark.app.presentation.theme.ExpressiveType

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BentoHeroCard(
    metricTitle: String,
    primaryValue: Int,
    totalValue: Int,
    percentage: Float,
    statusText: String,
    modifier: Modifier = Modifier
) {
    val isCompleted = primaryValue == totalValue && totalValue > 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = metricTitle.uppercase(),
                    style = ExpressiveType.statLabel,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    }
                ) {
                    Text(
                        text = "${(percentage.coerceIn(0f, 1f) * 100).toInt()}%",
                        style = ExpressiveType.heroMedium,
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = primaryValue.toString(),
                    style = ExpressiveType.heroGiant,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = " / $totalValue",
                    style = ExpressiveType.heroMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearWavyProgressIndicator(
                progress = { percentage.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }
    }
}
```

### 21.3 Code Blueprint: `QuickMetricsBentoStrip` (High-Impact Style)

> **M3 Color & i18n Compliance Note:** Labels are passed via `stringResource(...)` parameters (zero hardcoded strings), and the alert card uses pure semantic tokens `errorContainer` and `onErrorContainer` (without `.copy(alpha = 0.5f)`), guaranteeing WCAG AA contrast across both Light and Dark themes.

```kotlin
package it.spark.app.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.spark.app.presentation.theme.ExpressiveType

@Composable
fun QuickMetricsBentoStrip(
    totalItems: Int,
    healthyItems: Int,
    alertItems: Int,
    totalLabel: String,
    healthyLabel: String,
    alertLabel: String,
    modifier: Modifier = Modifier
) {
    val hasAlerts = alertItems > 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Card 1: Total
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = totalLabel.uppercase(),
                    style = ExpressiveType.statLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = totalItems.toString(),
                    style = ExpressiveType.heroLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Card 2: Active / Normal
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = healthyLabel.uppercase(),
                    style = ExpressiveType.statLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = healthyItems.toString(),
                    style = ExpressiveType.heroLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Card 3: Alert (Pure M3 tokens errorContainer / onErrorContainer)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (hasAlerts) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = alertLabel.uppercase(),
                    style = ExpressiveType.statLabel,
                    color = if (hasAlerts) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alertItems.toString(),
                    style = ExpressiveType.heroLarge,
                    color = if (hasAlerts) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}
```

### 21.4 Code Blueprint: `ContextualGreetingHeader` (High-Impact Style)

```kotlin
package it.spark.app.presentation.common

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import it.spark.app.presentation.theme.ExpressiveType
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ContextualGreetingHeader(
    morningGreeting: String,
    afternoonGreeting: String,
    eveningGreeting: String,
    modifier: Modifier = Modifier
) {
    val currentHour = remember { LocalTime.now().hour }
    val greeting = when (currentHour) {
        in 5..12 -> morningGreeting
        in 13..17 -> afternoonGreeting
        else -> eveningGreeting
    }

    val todayFormatted = remember {
        LocalDate.now().format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
        ).replaceFirstChar { it.uppercase() }
    }

    Column(modifier = modifier) {
        Text(
            text = greeting,
            style = ExpressiveType.greetingHeadline,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = todayFormatted,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
```

### 21.5 Code Blueprint: `ExpressiveImpactNavigationBar` (Floating Pill Dock)

This component implements the Floating Pill Dock Navigation Bar by consuming `MaterialTheme.motionScheme` tokens (`defaultSpatialSpec()`, `fastSpatialSpec()`, and `fastEffectsSpec()`) for both its bouncy downward disappearance/reappearance (`slideOutVertically` + `fadeOut` / `slideInVertically` + `fadeIn`) and its internal active-pill expansion, alongside pure Surface Container tokens (`surfaceContainer` and `surfaceContainerHighest`, with zero artificial drop shadows):

```kotlin
package it.spark.app.presentation.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

data class ExpressiveNavItem(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String? = null
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveImpactNavigationBar(
    items: List<ExpressiveNavItem>,
    selectedRoute: Any,
    onItemSelected: (ExpressiveNavItem) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true
) {
    require(items.size in 2..4) {
        "ExpressiveImpactNavigationBar supports a strict maximum of 4 elements (provided: ${items.size}). " +
            "Do not use fallback mechanisms: condense the information architecture into at most 4 sections."
    }

    // Bouncy motion-physics spring for vertical slide & fast effects for opacity fade
    val barSlideSpatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val barFadeEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val pillResizeSpatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = barSlideSpatialSpec,
            initialOffsetY = { fullHeight -> fullHeight }
        ) + fadeIn(animationSpec = barFadeEffectsSpec),
        exit = slideOutVertically(
            animationSpec = barSlideSpatialSpec,
            targetOffsetY = { fullHeight -> fullHeight }
        ) + fadeOut(animationSpec = barFadeEffectsSpec)
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .animateContentSize(animationSpec = pillResizeSpatialSpec),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val isSelected = item.route == selectedRoute
                        ExpressiveImpactNavItemView(
                            item = item,
                            isSelected = isSelected,
                            onClick = { onItemSelected(item) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveImpactNavItemView(
    item: ExpressiveNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fastEffectsColor = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val fastEffectsFloat = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val fastSpatialSizeSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    val fastSpatialDpSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            Color.Transparent
        },
        animationSpec = fastEffectsColor,
        label = "pillContainerColor"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = fastEffectsColor,
        label = "pillContentColor"
    )

    val horizontalPadding by animateDpAsState(
        targetValue = if (isSelected) 18.dp else 14.dp,
        animationSpec = fastSpatialDpSpec,
        label = "pillHorizontalPadding"
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = horizontalPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Icon APPEARS ONLY ON CLICK via M3 Expressive MotionScheme
            AnimatedVisibility(
                visible = isSelected,
                enter = expandHorizontally(
                    animationSpec = fastSpatialSizeSpec,
                    expandFrom = Alignment.Start
                ) + fadeIn(fastEffectsFloat),
                exit = shrinkHorizontally(
                    animationSpec = fastSpatialSizeSpec,
                    shrinkTowards = Alignment.Start
                ) + fadeOut(fastEffectsFloat)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            // Text label (uses labelLargeEmphasized when selected, labelLarge when unselected)
            Text(
                text = item.label,
                style = if (isSelected) {
                    MaterialTheme.typography.labelLargeEmphasized
                } else {
                    MaterialTheme.typography.labelLarge
                },
                color = contentColor
            )
        }
    }
}
```

### 21.6 Code Blueprint: `ExpressivePrimaryActionButton` (Single-Action Secondary Screens)

This component implements the Fixed Bottom Action Button with a soft gradient protection mask, designed when a secondary/detail screen has strictly ONE primary action:

```kotlin
package it.spark.app.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ExpressivePrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Rounded.PlayArrow,
    enabled: Boolean = true
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val progressiveScrim = Brush.verticalGradient(
        0.00f to Color.Transparent,
        0.20f to surfaceColor.copy(alpha = 0.08f),
        0.40f to surfaceColor.copy(alpha = 0.25f),
        0.60f to surfaceColor.copy(alpha = 0.52f),
        0.80f to surfaceColor.copy(alpha = 0.82f),
        1.00f to surfaceColor.copy(alpha = 0.98f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(progressiveScrim)
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
```

### 21.7 Code Blueprint: `GroupedListCard` & `GroupedListRow` (Section 12 Standard)

Unified container card (`RoundedCornerShape(20.dp)`, `surfaceContainerLow`) with internal `outlineVariant` dividers and `40.dp` squircle icon badges:

```kotlin
package it.spark.app.presentation.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GroupedListCard(
    modifier: Modifier = Modifier,
    sectionTitle: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (!sectionTitle.isNullOrBlank()) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = containerColor
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GroupedListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    showDivider: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = iconContainerColor,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = iconContentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLargeEmphasized,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(12.dp))
                trailingContent()
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
```

### 21.8 Code Blueprint: `SparkTopAppBar`, `SparkSecondaryTopAppBar`, `SparkTopBarActionGroup` & `AppSearchView` (Section 13 & 14)

Implements the `72.dp` top-level `SparkTopAppBar` (with optional outside menu icon strictly only when needed, `56.dp` `surfaceContainerHigh` search pill or `ExpressiveType.appBarTitle` fallback, and connected `SparkTopBarActionGroup`), `SparkSecondaryTopAppBar` (built on `MediumFlexibleTopAppBar` for second-level screens and Settings), and the full-screen `AppSearchView` modal overlay:

```kotlin
package it.spark.app.presentation.common

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.spark.app.R
import it.spark.app.presentation.theme.ExpressiveType
import it.spark.app.presentation.theme.FlexAppBarTitleFont

@Immutable
data class SparkTopBarAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val isActive: Boolean = false,
    val enabled: Boolean = true
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SparkTopBarActionGroup(
    actions: List<SparkTopBarAction>,
    modifier: Modifier = Modifier
) {
    if (actions.isEmpty()) return

    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val radiusSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        actions.forEachIndexed { index, action ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val targetInnerRadius = when {
                actions.size == 1 -> 24.dp
                action.isActive -> 24.dp
                isPressed -> 14.dp
                else -> 8.dp
            }
            val innerRadius by animateDpAsState(
                targetValue = targetInnerRadius,
                animationSpec = radiusSpec,
                label = "topBarActionInnerRadius"
            )

            val containerColor by animateColorAsState(
                targetValue = if (action.isActive) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = colorSpec,
                label = "topBarActionContainerColor"
            )

            val contentColor by animateColorAsState(
                targetValue = if (action.isActive) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                animationSpec = colorSpec,
                label = "topBarActionContentColor"
            )

            val shape = when {
                actions.size == 1 -> CircleShape
                index == 0 -> RoundedCornerShape(
                    topStart = 24.dp,
                    bottomStart = 24.dp,
                    topEnd = innerRadius,
                    bottomEnd = innerRadius
                )
                index == actions.lastIndex -> RoundedCornerShape(
                    topStart = innerRadius,
                    bottomStart = innerRadius,
                    topEnd = 24.dp,
                    bottomEnd = 24.dp
                )
                else -> RoundedCornerShape(innerRadius)
            }

            Surface(
                onClick = action.onClick,
                enabled = action.enabled,
                shape = shape,
                color = containerColor,
                contentColor = contentColor,
                interactionSource = interactionSource,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.contentDescription,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SparkTopAppBar(
    searchPlaceholder: String,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: List<SparkTopBarAction> = emptyList(),
    onMenuClick: (() -> Unit)? = null,
    menuContentDescription: String? = null,
    isScrolled: Boolean = false
) {
    SparkTopAppBarContainer(
        modifier = modifier,
        actions = actions,
        onMenuClick = onMenuClick,
        menuContentDescription = menuContentDescription,
        navigationIcon = null,
        isScrolled = isScrolled
    ) {
        Surface(
            onClick = onSearchClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = searchPlaceholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SparkTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: List<SparkTopBarAction> = emptyList(),
    onMenuClick: (() -> Unit)? = null,
    menuContentDescription: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    isScrolled: Boolean = false
) {
    SparkTopAppBarContainer(
        modifier = modifier,
        actions = actions,
        onMenuClick = onMenuClick,
        menuContentDescription = menuContentDescription,
        navigationIcon = navigationIcon,
        isScrolled = isScrolled
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = ExpressiveType.appBarTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SparkTopAppBarContainer(
    actions: List<SparkTopBarAction>,
    onMenuClick: (() -> Unit)?,
    menuContentDescription: String?,
    navigationIcon: (@Composable () -> Unit)?,
    isScrolled: Boolean,
    modifier: Modifier = Modifier,
    centerContent: @Composable RowScope.() -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isScrolled) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "topAppBarContainerColor"
    )
    val resolvedMenuDescription = menuContentDescription ?: stringResource(R.string.action_menu)
    val startPadding = when {
        onMenuClick != null -> 4.dp
        navigationIcon != null -> 12.dp
        else -> 16.dp
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(72.dp)
                .padding(start = startPadding, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onMenuClick != null) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = resolvedMenuDescription,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            } else if (navigationIcon != null) {
                navigationIcon()
                Spacer(modifier = Modifier.width(12.dp))
            }

            centerContent()

            if (actions.isNotEmpty()) {
                Spacer(modifier = Modifier.width(10.dp))
                SparkTopBarActionGroup(actions = actions)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SparkSecondaryTopAppBar(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: List<SparkTopBarAction> = emptyList(),
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    MediumFlexibleTopAppBar(
        title = {
            Text(
                text = title,
                fontFamily = FlexAppBarTitleFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier,
        subtitle = subtitle?.let { text ->
            {
                Text(
                    text = text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        navigationIcon = {
            Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) {
                CircularBackButton(onClick = onNavigateBack)
            }
        },
        actions = {
            if (actions.isNotEmpty()) {
                SparkTopBarActionGroup(
                    actions = actions,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            subtitleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        ),
        scrollBehavior = scrollBehavior
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppSearchView(
    expanded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    placeholderText: String,
    backContentDescription: String,
    clearContentDescription: String,
    recentSearches: List<String> = emptyList(),
    onRecentSearchClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    resultsContent: @Composable ColumnScope.() -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-focus the search field and display the soft keyboard on the first click
    LaunchedEffect(expanded) {
        if (expanded) {
            focusRequester.requestFocus()
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    BackHandler(enabled = expanded) {
        onExpandedChange(false)
    }

    // M3 Expressive fast effects fade animation
    val fastFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(animationSpec = fastFadeSpec),
        exit = fadeOut(animationSpec = fastFadeSpec)
    ) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { onExpandedChange(false) },
                        modifier = Modifier.size(40.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = backContentDescription
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = placeholderText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }

                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = clearContentDescription,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (query.isBlank() && recentSearches.isNotEmpty()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        GroupedListCard {
                            recentSearches.forEachIndexed { index, item ->
                                GroupedListRow(
                                    title = item,
                                    leadingIcon = Icons.Rounded.History,
                                    iconContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    iconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    showDivider = index < recentSearches.lastIndex,
                                    onClick = { onRecentSearchClick(item) }
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        content = resultsContent
                    )
                }
            }
        }
    }
}
```
