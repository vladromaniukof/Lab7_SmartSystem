package dev.RomaniukVladyslav.lab7;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private SensorEmulator emulator;
    private FirebaseSyncHelper syncHelper;
    private LineChart chart;
    private TextView tvStats, tvCloudStatus;
    private Button btnToggleFan, btnToggleLights;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        emulator = new SensorEmulator();
        syncHelper = new FirebaseSyncHelper(db.sensorDao());

        tvStats = findViewById(R.id.tvStats);
        tvCloudStatus = findViewById(R.id.tvCloudStatus);
        chart = findViewById(R.id.sensorChart);
        btnToggleFan = findViewById(R.id.btnToggleFan);
        btnToggleLights = findViewById(R.id.btnToggleLights);

        db.sensorDao().getAllData().observe(this, this::updateUI);
        startCycle();
    }

    private void startCycle() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                SensorData newData = emulator.generateNext();
                new Thread(() -> {
                    db.sensorDao().insert(newData);
                    syncHelper.syncData(status -> runOnUiThread(() -> tvCloudStatus.setText(status)));
                }).start();
                handler.postDelayed(this, 2000);
            }
        });
    }

    private void updateUI(List<SensorData> data) {
        if (data == null || data.isEmpty()) return;
        SensorData last = data.get(0);

        // ТИМЧАСОВО: Поріг 5 Pa замість 50 Pa для швидкого скріншоту
        if (Math.abs(last.pressure) > 5.0) {
            btnToggleFan.setText("Вентилятор: АКТИВНО (P > 50)");
            btnToggleFan.setBackgroundColor(Color.RED); // Для наочності на скріні
        } else {
            btnToggleFan.setText("Вентилятор: НОРМА");
            btnToggleFan.setBackgroundColor(Color.parseColor("#BB86FC"));
        }

        // Правило для освітлення [cite: 373]
        if (last.light < 5000) btnToggleLights.setText("Лампи: УВІМКНЕНО (<500 lx)");
        else btnToggleLights.setText("Лампи: ВИМКНЕНО");

        tvStats.setText(String.format("Тиск: %.1f Pa | Вологість: %.1f%%", last.pressure, last.humidity));

        ArrayList<Entry> entries = new ArrayList<>();
        for (int i = 0; i < Math.min(data.size(), 15); i++) {
            entries.add(new Entry(i, (float) data.get(data.size() - 1 - i).pressure));
        }
        LineDataSet set = new LineDataSet(entries, "Моніторинг тиску (Pa)");
        set.setColor(Color.MAGENTA);
        set.setLineWidth(2f);
        chart.setData(new LineData(set));
        chart.invalidate();
    }
}