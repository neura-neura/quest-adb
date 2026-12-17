package app.questadb;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Adb.enable(this);
        try { startForegroundService(new Intent(this, AdbService.class)); } catch (Exception ignored) {}
        TextView t = new TextView(this);
        t.setText("Quest ADB is on. You can close this.");
        t.setTextSize(24);
        setContentView(t);
    }
}
