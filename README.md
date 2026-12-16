# Spark!

<div align="center">

**Da una semplice richiesta a un'app Android pronta a crescere.**

Un template Kotlin + Jetpack Compose progettato per agenti AI, sviluppatori Android e release continue.

[![Stars](https://img.shields.io/github/stars/leonardo-mais/Spark?style=social)](https://github.com/leonardo-mais/Spark/stargazers)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3_Expressive-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-API_26+-3DDC84?logo=android&logoColor=white)](https://developer.android.com)

[Come funziona](#come-funziona) · [Funzionalità](#cosa-includi) · [Inizia](#inizia) · [Architettura](#architettura) · [Release](#build-test-e-release)

</div>

---

## Perché Spark?

Un agente AI può scrivere velocemente molto codice Android. Senza vincoli, però, genera facilmente navigazione incoerente, API deprecate, modelli di stato fragili e interfacce prive di identità.

**Spark! trasforma il repository in un ambiente guidato da un contratto.**

L'agente parte da un'intervista, documenta le decisioni, implementa una milestone alla volta e verifica il risultato con test e controlli sul sistema Android. Tu ottieni un flusso ripetibile invece di una lunga conversazione senza direzione.

> Progetto presentato al **Linux Day 2026** da [Leonardo Maistrello](https://github.com/leonardo-mais) e [Andrea Sorge](https://github.com/Sorgandri03).

---

## Cosa include

| Area | Cosa cambia davvero |
|---|---|
| **Intervista strutturata** | Visione, MVP, dati, flussi, nome, icona e stile visivo vengono chiariti prima del codice. |
| **Architettura vincolata** | Clean Architecture, MVI/UDF, Hilt, Navigation 3, Room e osservazione lifecycle. |
| **Material 3 Expressive** | Google Sans Flex, palette semantiche HCT, motion springs, navigation bars, app bars e componenti adattivi. |
| **Sistema iterativo** | Implementazione per milestone, test, controllo visuale, verifica OS e correzione dei delta. |
| **Wear OS opzionale** | Skill e intervista dedicate per companion o standalone, Data Layer, tile e ambient mode. |
| **Flask opzionale** | Intervista e skill dedicate per portare il progetto su una webapp Flask multi-pane. |
| **Release automatizzate** | SemVer, APK firmato, checksum, feed Obtainium e deploy su server self-hosted. |

L'app Android inclusa è un eseguibile **starter**, non un'applicazione di dominio già completa. Include una schermata Home in stile Bento, impostazioni, collegamenti Spark, navigazione type-safe, edge-to-edge e il sistema tema.

---

## Come funziona

```mermaid
flowchart LR
    A["Richiesta dell'utente"] --> B["Discovery interview"]
    B --> C["specifications.md"]
    C --> D["Piano approvato"]
    D --> E["Milestone 1"]
    E --> F["Test + controllo UI"]
    F --> G["Specifica verificata"]
    G --> H["Build + release"]
```

La configurazione vive in [`.agents/`](./.agents) e parte da [`AGENTS.md`](./AGENTS.md).

| Componente | Responsabilità |
|---|---|
| [`.agents/rules/development-standards.md`](./.agents/rules/development-standards.md) | Architettura, Compose, accessibilità, i18n, sicurezza e build. |
| [`.agents/rules/planning-interview.md`](./.agents/rules/planning-interview.md) | Discovery interview obbligatoria prima di pianificare app o feature significative. |
| [`.agents/rules/iterative-development-loop.md`](./.agents/rules/iterative-development-loop.md) | Ciclo di implementazione, test, ispezione visuale e verifica. |
| [`.agents/rules/planning-wear-interview.md`](./.agents/rules/planning-wear-interview.md) | Processo di progettazione dedicato al modulo Wear OS, attivato solo su richiesta esplicita. |
| [`.agents/rules/planning-flask-interview.md`](./.agents/rules/planning-flask-interview.md) | Processo di progettazione dedicato a Flask, attivato solo su richiesta esplicita. |
| [`.agents/rules/agent-builder.md`](./.agents/rules/agent-builder.md) | SemVer, firma APK, feed Obtainium e distribuzione. |

Le skill sotto [`.agents/skills/`](./.agents/skills) includono linee guida Google ufficiali e moduli Spark per Compose, Navigation 3, UI adattiva, Wear OS, Flask, test e release.

---

## Architettura

```text
app/src/main/java/it/spark/app/
├── presentation/
│   ├── common/        Componenti, app bar e transizioni condivise
│   ├── home/          Starter screen Material 3 Expressive
│   ├── settings/      Impostazioni e sezione "Built with Spark!"
│   ├── theme/         Material theme, tipografia e motion scheme
│   └── MainActivity.kt Navigation 3 type-safe
└── SparkApp.kt        Application class per Hilt
```

Il punto di ingresso applicativo usa `NavDisplay`, route `@Serializable` che implementano `NavKey`, transizioni Expressive e Predictive Back. Quando il progetto viene esteso con un dominio reale, la struttura separa `presentation`, `domain` e `data`, mantenendo la dipendenza verso il dominio e Hilt per l'iniezione:

```mermaid
flowchart TD
    UI["presentation"] --> DOMAIN["domain"]
    DATA["data"] --> DOMAIN
    UI -. "mai accede direttamente" .-> DATA
```

---

## Stack tecnico

| Tecnologia | Versione |
|---|---:|
| Kotlin | 2.2.21 |
| Android Gradle Plugin | 9.1.0 |
| Jetpack Compose BOM | 2026.11.01 |
| Material 3 | 1.5.0 |
| Navigation 3 | 1.0.0 |
| Hilt | 2.61 |
| Room | 2.8.4 |
| Kotlin Coroutines | 1.9.0 |
| Kotlin Serialization | 1.7.3 |
| WorkManager | 2.10.0 |
| JUnit / Coroutines Test / Turbine | Preconfigurati |

La configurazione Android è centralizzata in [`app/build.gradle.kts`](./app/build.gradle.kts):

- **minSdk:** 26
- **targetSdk:** 35
- **compileSdk:** 37
- **JDK:** 17
- **namespace:** `it.spark.app`
- **APK:** copiato automaticamente in `apk/`

---

## Inizia

### Prerequisiti

- JDK 17
- Android SDK con API 37
- Android Studio o un ambiente compatibile con Gradle
- Un coding agent che legga [`AGENTS.md`](./AGENTS.md)

### Avvia il progetto

```bash
git clone https://github.com/leonardo-mais/Spark.git
cd Spark
./gradlew assembleDebug
```

Oppure usa **Use this template** su GitHub, crea la tua repository e descrivi all'agente cosa vuoi costruire:

> Voglio creare un ricettario offline con dosi proporzionali alle porzioni, categorie, ricerca e export JSON.

L'agente deve prima:

1. condurre l'intervista di discovery;
2. proporzionare visione, MVP e architettura;
3. creare `specifications.md`;
4. attendere l'approvazione del piano;
5. implementare milestone verificabili.

Nessun codice viene scritto prima che requisiti e decisioni siano chiari.

---

## Build, test e release

### Sviluppo locale

```bash
# Unit test
./gradlew testDebugUnitTest

# APK debug
./gradlew assembleDebug
```

La task Gradle copia gli artefatti nella directory root `apk/`, con un nome che include app, versione, versione del codice e build type.

### Release continua

La pipeline di [release](./RELEASE.md) usa [`release-agent`](./release-agent) come unico entry point:

```bash
./release-agent patch -m "Correzione visuale e accessibilità"
./release-agent minor -m "Aggiunte nuove funzionalità"
./release-agent major -m "Prima release stabile"
./release-agent 1.5.0 -m "Milestone pubblica"
```

Il comando aggiorna le informazioni in [`version.properties`](./version.properties), esegue i test, crea l'APK release firmato, genera checksum e feed Obtainium e può pubblicare i file su un server Caddy/Tailscale.

> Le credenziali di firma e il server di distribuzione devono vivere in variabili d'ambiente o in `.env`. Non devono mai essere commitate.

Per il setup completo consulta [RELEASE.md](./RELEASE.md).

---

## Struttura della repository

```text
Spark/
├── .agents/                 Regole e skill per coding agent
├── app/                     Applicazione Android single-module
├── gradle/                  Version catalog centralizzato
├── scripts/                 Pipeline di release
├── apk/                     APK generati
├── AGENTS.md                Istruzioni principali del progetto
├── RELEASE.md               Documentazione Obtainium e deploy
├── release-agent            Wrapper della pipeline
└── version.properties       Versione semantica e versionCode
```

---

## Autori

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/leonardo-mais">
        <img src="https://github.com/leonardo-mais.png" width="96px;" alt="Leonardo Maistrello"/><br />
        <sub><b>Leonardo Maistrello</b></sub>
      </a><br />
      UI & UX
    </td>
    <td align="center">
      <a href="https://github.com/Sorgandri03">
        <img src="https://github.com/Sorgandri03.png" width="96px;" alt="Andrea Sorge"/><br />
        <sub><b>Andrea Sorge</b></sub>
      </a><br />
      Architecture & Build
    </td>
  </tr>
</table>

---

## Licenza

Distribuito sotto [Apache License 2.0](./LICENSE).

Le skill ufficiali Google incluse nel progetto sono soggette alle rispettive licenze indicate nella documentazione di [`.agents/skills/`](./.agents/skills).

---

## Stelle

Se Spark! rende più facile costruire app Android con gli agenti AI, lasciagli una stella su GitHub.

[![GitHub Stars](https://img.shields.io/github/stars/leonardo-mais/Spark?style=for-the-badge&label=Star%20su%20GitHub&color=6750A4)](https://github.com/leonardo-mais/Spark/stargazers)

**Conteggio attuale: 3 stelle su GitHub** — il badge sopra si aggiorna automaticamente.

<p align="center">
  <a href="https://star-history.com/#leonardo-mais/Spark&Date">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=leonardo-mais/Spark&type=Date&theme=dark" />
      <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=leonardo-mais/Spark&type=Date" />
    </picture>
  </a>
</p>
