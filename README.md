# The Curator

Jetpack Compose Android to-do app scaffold based on the HTML frames in the `Frames` folder.

## Included

- `Tasks`, `Calendar`, and `Mine` bottom navigation pages
- Floating add button with a bottom sheet input flow
- Category filtering, category management, search, and simple sort cycling
- Monthly calendar view with completed-task dots
- Statistics dashboard with completion bars and pending-category pie chart

## Run without Android Studio

This repo now includes a local Android SDK in `.android-sdk` and a `local.properties` file that already points to it.

Build the debug APK:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build-debug.ps1
```

List connected Android devices:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\show-devices.ps1
```

Install the debug APK to a connected phone or running emulator:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\install-debug.ps1
```

Start the project-local emulator:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\start-emulator.ps1
```

Install to emulator after it boots:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\install-on-emulator.ps1
```

If emulator startup fails with hardware acceleration errors on Windows:

1. Reboot after running hypervisor driver install.
2. Ensure CPU virtualization is enabled in BIOS.
3. Run this installer as Administrator:
`.\.android-sdk\extras\google\Android_Emulator_Hypervisor_Driver\silent_install.bat`

The generated APK is:

`app\build\outputs\apk\debug\app-debug.apk`

## Notes

- Data is currently in-memory sample data in `app/src/main/java/com/todo/curator/data`.
- `Print` is wired as a placeholder snackbar for now.
- To actually run the app, you still need either a USB-connected Android phone with USB debugging enabled or an Android emulator.
