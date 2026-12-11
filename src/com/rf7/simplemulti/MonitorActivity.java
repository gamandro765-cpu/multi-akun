package com.rf7.simplemulti;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Locale;

/** Layar Monitor: bar RAM dan penyimpanan internal HP. */
public class MonitorActivity extends Activity {
    private ProgressBar ramBar;
    private ProgressBar storageBar;
    private TextView ramText;
    private TextView storageText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitor);
        ramBar = findViewById(R.id.monitor_ram_bar);
        storageBar = findViewById(R.id.monitor_storage_bar);
        ramText = findViewById(R.id.monitor_ram_text);
        storageText = findViewById(R.id.monitor_storage_text);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshMonitor();
    }

    /** Baca RAM dan penyimpanan internal, tampilkan di bar Monitor. */
    private void refreshMonitor() {
        // RAM: total dari ActivityManager.MemoryInfo, terpakai = total - tersedia.
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long totalRam = mi.totalMem;
        long usedRam = totalRam - mi.availMem;
        int ramPct = totalRam > 0 ? (int) (usedRam * 100 / totalRam) : 0;
        ramBar.setProgress(ramPct);
        ramText.setText(formatSize(usedRam) + " dari " + formatSize(totalRam)
                + " (" + ramPct + "%)");

        // Penyimpanan internal: StatFs pada direktori data internal.
        StatFs sf = new StatFs(Environment.getDataDirectory().getPath());
        long blockSize = sf.getBlockSizeLong();
        long totalStorage = sf.getBlockCountLong() * blockSize;
        long availStorage = sf.getAvailableBlocksLong() * blockSize;
        long usedStorage = totalStorage - availStorage;
        int storagePct = totalStorage > 0 ? (int) (usedStorage * 100 / totalStorage) : 0;
        storageBar.setProgress(storagePct);
        storageText.setText(formatSize(usedStorage) + " dari " + formatSize(totalStorage)
                + " (" + storagePct + "%)");
    }

    /** Format ukuran jadi "1,5 GB", "850 MB", atau "512 KB" (koma ala Indonesia). */
    private static String formatSize(long bytes) {
        Locale id = new Locale("id", "ID");
        if (bytes >= 1024L * 1024L * 1024L) {
            return String.format(id, "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        } else if (bytes >= 1024L * 1024L) {
            return String.format(id, "%.0f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format(id, "%.0f KB", bytes / 1024.0);
        }
    }
}
