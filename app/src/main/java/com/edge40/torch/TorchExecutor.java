package com.edge40.torch;

import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class TorchExecutor {

    public static final String LED_PATH =
        "/sys/class/leds/mt6360_flash_ch1/brightness";

    private static final ExecutorService EXECUTOR =
        Executors.newSingleThreadExecutor();
    private static final Handler MAIN =
        new Handler(Looper.getMainLooper());

    public interface WriteCallback {
        void onResult(boolean success, String error);
    }

    public interface ReadCallback {
        void onResult(int brightness, String error);
    }

    private TorchExecutor() {}

    public static void setBrightness(int level, WriteCallback callback) {
        if (level < 0 || level > TorchPrefs.MAX_LEVEL) {
            postWrite(callback, false, "Level out of safe range (0-9)");
            return;
        }

        EXECUTOR.execute(() -> {
            try {
                Process p = new ProcessBuilder(
                    "su", "-c", "echo " + level + " > " + LED_PATH
                ).redirectErrorStream(true).start();

                String output = readAll(p);
                int exit = p.waitFor();

                if (exit == 0) {
                    postWrite(callback, true, null);
                } else {
                    String msg = output.isEmpty()
                        ? "Root denied or write failed (exit " + exit + ")"
                        : output;
                    postWrite(callback, false, msg);
                }
            } catch (Exception e) {
                postWrite(callback, false, "Root execution error: " + e.getMessage());
            }
        });
    }

    public static void readBrightness(ReadCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                Process p = new ProcessBuilder(
                    "su", "-c", "cat " + LED_PATH
                ).redirectErrorStream(true).start();

                String output = readAll(p).trim();
                int exit = p.waitFor();

                if (exit == 0 && !output.isEmpty()) {
                    int value = Integer.parseInt(output);
                    postRead(callback, value, null);
                } else {
                    String msg = output.isEmpty()
                        ? "Root denied or read failed (exit " + exit + ")"
                        : output;
                    postRead(callback, -1, msg);
                }
            } catch (Exception e) {
                postRead(callback, -1, "Read error: " + e.getMessage());
            }
        });
    }

    private static String readAll(Process p) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(
            new InputStreamReader(p.getInputStream()))
        ) {
            String line;
            while ((line = r.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString().trim();
    }

    private static void postWrite(WriteCallback cb, boolean ok, String err) {
        if (cb != null) {
            MAIN.post(() -> cb.onResult(ok, err));
        }
    }

    private static void postRead(ReadCallback cb, int val, String err) {
        if (cb != null) {
            MAIN.post(() -> cb.onResult(val, err));
        }
    }
}
