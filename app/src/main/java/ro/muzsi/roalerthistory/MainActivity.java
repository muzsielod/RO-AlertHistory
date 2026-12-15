package ro.muzsi.roalerthistory;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Opens Android's native Cell Broadcast history without reading or copying alerts.
 * If the OEM build blocks the component, the fallback explains what was detected.
 */
public class MainActivity extends Activity {
    private static final String CELL_BROADCAST_PACKAGE = "com.android.cellbroadcastreceiver";
    private static final String HISTORY_ACTIVITY =
            "com.android.cellbroadcastreceiver.CellBroadcastListActivity";
    private static final String IMPLICIT_HISTORY_ACTION = Intent.ACTION_MAIN;

    private String lastLaunchFailure = "Not attempted";
    private String packageDiagnostics = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        openNativeHistory();
    }

    private void openNativeHistory() {
        inspectCellBroadcastInstallation();

        // Route 1: the explicit component documented by the Android Open Source Project.
        Intent explicit = new Intent(Intent.ACTION_MAIN);
        explicit.addCategory(Intent.CATEGORY_DEFAULT);
        explicit.setComponent(new ComponentName(CELL_BROADCAST_PACKAGE, HISTORY_ACTIVITY));
        try {
            startActivity(explicit);
            finish();
            return;
        } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException e) {
            lastLaunchFailure = "Explicit component: " + describeException(e);
        }

        // Route 2: resolve the same documented MAIN/DEFAULT entry point within the package.
        Intent implicit = new Intent(IMPLICIT_HISTORY_ACTION);
        implicit.addCategory(Intent.CATEGORY_DEFAULT);
        implicit.setPackage(CELL_BROADCAST_PACKAGE);
        try {
            startActivity(implicit);
            finish();
            return;
        } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException e) {
            lastLaunchFailure += "\nImplicit package launch: " + describeException(e);
        }

        showFallbackScreen();
    }

    private void inspectCellBroadcastInstallation() {
        StringBuilder report = new StringBuilder();
        PackageManager pm = getPackageManager();
        try {
            PackageInfo packageInfo = pm.getPackageInfo(
                    CELL_BROADCAST_PACKAGE,
                    PackageManager.GET_ACTIVITIES | PackageManager.GET_DISABLED_COMPONENTS);
            report.append("Package: installed");
            report.append("\nVersion: ").append(packageInfo.versionName == null
                    ? "unknown" : packageInfo.versionName);
            report.append("\nActivities declared: ")
                    .append(packageInfo.activities == null ? 0 : packageInfo.activities.length);
            if (packageInfo.activities != null) {
                for (ActivityInfo activity : packageInfo.activities) {
                    report.append("\\n - ").append(activity.name)
                            .append(" [exported=").append(activity.exported)
                            .append(", enabled=").append(activity.enabled)
                            .append(", target=").append(activity.targetActivity == null
                                    ? "none" : activity.targetActivity)
                            .append("]");
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            report.append("Package: not found (").append(CELL_BROADCAST_PACKAGE).append(")");
            packageDiagnostics = report.toString();
            return;
        }

        try {
            ActivityInfo info = pm.getActivityInfo(
                    new ComponentName(CELL_BROADCAST_PACKAGE, HISTORY_ACTIVITY), 0);
            report.append("\nHistory activity: found");
            report.append("\nExported: ").append(info.exported);
            report.append("\nEnabled: ").append(info.enabled);
        } catch (PackageManager.NameNotFoundException | SecurityException e) {
            report.append("\nHistory activity: not visible or not found");
            report.append("\nInspection error: ").append(describeException(e));
        }
        packageDiagnostics = report.toString();
    }

    private void showFallbackScreen() {
        int pad = dp(22);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, pad, pad, pad);
        content.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(R.string.fallback_title);
        title.setTextSize(23);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(title, matchWrap());

        TextView explanation = new TextView(this);
        explanation.setText(R.string.fallback_message);
        explanation.setTextSize(15);
        LinearLayout.LayoutParams explanationParams = matchWrap();
        explanationParams.topMargin = dp(12);
        content.addView(explanation, explanationParams);

        TextView diagnostics = new TextView(this);
        diagnostics.setText(packageDiagnostics + "\n\n" + lastLaunchFailure);
        diagnostics.setTextSize(12);
        diagnostics.setTextIsSelectable(true);
        LinearLayout.LayoutParams diagnosticParams = matchWrap();
        diagnosticParams.topMargin = dp(18);
        content.addView(diagnostics, diagnosticParams);

        Button retry = new Button(this);
        retry.setText(R.string.retry_history);
        retry.setOnClickListener(v -> openNativeHistory());
        LinearLayout.LayoutParams retryParams = matchWrap();
        retryParams.topMargin = dp(18);
        content.addView(retry, retryParams);

        Button copy = new Button(this);
        copy.setText(R.string.copy_diagnostics);
        copy.setOnClickListener(v -> copyDiagnostics());
        content.addView(copy, matchWrap());

        Button settings = new Button(this);
        settings.setText(R.string.open_settings);
        settings.setOnClickListener(v -> openSystemSettings());
        content.addView(settings, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void copyDiagnostics() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            String report = "RO-Alert History diagnostics\n"
                    + packageDiagnostics + "\n\n" + lastLaunchFailure;
            clipboard.setPrimaryClip(ClipData.newPlainText("RO-Alert diagnostics", report));
        }
    }

    private void openSystemSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // Keep the diagnostic screen visible if the system Settings app cannot be opened.
        }
    }

    private String describeException(Exception e) {
        String message = e.getMessage();
        return e.getClass().getSimpleName()
                + (message == null || message.trim().isEmpty() ? "" : ": " + message);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
