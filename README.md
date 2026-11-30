<div align="center">

# 🥗 NutriLens

**Smart Nutrition Tracking — Powered by AI**

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin%20Multiplatform-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://www.jetbrains.com/kotlin-multiplatform/)
[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![iOS](https://img.shields.io/badge/iOS-000000?style=for-the-badge&logo=apple&logoColor=white)](https://developer.apple.com/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/lp/compose-multiplatform/)

*Take a photo or record your voice — NutriLens does the rest.*

</div>

---

## 📖 About

**NutriLens** is a cross-platform mobile application built with **Kotlin Multiplatform** and **Compose Multiplatform** that uses AI to analyze your meals in real time. Simply snap a photo of your food or describe it by voice, and NutriLens will instantly break down the nutritional content — calories, protein, carbs, and fats — and track your daily progress toward your health goals.

---

## ✨ Features

| Feature | Description |
|---|---|
| 📷 **Camera Analysis** | Photograph a meal and get an instant AI-powered nutrition breakdown |
| 🎙️ **Voice Input** | Describe your meal by audio for hands-free logging |
| 📊 **Dashboard** | Visual daily summary with calorie progress and macro tracking |
| 🍽️ **Meal History** | Complete log of every meal — breakfast, lunch, dinner & snacks |
| 🤖 **AI Chat** | Built-in nutrition assistant to answer your diet questions |
| 📚 **Recipes** | Browse and explore healthy recipes with full nutritional details |
| 👤 **Profile** | Manage your personal data and calorie goals |
| 🔐 **Auth** | Secure registration and login flow |

---

## 🛠️ Tech Stack

### Core
- **Language**: [Kotlin](https://kotlinlang.org/) (100%)
- **Framework**: [Kotlin Multiplatform](https://www.jetbrains.com/kotlin-multiplatform/) — shared business logic for Android & iOS
- **UI**: [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/) — single UI codebase for both platforms

### Libraries & Tools
| Category | Library |
|---|---|
| Networking | [Ktor Client](https://ktor.io/docs/client-create-new-application.html) with OkHttp (Android) / Darwin (iOS) |
| Serialization | [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) |
| Image Loading | [Coil](https://coil-kt.github.io/coil/) + Coil-Network-Ktor3 |
| UI Components | Material3, Material Icons Extended |
| Lifecycle | AndroidX Lifecycle + ViewModel Compose |
| Camera | AndroidX CameraX (`camera-core`, `camera2`, `camera-lifecycle`, `camera-view`) |
| Build | Gradle with Kotlin DSL |

### Architecture
```
NutriLens/
├── androidApp/          # Android entry point
├── iosApp/              # iOS entry point (Xcode project)
└── shared/              # Shared KMP module
    └── src/
        ├── commonMain/  # Shared UI (Compose) + business logic
        │   ├── data/
        │   │   ├── api/       # Ktor API clients (Auth, Meals, Chat, Recipes, User)
        │   │   ├── model/     # Data models (Meal, Recipe, Chat, Auth)
        │   │   └── repository/
        │   ├── ui/
        │   │   ├── screens/   # All screens (Dashboard, Camera, Chat, Recipes, Profile…)
        │   │   ├── components/
        │   │   └── theme/
        │   ├── navigation/    # NavGraph
        │   └── storage/       # KeyValueStore (local persistence)
        ├── androidMain/ # Android-specific implementations
        └── iosMain/     # iOS-specific implementations
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (Hedgehog or later) with the **Kotlin Multiplatform** plugin
- **Xcode 15+** (for iOS builds, macOS only)
- **JDK 11+**
- A running instance of the NutriLens backend API

### Clone the repository
```bash
git clone https://github.com/SebitasDown/NutriLens.git
cd NutriLens
```

### Configure local properties
Create or update `local.properties` in the project root:
```properties
sdk.dir=/path/to/your/Android/sdk
```

### Run on Android
```bash
./gradlew :androidApp:assembleDebug
```
Or use the **Run** button in Android Studio targeting an emulator or device.

### Publicar una actualización de Android

La app consulta la última versión estable de [GitHub Releases](https://github.com/Sebitoshi/NutriLens/releases) al abrirse y al volver al primer plano, con un intervalo mínimo de 30 minutos por sesión de la app. Si hay una versión nueva te permite descargarla y abrir el instalador de Android.

1. Incrementa `versionCode` y actualiza `versionName` en `androidApp/build.gradle.kts`.
2. Genera un APK universal firmado con el certificado de la versión instalada y conserva el `applicationId` `com.nutrilens.project`.
3. Publica una release estable del repositorio con el APK como archivo adjunto. Usa un nombre como `NutriLens-1.2.0.apk` que coincida con `versionName`.

La primera versión que incluye el actualizador se instala manualmente. Las siguientes conservan los datos de la app si se firman con la misma clave. La app comprueba la huella SHA-256 publicada por GitHub, el paquete, la firma y el código de versión antes de abrir el instalador.

### Run on iOS
1. Open the `/iosApp` directory in **Xcode**
2. Select your target device or simulator
3. Press ▶ to build and run

---

## 🧪 Running Tests

```bash
# Android unit tests
./gradlew :shared:testAndroidHostTest

# iOS simulator tests
./gradlew :shared:iosSimulatorArm64Test
```

---

## 📱 Screens Overview

```
Landing → Login / Register
              ↓
          Main Screen (Bottom Nav)
          ├── Dashboard    — daily macros & calorie ring
          ├── Camera       — snap a meal for AI analysis
          ├── Mic          — audio meal logging
          ├── Recipes      — browse recipe library
          └── Profile      — user settings & goals
```

---

## 🤝 Contributing

1. Fork the project
2. Create your feature branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'feat: add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

