# Photo Effects Plugin

Android library module (`:effects`) containing photo effects, filters, and GPU-based editing tools. Use this repo as a plugin in your Photo Collage Maker app.

## What's included

- **GPU filters** — LUT filters, adjust, HSL, overlay, blur, mosaic, mirror, colored
- **Composite effects** — Neon, Drip, Art, Wings, Motion, PixLab, Splash
- **ML segmentation** — BG remover (TensorFlow `auto.pb`)
- **Assets** — `filter/`, `overlay/`, `neon/`, `drip/`, `art/`, `lab/`, `wings/`, `texture/`, `frame/`

## Removed (not in this repo)

- Video maker, collage maker, home/splash/settings
- Ads, Firebase, billing
- Stickers, text, crop (standalone tools)

## Integration in your Collage Maker

### 1. Add module path in `settings.gradle.kts`

```kotlin
include(":effects")
project(":effects").projectDir = file("../PhotoEditorApp/effects")
// adjust path to where you clone this repo
```

### 2. Add dependency in `build.gradle.kts`

```kotlin
implementation(project(":effects"))
```

### 3. Launch effects from your app

```java
import com.photoandvideoeditor.EffectsPlugin;
import android.net.Uri;

// From image URI
EffectsPlugin.openEditorForResult(activity, imageUri);

// From bitmap
EffectsPlugin.openEditorForResult(activity, bitmap);

// Handle result in onActivityResult
@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    if (requestCode == EffectsPlugin.REQUEST_CODE_EFFECTS && resultCode == RESULT_OK) {
        Uri editedUri = EffectsPlugin.getResultUri(data);
        // use edited image in collage
    }
}
```

### 4. Merge manifest

Effect activities are declared in the library manifest and merge automatically. Ensure your app has storage/media read permissions.

## Build

Requires **JDK 17** and Android SDK 36.

```bash
./gradlew :effects:assembleRelease
```

## Module structure

```
PhotoEditorApp/
├── effects/              # Android library module
│   ├── src/main/
│   │   ├── assets/       # effect assets (filters, overlays, neon, etc.)
│   │   └── java/.../     # effects code
│   └── build.gradle.kts
├── settings.gradle.kts
└── build.gradle.kts
```

## Public API

| Class | Purpose |
|-------|---------|
| `EffectsPlugin` | Launch editor, get result URI |
| `EditorActivity` | Full effects editor UI |
| `FilterUtils` | Apply GPU filters offline to `Bitmap` |
