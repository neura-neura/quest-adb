package app.questadb;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
public class AdbService extends Service {
    private final Handler handler = new Handler(Looper.getMainLooper());
    // No ContentObserver on purpose: Quest OS reverts adb_wifi_enabled to 0
    // while its network dialog is pending, and re-setting it on every change
    // creates a loop. One check per minute is enough.
    private final Runnable periodic = new Runnable() {
        @Override public void run() {
            Adb.enable(AdbService.this);
            handler.postDelayed(this, 60000);
        }
    };
    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("questadb", "Quest ADB", NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, "questadb")
                .setContentTitle("Quest ADB")
                .setContentText("Wireless ADB on")
                .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
                .build();
        startForeground(1, n);
        handler.post(periodic);
    }
    @Override public int onStartCommand(Intent i, int flags, int id) {
        Adb.enable(this);
        return START_STICKY;
    }
    @Override public void onDestroy() {
        handler.removeCallbacks(periodic);
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
