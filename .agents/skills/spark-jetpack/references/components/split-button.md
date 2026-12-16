# Split button

<!-- Reviewed component guidance -->

Use a split button for a dominant immediate action with closely related variants. For example, Send performs the usual action while the trailing menu offers Schedule send. An unrelated delete action or two equally important choices do not have this relationship. Test both targets independently with touch, keyboard and accessibility focus. Give the menu trigger a localized accessible name, expose its expanded state and close the menu after selection or dismissal.

In Compose Material 3 1.5.0, use `SplitButton` with its leading and trailing controls. Older experimental versions use `SplitButtonLayout`. Use the matched version's defaults for connected shapes and built-in interactions. [Material split buttons](https://m3.material.io/components/split-button/overview) · [AndroidX release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3)
