package com.example.studymate1v2;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;

public class HomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView textView = new TextView(this);
        textView.setText("Bienvenido a StudyMate 🚀");
        textView.setTextSize(22f);
        textView.setPadding(40, 80, 40, 40);
        setContentView(textView);
    }
}
