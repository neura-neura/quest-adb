# Quest ADB v1.0

First public release.

- Re-enables wireless ADB on boot and keeps it on with a once-a-minute check,
  waiting for Wi-Fi and never fighting Quest OS while its
  network-confirmation dialog is pending.
- The owner confirms the network once in the headset ("always allow on this
  network"). The app confirms nothing on its own and never accepts a
  computer's RSA trust prompt.
- No network access, no telemetry, no third-party code.

One-time setup over USB:

```sh
adb install quest-adb.apk
adb shell pm grant app.questadb android.permission.WRITE_SECURE_SETTINGS
```

Wireless ADB grants shell access to authorized computers on your Wi-Fi.
Use it only on a network you trust.
