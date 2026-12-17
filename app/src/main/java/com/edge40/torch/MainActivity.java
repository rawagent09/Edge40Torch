package com.edge40.torch;

import android.app.Activity;
import android.content.ComponentName;
import android.graphics.Color;
import android.os.Bundle;
import android.service.quicksettings.TileService;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private SeekBar slider;
    private TextView valueText;
    private TextView statusText;
    private int level;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        level = TorchPrefs.getLevel(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Motorola Edge 40 Torch");
        title.setTextSize(24);
        title.setTextColor(Color.BLACK);

        valueText = new TextView(this);
        valueText.setTextSize(20);
        valueText.setTextColor(Color.BLACK);
        valueText.setPadding(0, 24, 0, 12);
        valueText.setText("Saved Brightness: " + level + " / 9");

        statusText = new TextView(this);
        statusText.setTextSize(14);
        statusText.setTextColor(Color.DKGRAY);
        statusText.setPadding(0, 0, 0, 24);
        statusText.setText("Status: Checking hardware...");

        slider = new SeekBar(this);
        slider.setMax(TorchPrefs.MAX_LEVEL - TorchPrefs.MIN_LEVEL);
        slider.setProgress(level - TorchPrefs.MIN_LEVEL);

        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int progress, boolean user) {
                level = progress + TorchPrefs.MIN_LEVEL;
                valueText.setText("Saved Brightness: " + level + " / 9");
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {}

            @Override
            public void onStopTrackingTouch(SeekBar s) {
                TorchPrefs.setLevel(MainActivity.this, level);
                applyBrightness(level);
            }
        });

        Button onBtn = new Button(this);
        onBtn.setText("TURN TORCH ON");
        onBtn.setOnClickListener(v -> {
            TorchPrefs.setLevel(MainActivity.this, level);
            applyBrightness(level);
        });

        Button offBtn = new Button(this);
        offBtn.setText("TURN TORCH OFF");
        offBtn.setOnClickListener(v -> applyBrightness(0));

        layout.addView(title);
        layout.addView(valueText);
        layout.addView(statusText);
        layout.addView(slider);
        layout.addView(onBtn);
        layout.addView(offBtn);

        setContentView(layout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHardwareStatus();
    }

    private void refreshHardwareStatus() {
        TorchExecutor.readBrightness((brightness, error) -> {
            if (error != null) {
                statusText.setText("Status: " + error);
            } else {
                statusText.setText(
                    brightness > 0
                        ? "Status: ON (hardware level " + brightness + ")"
                        : "Status: OFF"
                );
            }
        });
    }

    private void applyBrightness(int target) {
        TorchExecutor.setBrightness(target, (success, error) -> {
            if (success) {
                statusText.setText(
                    target > 0
                        ? "Status: ON (hardware level " + target + ")"
                        : "Status: OFF"
                );
                TileService.requestListeningState(
                    MainActivity.this,
                    new ComponentName(MainActivity.this, TorchTileService.class)
                );
            } else {
                statusText.setText("Error: " + error);
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
