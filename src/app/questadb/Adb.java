package app.questadb;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;

/**
 * Re-enables wireless ADB on the owner's headset without fighting the system.
 *
 * On Quest 2, setting adb_wifi_enabled=1 on a network that has not been
 * confirmed yet makes Quest OS revert it to 0 and open its wireless-debugging
 * dialog. Reacting to every change with an observer creates a write loop, so
 * this makes at most one attempt per interval and lets the owner confirm the
 * network in the headset ("always allow on this network").
 */
final class Adb {
    static final String TAG = "QuestADB";
    private static final long MIN_INTERVAL_MS = 45000;
    private static long lastAttempt = 0;

    static synchronized void enable(Context c) {
        try {
            if (Settings.Global.getInt(c.getContentResolver(), "adb_enabled", 0) != 1)
                Settings.Global.putInt(c.getContentResolver(), "adb_enabled", 1);
            if (Settings.Global.getInt(c.getContentResolver(), "adb_wifi_enabled", 0) == 1)
                return;
            if (!wifiConnected(c)) return;
            long now = SystemClock.elapsedRealtime();
            if (lastAttempt != 0 && now - lastAttempt < MIN_INTERVAL_MS) return;
            lastAttempt = now;
            Settings.Global.putInt(c.getContentResolver(), "adb_wifi_enabled", 1);
            Log.i(TAG, "adb_wifi_enabled=1 (one attempt; Quest may ask to confirm the network)");
        } catch (Exception e) {
            Log.w(TAG, "cannot set setting: " + e);
        }
    }

    private static boolean wifiConnected(Context c) {
        try {
            ConnectivityManager cm = c.getSystemService(ConnectivityManager.class);
            if (cm == null) return true;
            for (Network n : cm.getAllNetworks()) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(n);
                if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))
                    return true;
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }
}
