# Quest Nexus

A Kotlin Android companion app starter for Android phones and Meta Quest 2.

## Current working features
- Responsive native Android interface
- Local favorites
- OSC over UDP: chatbox messages and float avatar parameters
- Configurable OSC host and port
- GitHub Actions debug APK build

## Build in Termux
Install Termux from F-Droid or its official GitHub release, then:

```bash
pkg update -y && pkg upgrade -y
pkg install -y openjdk-17 gradle git
java -version
gradle --version
```

Clone your repository and build:

```bash
git clone https://github.com/YOUR_USERNAME/QuestNexus.git
cd QuestNexus
gradle assembleDebug
```

APK location:

`app/build/outputs/apk/debug/app-debug.apk`

Install on a connected Android device (USB debugging enabled):

```bash
pkg install -y android-tools
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

For Quest 2, enable Developer Mode and USB debugging, connect with ADB, then use the same `adb install` command. Alternatively download the APK from GitHub Actions and install it with a file manager.

## GitHub
Create an empty repository named `QuestNexus`, then:

```bash
git init
git add .
git commit -m "Initial Quest Nexus app"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/QuestNexus.git
git push -u origin main
```

GitHub Actions builds on every push. Open your repository > Actions > Build Quest Nexus APK > Artifacts.

## OSC setup
- Enable OSC in VRChat.
- For the app running on the Quest itself, use `127.0.0.1` and port `9000`.
- For the app running on your phone, use the Quest headset's local Wi-Fi IP and port `9000`.
- Keep both devices on the same Wi-Fi network.

## Important limitations
This is a working foundation, not a finished clone of VRC Nexus. Friend lists, world search, avatar discovery, authenticated account features, parameter discovery and preset import/export still need implementation. The current OSC UI sends chatbox and float parameter packets; VRChat must have OSC enabled and the parameter must exist on the avatar.
