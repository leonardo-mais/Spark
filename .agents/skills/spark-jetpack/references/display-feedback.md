# Material 3 Expressive - Display & Feedback

This document collects the Jetpack Compose signatures, parameters, variants and patterns for expressive lists, carousels, chips, badges, wavy progress indicators and snackbars, compliant with Material 3 Expressive.

> **Local references:** for the detailed card of each component, see the dedicated files in `references/components/`.

---

## 1. Badges

Use a badge to display a small visual element to denote status
or a numeric value on another composable. Here are a few common scenarios where
you might use a badge:

### Esempio Jetpack Compose
```kotlin
@Composable fun BadgeInteractiveExample() {
    var itemCount by remember { mutableIntStateOf(0) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BadgedBox(
            badge = {
                if (itemCount > 0) {
                    Badge(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ) {
                        Text("$itemCount")
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.ShoppingCart,
                contentDescription = "Shopping cart",
            )
        }
        Button(onClick = { itemCount++ }) {
            Text("Add item")
        }
    }
}
```

### Official references
* **Link:** [https://developer.android.com/develop/ui/compose/components/badges](https://developer.android.com/develop/ui/compose/components/badges)

---

## 2. Carousel

A carousel displays a scrollable list of items that adapt dynamically based on
window size. Use carousels to showcase a collection of related content.
Carousel items emphasize visuals, but can also contain brief text that adapts to
the item size.

### Esempio Jetpack Compose
```kotlin
@Composable fun CarouselExample_MultiBrowse() {
    data class CarouselItem(
        val id: Int,
        @DrawableRes val imageResId: Int,
        val contentDescription: String
    )

    val items = remember {
        listOf(
            CarouselItem(0, R.drawable.cupcake, "cupcake"),
            CarouselItem(1, R.drawable.donut, "donut"),
            CarouselItem(2, R.drawable.eclair, "eclair"),
            CarouselItem(3, R.drawable.froyo, "froyo"),
            CarouselItem(4, R.drawable.gingerbread, "gingerbread"),
        )
    }

    HorizontalMultiBrowseCarousel(
        state = rememberCarouselState { items.count() },
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(top = 16.dp, bottom = 16.dp),
        preferredItemWidth = 186.dp,
        itemSpacing = 8.dp,
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) { i ->
        val item = items[i]
        Image(
            modifier = Modifier
                .height(205.dp)
                .maskClip(MaterialTheme.shapes.extraLarge),
            painter = painterResource(id = item.imageResId),
            contentDescription = item.contentDescription,
            contentScale = ContentScale.Crop
        )
    }
}
```

### Official references
* **Link:** [https://developer.android.com/develop/ui/compose/components/carousel](https://developer.android.com/develop/ui/compose/components/carousel)

---

## 3. Chips

> [!IMPORTANT]
> **M3 Expressive Update:** Aug 2024 - Updated stroke color from outline to outline variant

The `Chip` component is a compact, interactive UI element. It represents complex
entities like a contact or tag, often with an icon and label. It can be
checkable, dismissible, or clickable.

### Esempio Jetpack Compose
```kotlin
@Composable fun AssistChipExample() {
    AssistChip(
        onClick = { Log.d("Assist chip", "hello world") },
        label = { Text("Assist chip") },
        leadingIcon = {
            Icon(
                Icons.Filled.Settings,
                contentDescription = "Localized description",
                Modifier.size(AssistChipDefaults.IconSize)
            )
        }
    )
}
```

### Official references
* **Link:** [https://developer.android.com/develop/ui/compose/components/chip](https://developer.android.com/develop/ui/compose/components/chip)

---

## 4. Lists

[Lists](components/lists.md)

## 5. Snackbar

The snackbar component serves as a brief notification that appears at the
bottom of the screen. It provides feedback about an operation or action without
interrupting the user experience. Snackbars disappear after a few seconds. The
user can also dismiss them with an action, such as tapping a button.

### Esempio Jetpack Compose
```kotlin
val scope = rememberCoroutineScope()
val snackbarHostState = remember { SnackbarHostState() }
Scaffold(
    snackbarHost = {
        SnackbarHost(hostState = snackbarHostState)
    },
    floatingActionButton = {
        ExtendedFloatingActionButton(
            text = { Text("Show snackbar") },
            icon = { Icon(Icons.Filled.Image, contentDescription = "") },
            onClick = {
                scope.launch {
                    snackbarHostState.showSnackbar("Snackbar")
                }
            }
        )
    }
) { contentPadding ->
    // Screen content
}
```

### Official references
* **Link:** [https://developer.android.com/develop/ui/compose/components/snackbar](https://developer.android.com/develop/ui/compose/components/snackbar)

---

## 6. Loading & progress - Loading indicator

[Loading indicator](components/loading-indicator.md)

## 7. Loading & progress - Progress indicator

[Progress indicator](components/progress-indicator.md)
