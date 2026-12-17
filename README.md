# Quest ADB

A minimal app that re-enables wireless ADB on your own Meta Quest after a
reboot, so you do not need a USB cable every time you want to connect.

## How it works

- On boot, and then once a minute from a foreground service, it sets
  `adb_enabled=1` and `adb_wifi_enabled=1`, waiting for Wi-Fi first.
- It deliberately does not use a settings observer: Quest OS reverts
  `adb_wifi_enabled` to 0 while its network-confirmation dialog is pending,
  and re-setting it on every change creates a write loop. One attempt per
  interval is enough.
- It does not confirm any dialog for you. The first time on a network, Quest
  shows its wireless-debugging dialog; choose "always allow on this network"
  in the headset. It also never accepts a computer's RSA trust prompt.
- No network access, no telemetry, no third-party code.

## Setup (one time, over USB)

```sh
adb install quest-adb.apk
adb shell pm grant app.questadb android.permission.WRITE_SECURE_SETTINGS
```

Then open the app once on the headset. After that, on each boot it turns
wireless ADB back on by itself. Find the headset with `adb mdns services`
(the wireless-debugging port can change) and connect with
`adb connect <ip:port>`.

## Security note

Wireless ADB gives anyone on your Wi-Fi who is authorized full shell access
to the headset. Only use this on a network you trust, and uninstall the app
or turn off developer mode when you no longer need it.

## Build

Plain Android SDK tools, no Gradle: `javac` + `d8` + `aapt2` + `zipalign` +
`apksigner`.
