package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        // Ajustar padding del header (para status bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        // Referencias a botones
        Button btnCompanion = findViewById(R.id.btnCompanion);
        Button btnGroupLeader = findViewById(R.id.btnGroupLeader);

        // Acciones al presionar los botones
        btnCompanion.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginOptionsActivity.class);
            // Puedes enviar datos si más adelante se necesita distinguir roles:
            // intent.putExtra("role", "companion");
            startActivity(intent);
        });

        btnGroupLeader.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginOptionsActivity.class);
            // intent.putExtra("role", "leader");
            startActivity(intent);
        });
    }
}

