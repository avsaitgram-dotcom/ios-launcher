package com.example.winlocker

import android.app.admin.DeviceAdminReceiver

/**
 * Required stub receiver for the app to be set as Device Owner.
 * It doesn't need to do anything itself -- Lock Task Mode is
 * requested from MainActivity via startLockTask().
 */
class LockDeviceAdminReceiver : DeviceAdminReceiver()
