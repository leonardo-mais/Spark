# Choosing a Material 3 component

Read only the families needed by the screen. The guidance below applies to Android phone and tablet. Start from the intended task and its frequency, preserve the existing navigation and check the matching API against the resolved dependency. Some names in the Material catalog describe designs supported through an adaptive layout or existing Spark component.

| User need | Consider | Decision |
| --- | --- | --- |
| See the page identity, navigate back, use one or two key page actions | App bar | Keep the Spark app bar and its navigation behavior. Promote a command into its actions when its scope is the whole page. |
| Move between established destinations | Navigation bar, rail, drawer | Keep destination identities and back stacks when adapting between compact and expanded windows. Use tabs for sibling content within a destination. |
| Use several related tools repeatedly | Floating or docked toolbar | A floating toolbar suits a page or selection. Docked tools suit persistent commands across related pages with room at the edge. Reserve space above the IME and system bars. |
| Invoke one clearly named action | Filled, tonal, outlined, elevated or text button | Match prominence to importance. Icon buttons fit familiar, compact commands and need an accessible name. |
| Start the main page-level action | FAB, extended FAB, FAB menu | Use a label for an unfamiliar action. A menu fits related creation workflows that begin at a common entry. Keep an item action on the item. |
| Apply a default action or a close variant | Split button | The leading target performs the default immediately and the trailing target opens its related options. Independent commands belong in distinct controls. |
| Choose among a few related options | Connected button group, baseline segmented buttons, filter chips | Choose single or multiple selection to match the model and expose that state. Action buttons in a group can also be independent momentary commands. |
| Scan an index or change a setting | Standard or segmented list items | Standard rows suit long homogeneous collections. Use segments when a visible group clarifies relationships. Match interactive, selectable, toggleable or static row behavior to the task. |
| Understand content that belongs together | Card, divider | A card can present an independently meaningful unit with primary and supporting information. A divider separates content when whitespace alone is ambiguous. |
| Browse visually distinct items | Carousel or adaptive grid | Use image-led browsing when imagery helps people choose. Preserve a list for repeated comparisons of names, dates or quantities. |
| Find records or refine a result set | Search bar and expanded search, chips | Keep the existing search scope and navigation. Use filters for properties and suggestions for likely queries. Include empty and no-match states. |
| Enter or adjust a value | Text field, slider, range slider | Use a field for exact input, validation and units. A slider suits constrained, easily reversible adjustment. |
| Choose an option or change a state | Radio button, checkbox, switch | Radio buttons choose one alternative. Checkboxes represent independent or multiple choices. A switch suits a setting applied immediately. Give the row and its nested control a single owner when they perform the same operation. |
| Choose a date, range or time | Date picker, time picker or time input | Match precision, available space, locale and 12/24-hour preference. Preserve the selected value on cancellation. |
| Show options, supporting detail or an interruption | Menu, bottom sheet, side sheet, dialog | Use menus for compact choices. Sheets can explain or edit while retaining context. A dialog suits a consequential decision that must be resolved. Check actual support for a side sheet on the target platform. |
| Communicate state or help | Badge, snackbar, tooltip | Use a badge on its associated item, a snackbar for transient feedback with optional recovery, and a tooltip to explain a compact control. Important instructions need a persistent location. |
| Show an operation in progress | Linear or circular progress indicator, loading indicator | Use determinate progress for a known fraction. An indeterminate indicator communicates a wait. Choose baseline or wavy treatment according to prominence and frequency. |
| Signal grouping, feedback or an expressive moment | Themed corners, MaterialShapes, MotionScheme | Contrast one meaningful element. Prefer native pressed and selected shapes. Use spatial springs for geometry and effects springs for opacity and color. |

## Review an existing app

For each component family the app uses, match the task and current implementation with the Material guidance. Record the resolved version, supported API, decision and evidence for any discrepancy. For a family the app does not use, record a gap only if a real flow meets its selection criteria. An implementation can retain a custom composite when multiple independently accessible controls or domain content exceed the native slots. Test the chosen result in its normal flow at compact width, with large text, accessibility focus and animations disabled.

Design sources: [Material components](https://m3.material.io/components) · [Building with M3 Expressive](https://m3.material.io/blog/building-with-m3-expressive) · [Google Design research](https://design.google/library/expressive-material-design-google-research)

Implementation sources: [Compose Material 3 package](https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary) · [AndroidX release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3)
