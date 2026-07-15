<div align="center">

# 🎮 MazeRoller

### An accelerometer-controlled maze game for Android

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)

</div>

---

## 📖 About the Project

MazeRoller is an Android game in which the player guides a ball through a maze by tilting the device.

The game uses the phone's accelerometer to control movement and challenges the player to reach the goal without touching the maze walls.

This was developed collaboratively as a group project and is published here as part of my portfolio.

---

## 🎥 Gameplay

<p align="center">
  <img src="docs/screenshots/gameplay.gif" alt="MazeRoller gameplay" width="320">
</p>

> A gameplay GIF and additional screenshots will be added after the public build is finalized.

---

## 🕹️ How to Play

1. Select a level.
2. Tilt the phone to move the ball.
3. Avoid touching the walls.
4. Reach the goal as quickly as possible.
5. Try to improve the saved best time.

---

## ✨ Main Features

- Motion controls using the accelerometer
- Custom maze rendering
- Multiple playable levels
- Level-selection screen
- Best-time tracking for each level
- Animated main screen
- Win and game-over dialogs
- Local score persistence

---

## 🛠️ Tech Stack

| Area | Technologies |
|---|---|
| Language | Java |
| Platform | Android |
| User interface | Activities, custom `View` rendering |
| Sensors | Android `SensorManager` |
| Media | `MediaPlayer`, `VideoView` |
| Build system | Gradle with Kotlin DSL |

---

## 📋 Requirements

- Android Studio
- Android SDK
- JDK compatible with the configured Android Gradle Plugin
- Physical Android device with an accelerometer, recommended

The Android emulator may provide limited or simulated sensor behaviour.

---

## ⚙️ Build and Run

Clone the repository:

```bash
git clone https://github.com/dyzern/maze-roller-android.git
cd maze-roller-android
```

Build the debug APK:

```bash
./gradlew assembleDebug
```

Alternatively:

1. Open the project in Android Studio.
2. Connect an Android device.
3. Select the application configuration.
4. Press **Run**.

---

## 🖼️ Assets and Licensing

Visual assets used in the public repository are included for demonstration purposes.

The original academic build used a commercial music track. That track is not included in this repository due to copyright restrictions.

Any replacement audio added to the public version must have a compatible licence, such as CC0 or another royalty-free licence that permits redistribution.

---

## ⚠️ Known Limitations

- The original win-screen music is not included.
- Motion controls are best experienced on a physical device.
- The current number of levels is limited.
- Automated UI and gameplay tests have not yet been implemented.

---

## 🚀 Future Improvements

- Add more maze levels
- Add a global scoreboard
- Add difficulty settings
- Add sound and music controls
- Replace all assets with clearly documented licensed alternatives
- Improve accessibility and visual feedback
- Add automated UI tests

---

## 🤝 Project Context

This was developed collaboratively as a group project.

Personal information about the other participants has been removed from the public repository. The repository does not claim that the complete project was developed individually.

---

## 👤 Portfolio Owner

**Ruben Gonçalves**