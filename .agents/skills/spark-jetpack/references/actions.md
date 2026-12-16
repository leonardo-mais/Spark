# Material 3 Expressive - Actions & Buttons

This document collects the Jetpack Compose signatures, parameters, variants and patterns for buttons and action elements (Common Buttons, SplitButton, Connected ButtonGroups, IconButtons, FABs), compliant with Material 3 Expressive.

> **Local references:** for the detailed card of each component, see the dedicated files in `references/components/`.

---

## 1. Common buttons

[Buttons](https://m3.material.io/components/buttons/overview) allow users to
take actions, and make choices, with a single tap. There are two variants of
common buttons.

### Esempio Jetpack Compose
```kotlin
// 5 Configurazioni graduate di enfasi in Material 3 Expressive:
// Button (Filled) -> enfasi massima (primary / on-primary)
// ElevatedButton  -> enfasi elevata su sfondi dinamici
// FilledTonalButton -> enfasi media (secondary-container)
// OutlinedButton   -> enfasi media-bassa (outline / primary)
// TextButton       -> enfasi minima (dialoghi, azioni terziarie)

Button(onClick = { /* azione */ }, modifier = Modifier.fillMaxWidth()) {
    Icon(Icons.Default.Add, contentDescription = null)
    Spacer(Modifier.width(8.dp))
    Text("Azione Primaria", style = MaterialTheme.typography.labelLarge)
}
```

### Official references
* **Common buttons:** [https://github.com/material-components/material-components-android/blob/master/docs/components/CommonButton.md](https://github.com/material-components/material-components-android/blob/master/docs/components/CommonButton.md)

---

## 2. Buttons - Button groups

[Button groups](components/button-groups.md)

## 3. Buttons - Split button

[Split button](components/split-button.md)

## 4. Icon buttons

[Icon buttons](https://m3.material.io/components/icon-buttons/overview) help
people take minor actions with one tap. There are two variants of icon buttons.

### Esempio Jetpack Compose
```kotlin
// Icon Buttons M3 (Standard, Filled, FilledTonal, Outlined)
IconButton(onClick = { /* ... */ }) {
    Icon(Icons.Default.FavoriteBorder, contentDescription = "Preferiti")
}
FilledIconButton(onClick = { /* ... */ }) {
    Icon(Icons.Default.Bookmark, contentDescription = "Saved")
}
FilledTonalIconButton(onClick = { /* ... */ }) {
    Icon(Icons.Default.Share, contentDescription = "Condividi")
}
OutlinedIconButton(onClick = { /* ... */ }) {
    Icon(Icons.Default.MoreVert, contentDescription = "Altro")
}
```

### Official references
* **Icon buttons:** [https://github.com/material-components/material-components-android/blob/master/docs/components/IconButton.md](https://github.com/material-components/material-components-android/blob/master/docs/components/IconButton.md)

---

## 5. Floating action buttons (FABs)

[Floating action buttons (FABs)](components/floating-action-buttons-fabs.md)

## Extended floating action buttons (Extended FABs)

[Extended floating action buttons (Extended FABs)](components/extended-floating-action-buttons-extended-fabs.md)

## Segmented buttons

[Segmented buttons](components/segmented-buttons.md)

## FAB menu

[FAB menu](components/fab-menu.md)
