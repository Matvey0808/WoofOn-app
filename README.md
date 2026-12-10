# WoofOn

WoofOn is a small Android app for controlling computers on your local network:

- **Wake-on-LAN (WoL)** — wake a machine by sending a magic packet.
- **Remote shutdown over SSH** — run `sudo poweroff` on a stored host.
- Manage SSH keys and pick a light/dark/system theme.

## About

Wake-on-LAN works by broadcasting a special "magic packet" over the network.
The target machine's network card listens for this packet, even while the
computer is powered off, and boots the system when the packet contains the
machine's MAC address.

The SSH feature connects to a host with [sshj](https://github.com/hierynomus/sshj)
and executes `sudo poweroff`. It supports both password authentication and
private-key authentication (keys can be imported from a file).

## Requirements

- Android 8.1 (API 27) or newer.
- The phone and the target computer must be on the same local network
  (or reachable over a correctly configured VPN).
- Wake-on-LAN must be enabled in the target computer's BIOS/UEFI and network
  adapter settings.
- For SSH shutdown, the remote user needs permission to run `sudo poweroff`
  (passwordless `sudo` recommended, since the app does not feed a sudo
  password into the command).

## How to use

### Wake-on-LAN (WOL tab)

1. Tap the **+** floating action button and choose the device icon.
2. Fill in the dialog:
   - **Device Name** – any label you like, e.g. `Office PC`.
   - **MAC Address** – the target machine's MAC, e.g. `AA:BB:CC:DD:EE:FF`
     (the field formats it for you as you type).
   - **Broadcast Address** – the broadcast address of your network, e.g.
     `192.168.1.255`.
   - **Port** – usually `9` (the app defaults to `9`; `7` is also offered).
3. Tap save. The device appears as a card on the home screen.
4. **Tap a card** to send the magic packet. **Long-press a card** to enter
   selection mode, then edit (single selection) or delete the selected cards.

### SSH shutdown (SSH tab)

1. Add an SSH host with the **+** button and the devices icon:
   - **Name**, **Username**, **Host**, **Port** (defaults to `22`).
   - Optionally pick a stored **private key**.
2. Tap a host card. If no password or key is stored, the app prompts for a
   password. It then connects over SSH and runs `sudo poweroff`.
3. Long-press to select cards for editing/deleting.

### SSH keys

1. Tap the **+** button and choose the key icon to open **Manage Keys**.
2. Import a key file through the system file picker and give it a title.
3. Keys are stored in a Room database and can be selected when adding an
   SSH host. Long-press key cards to delete them.

### Settings (Settings tab)

Choose the app theme: **System**, **Light**, or **Dark**. The choice is
persisted with DataStore Preferences.

## Building and running

This is a standard Gradle Android project (Gradle 9.4.1, AGP 9.2.1,
Kotlin 2.2.10).

```bash
# Build the debug APK
./gradlew assembleDebug

# Compile only the Kotlin sources (quick check)
./gradlew :app:compileDebugKotlin

# Install on a connected device or emulator
./gradlew installDebug
```

You can also open the project in Android Studio and run the `app`
configuration. The debug APK is written to
`app/build/outputs/apk/debug/`.

## Project structure

```
app/src/main/java/com/woofon/
├── MainActivity.kt                 # Entry point; applies the theme and shows AppNav
├── AppNav.kt                       # Navigation 3 back stack (main screen ↔ Manage Keys)
├── NavPage.kt                      # Scaffold: top bar, bottom tabs, FAB, selection actions
├── HomePage.kt                     # WOL list screen and its dialog wiring
├── SSHPage.kt                      # SSH host list, password prompt, shutdown trigger
├── SettingsPage.kt                 # Theme selection card and dialog
├── ManageKeysPage.kt               # Import / list / delete SSH keys
├── Previews.kt                     # Custom @PreviewScreen annotation
│
├── components/
│   ├── AddKeyDialog.kt             # Title input for an imported key
│   ├── DeviceCard.kt               # WOL device card
│   ├── DeviceDialog.kt             # Add / edit WOL device dialog
│   ├── KeyCard.kt                  # Key card
│   ├── MenuKeyCard.kt              # Key picker card
│   ├── PasswordDialog.kt           # Password prompt before SSH shutdown
│   ├── SSHCard.kt                  # SSH host card
│   ├── SSHDialog.kt                # Add / edit SSH host dialog
│   ├── SSHField.kt                 # SSH form text field
│   ├── SettingsCard.kt             # Settings row card
│   └── WoLField.kt                 # Text field with MAC formatting
│
├── data/
│   ├── preferences/
│   │   └── ThemePreferences.kt     # DataStore-backed theme preference
│   └── viewmodels/
│       ├── HomeViewModel.kt        # WOL device list, dialog state, validation
│       ├── MainViewModel.kt        # Current tab and theme state
│       ├── ManageKeysViewModel.kt  # Key list, import, delete
│       ├── SSHViewModel.kt         # SSH hosts, dialog/password state, key choice
│       ├── SettingsViewModel.kt    # Settings dialog state
│       ├── db/
│       │   ├── DeviceDB.kt         # Room database for WOL devices
│       │   ├── KeyDB.kt            # Room database for SSH keys
│       │   ├── sshDB.kt            # Room database for SSH hosts
│       │   └── dao/
│       │       ├── DeviceDao.kt
│       │       ├── KeyDao.kt
│       │       └── SSHDao.kt
│       └── models/
│           ├── DeviceModel.kt      # WOL device entity
│           ├── KeyModel.kt         # SSH key entity
│           └── SSHModel.kt         # SSH host entity
│
├── network/
│   ├── WakeOnLAN.kt                # Magic packet construction and UDP broadcast
│   └── ShutdownSSH.kt              # sshj connection and `sudo poweroff`
│
└── theme/
    ├── Theme.kt                    # Compose color schemes and WoofOnTheme
    └── Type.kt                     # Typography (Science Gothic font)

app/src/main/res/                   # Resources: launcher icons, strings, theme, font
app/src/main/keepRules/             # R8 keep rules
```

## Tech stack

**Platform & build**

- Kotlin 2.2.10, Gradle 9.4.1, Android Gradle Plugin 9.2.1
- `compileSdk` 37.1, `targetSdk` 36, `minSdk` 27
- KSP 2.3.4 (annotation processing for Room)
- Version catalog (`gradle/libs.versions.toml`)

**UI**

- Jetpack Compose with Material 3 (Compose BOM `2026.02.01`)
- `androidx.compose.material:material-icons-extended`
- AndroidX Activity Compose, Navigation 3 (`androidx.navigation3:navigation3-ui`)
- Compose tooling / previews

**Architecture & data**

- AndroidX Lifecycle (`lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose`)
- Kotlin Coroutines & `StateFlow` for UI state
- Room 2.8.5 (KSP compiler) for devices, hosts, and keys
- DataStore Preferences 1.3.0 for the theme setting

**Networking**

- `com.hierynomus:sshj` 0.41.1 for SSH
- BouncyCastle 1.84 (`bcprov`, `bcpkix`, `bcutil` JDK18ON) for key handling
- Java `DatagramSocket` for Wake-on-LAN UDP broadcasts

**Testing**

- JUnit 4, AndroidX Test JUnit, Espresso, Compose UI Test (example tests only)

## Notes and limitations

- The app sends a single magic packet; some machines may need it sent a few
  times before they wake.
- Wake-on-LAN only works within the local network (or over a correctly
  configured VPN); it will not work over the internet by default.
- SSH host-key verification is currently **disabled** (`HostKeyVerifier`
  accepts any key), so the connection is not protected against
  man-in-the-middle attacks. Do not use it on untrusted networks.
- SSH shutdown runs `sudo poweroff`; the remote account must be allowed to
  do this without an interactive sudo password.
- SSH keys and passwords are stored locally in Room without additional
  encryption.
