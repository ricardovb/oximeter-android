<h1 align="center">Oximeter for Android</h1>

<p align="center"><b>How much oxygen is there at your altitude?</b></p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/language-Java-ED8B00?logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/license-Apache%202.0-blue" alt="Apache 2.0">
</p>

<p align="center">
  <img src="docs/start.png" alt="Start screen" width="200">
  <img src="docs/locating.png" alt="Getting the altitude" width="200">
  <img src="docs/result.png" alt="Altitude and oxygen" width="200">
  <img src="docs/search.png" alt="Mountain search" width="200">
</p>

Android app designed by Ricardo Valles (RamLabs), 2016. It estimates, from your altitude, the share of
breathable oxygen compared with sea level.

**It is not a pulse oximeter and not a medical device.** It does not measure anything in your body.

## Features

- Altitude from your location, or typed by hand.
- Estimated oxygen percentage on a gauge, plus information about acute mountain sickness.
- Mountain search, powered by WorldSummits (that server is now closed, so the search no longer works).
- Share your results.

## Building

The build files are old and have not been build-tested since this export. You need your own
`app/google-services.json`; optionally set `YOUR_ADMOB_AD_UNIT_ID` and `YOUR_ANALYTICS_ID`.

## License

Apache License 2.0, see `LICENSE`. The license does not cover the app name and images, third-party names,
logos or libraries, or the altitude sickness text in `strings.xml`, which cites www.diariodelviajero.com.
