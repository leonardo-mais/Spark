# Lists

<!-- Reviewed component guidance -->

Choose a standard `ListItem` for repeated records that users scan or search. For a bounded collection such as related settings, native `SegmentedListItem` provides distinct first, middle, last and single-item shapes. Use the index and count within the visible group. Recompute both after filtering, expansion or sorting.

Choose a passive row for information, a clickable row for one action, a selected row for a mutually exclusive choice, or a checked row for a binary choice. When a checkbox mirrors the row interaction, give the row the callback and let its checkbox reflect state. A separate trailing command needs its own label, focus target and adequate touch area.

Example inside a `LazyListScope` on Compose Material 3 1.5.0, with `entries` scoped to one group and `ListItemDefaults.SegmentedGap` between its rows:

```kotlin
itemsIndexed(entries, key = { _, entry -> entry.id }) { index, entry ->
    SegmentedListItem(
        onClick = { onOpen(entry.id) },
        shapes = ListItemDefaults.segmentedShapes(index, entries.size),
        supportingContent = { Text(entry.summary) },
        content = { Text(entry.label) },
    )
}
```

For a project pinned to 1.4.0-alpha10, use a supported baseline ListItem or the existing grouped wrapper when necessary. A custom clinical, media or composite row can have independent commands even when adjacent settings use segmented rows. Check wrap, disabled state, touch targets, TalkBack order, stable keys and contrast. [Material lists](https://m3.material.io/components/lists) · [SegmentedListItem API](https://developer.android.com/reference/kotlin/androidx/compose/material3/SegmentedListItem.composable)
