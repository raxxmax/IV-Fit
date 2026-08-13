# IV Fit

IV Fit is a modern, beautifully designed fitness tracking application built entirely with Android's Jetpack Compose. It allows users to track their physical metrics (like Height and Weight) over time, calculate their Body Mass Index (BMI), and monitor their progress through interactive charts.

## 📱 Features

*   **Google Authentication:** Secure and seamless login using Firebase Google Sign-In.
*   **Profile Management:** Set up and manage your profile including age, gender, height, and weight.
*   **Custom UI Components:** Includes a custom-built, interactive `WheelPicker` for selecting height (Metric/Imperial) and weight intuitively.
*   **BMI Tracking:** Automatically calculates and categorizes your BMI based on the latest entered metrics.
*   **Progress Charts:** Interactive, scrollable line charts mapping your historical Weight, Height, and BMI using MPAndroidChart.
*   **Modern Aesthetics:** Designed with a sleek Dark Mode aesthetic, highlighted by vibrant Neon Green accents and smooth animations.

## 🛠️ Tech Stack

*   **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
*   **Language:** [Kotlin](https://kotlinlang.org/)
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Asynchronous Programming:** Kotlin Coroutines & Flow
*   **Local Database:** [Room](https://developer.android.com/training/data-storage/room)
*   **Authentication:** [Firebase Authentication](https://firebase.google.com/docs/auth) (Google Sign-In)
*   **Charting Library:** [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart)

## 🚀 Getting Started

To run this project locally, you will need to connect it to your own Firebase project.

### 1. Clone the repository
```bash
git clone https://github.com/raxxmax/IV-Fit.git
cd IV-Fit
```

### 2. Set up Firebase
1.  Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project.
2.  Register a new Android app in your Firebase project with the package name: `com.example.ivfit`.
3.  Enable **Google Sign-In** as a sign-in provider in the Firebase Authentication settings.
4.  Download the `google-services.json` file.
5.  Place the `google-services.json` file into the `app/` directory of the cloned repository.

> **Note:** The `google-services.json` file is ignored in `.gitignore` by default to protect API keys.

### 3. Build and Run
1.  Open the project in Android Studio.
2.  Sync the project with Gradle files.
3.  Run the app on an emulator or physical device.

## 📸 Screenshots

Here is a glimpse of the app in action:

| **Sign In** | **Dashboard** |
|:---:|:---:|
| ![Sign In Screen](screenshots/sign_in.jpg) | ![Dashboard / Home](screenshots/dashboard.jpg) |

| **Height Setup** | **Settings & Profiles** |
|:---:|:---:|
| ![Height Setup](screenshots/height_setup.jpg) | ![Settings Tab](screenshots/settings.jpg) |

## 📄 License
This project is licensed under the MIT License.
