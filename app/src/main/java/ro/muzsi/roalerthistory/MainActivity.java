package ro.muzsi.roalerthistory;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * A privacy-minimal launcher for Android's built-in Cell Broadcast history.
 * It does not read, copy, or store emergency-alert messages.
 */
public class MainActivity extends Activity {
    private static final String CELL_BROADCAST_PACKAGE = "com.android.cellbroadcastreceiver";
    private static final String CELL_BROADCAST_HISTORY_ACTIVITY =
            "com.android.cellbroadcastreceiver.CellBroadcastListActivity";
    private static final String WIRELESS_ALERT_SETTINGS_ACTION =
            "android.settings.WIRELESS_EMERGENCY_ALERT_SETTINGS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        openNativeHistory();
    }

    private void openNativeHistory() {
        Intent historyIntent = new Intent();
        historyIntent.setComponent(new ComponentName(
                CELL_BROADCAST_PACKAGE,
                CELL_BROADCAST_HISTORY_ACTIVITY));
        historyIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(historyIntent);
            finish();
            return;
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // Some OEM builds rename, disable, or restrict the AOSP activity.
        }

        showFallbackScreen();
    }

    private void showFallbackScreen() {
        int pad = dp(24);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, pad, pad, pad);
        content.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(R.string.fallback_title);
        title.setTextSize(24);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView explanation = new TextView(this);
        explanation.setText(R.string.fallback_message);
        explanation.setTextSize(16);
        LinearLayout.LayoutParams explanationParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        explanationParams.topMargin = dp(14);
        content.addView(explanation, explanationParams);

        Button wirelessSettings = new Button(this);
        wirelessSettings.setText(R.string.open_wireless_settings);
        wirelessSettings.setOnClickListener(v -> openWirelessAlertSettings());
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = dp(24);
        content.addView(wirelessSettings, buttonParams);

        Button generalSettings = new Button(this);
        generalSettings.setText(R.string.open_settings);
        generalSettings.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (ActivityNotFoundException ignored) {
                // The device always has a Settings app on normal Android builds.
            }
        });
        content.addView(generalSettings, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
    }

    private void openWirelessAlertSettings() {
        Intent intent = new Intent(WIRELESS_ALERT_SETTINGS_ACTION);
        try {
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        } catch (ActivityNotFoundException | SecurityException ignored) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
