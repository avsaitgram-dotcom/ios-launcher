# Winlocker (honest focus-lock app)

Fullscreen lock screen for Android. Password **1234** always really unlocks
and really exits the app — there is no fake-unlock, no hidden persistent
lock. Volume and brightness are pushed to max on launch and restored on
unlock.

## Basic install (no Home-button blocking)

1. Open the `winlocker` folder in Android Studio.
2. Let Gradle sync.
3. Run ▶ on your phone or emulator.

Back button is disabled while locked. Home/Recents will still work normally
(ordinary Android apps cannot block those) unless you do the Device Owner
step below.

## Optional: also block Home / Recents (Lock Task Mode)

This uses Android's official kiosk-mode mechanism (the same one used by
point-of-sale and classroom devices), not a hack. It requires your phone to
have **no Google account / no other device admin app** active, because
Device Owner can only be set on a device that has never been provisioned
with an account (or after a factory reset).

1. Install the app normally (`adb install app-debug.apk` or Run ▶ from
   Android Studio) but do **not** sign into a Google account on the device
   yet, or remove all accounts first (Settings → Accounts → remove each one).
2. From a computer with `adb` and the phone connected (USB debugging on):

   ```
   adb shell dpm set-device-owner com.example.winlocker/.LockDeviceAdminReceiver
   ```

3. Launch the app. It will now also block Home and Recents, and the only
   way out is the password screen (1234).
4. To remove Device Owner later (e.g. to uninstall or change the password):

   ```
   adb shell dpm remove-active-admin com.example.winlocker/.LockDeviceAdminReceiver
   ```

If you skip this step, the app still works as a simple, honest lock screen —
it just won't be able to block Home/Recents, which is a normal Android
restriction for regular apps.
