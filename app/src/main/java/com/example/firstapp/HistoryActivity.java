package com.example.firstapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        CalendarView calendar = findViewById(R.id.historyCalendar);
        TextView logText = findViewById(R.id.historyLogText);
        SharedPreferences prefs = getSharedPreferences("LeftOverCookPrefs", MODE_PRIVATE);

        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String date = dayOfMonth + "/" + (month + 1) + "/" + year;
            String log = prefs.getString("Log_" + date, "No meal recorded for this date.");
            logText.setText("Date: " + date + "\n" + log);
        });
    }
}