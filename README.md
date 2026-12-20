# Lifts Calculator v0.1

For calculating and splitting travel costs.

A small native Android app (Kotlin and Jetpack Compose). Enter a one-way distance in kilometres, choose one-way or return, set your fuel consumption in L/100 km and fuel price in €/L, and split the estimated fuel and extra charges between passengers and optionally the driver.

The calculation is fuel litres = total km × L/100 km ÷ 100. Fuel cost is litres × price per litre. Extra costs are entered for the whole trip. Total cents are distributed evenly, with leftover cents allocated to individual shares so they sum exactly. Fuel settings are remembered locally. No account, maps API, network access or live fuel prices are required.

## Try it
Open the Actions tab and download the latest successful **Lifts-Calculator-v0.1** artifact. Extract the APK and install it on Android 8 or later. This is a debug build for testing.

## Development
Open this project in Android Studio with JDK 17, Android SDK 35 and Gradle 8.11.1. Run `gradle :app:testDebugUnitTest :app:assembleDebug` or use the included GitHub Actions workflow.

Example fuel settings are editable estimates, not live price data. No vehicle depreciation or maintenance cost is included.
