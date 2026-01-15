# Smart Expense Pro - HCI Mobile App

An Android expense tracking application built with modern UI/UX principles and Human-Computer Interaction (HCI) best practices.

## 📱 About

Smart Expense Pro is a mobile application designed to help users manage their expenses efficiently with an intuitive and user-friendly interface. The app focuses on delivering an excellent user experience through thoughtful design and seamless interactions.

## ✨ Features

- **Expense Tracking**: Record and categorize your expenses
- **User Authentication**: Secure login with Firebase Authentication
- **Cloud Storage**: Data synchronization with Firebase Firestore
- **Material Design 3**: Modern UI following Google's Material Design guidelines
- **Responsive Layout**: Optimized for various screen sizes
- **Offline Support**: Access your data even without an internet connection

## 🛠️ Built With

- **Language**: Java
- **Build System**: Gradle (Kotlin DSL)
- **UI Framework**: Material Design 3
- **Backend Services**: Firebase (Authentication & Firestore)
- **Minimum SDK**: Android 7.0 (API 24)
- **Target SDK**: Android 14 (API 36)

## 📋 Prerequisites

Before you begin, ensure you have:
- Android Studio (latest version recommended)
- JDK 11 or higher
- Firebase account (for backend services)
- Gradle 8.x

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Dinidu2003/HCI-Mobile-App.git
cd HCI-Mobile-App
```

### 2. Firebase Setup

1. Create a new Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app to your Firebase project
3. Download the `google-services.json` file
4. Place it in the `app/` directory

### 3. Build and Run

1. Open the project in Android Studio
2. Sync Gradle files
3. Connect an Android device or start an emulator
4. Click "Run" or use:
   ```bash
   ./gradlew assembleDebug
   ```

## 📦 Dependencies

- **AndroidX Libraries**: AppCompat, Material, ConstraintLayout, RecyclerView
- **Firebase BOM**: 32.7.0
  - Firebase Firestore
  - Firebase Authentication
- **Networking**: OkHttp 4.12.0

## 🏗️ Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/smartexpensepro/
│   │   │   └── MainActivity.java
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── drawable/
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   ├── test/
│   └── androidTest/
└── build.gradle.kts
```

## 🔐 Permissions

The app requires the following permissions:
- `INTERNET` - For Firebase connectivity
- `ACCESS_NETWORK_STATE` - To check network availability

## 🧪 Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumentation tests:
```bash
./gradlew connectedAndroidTest
```

## 📱 Supported Devices

- **Minimum**: Android 7.0 (Nougat)
- **Orientation**: Portrait mode
- **Screen Sizes**: All sizes supported

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is developed as part of an HCI (Human-Computer Interaction) course.

## 👥 Authors

- **Dinidu2003** - [GitHub Profile](https://github.com/Dinidu2003)

## 📞 Contact

For questions or feedback, please open an issue in this repository.

## 🙏 Acknowledgments

- Material Design 3 guidelines
- Firebase documentation
- Android developer community

---

**Note**: Make sure to configure your Firebase project correctly before running the app. See the [Firebase Setup Guide](app/README_FIREBASE.md) for detailed instructions.
