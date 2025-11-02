package com.example.studymate1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;

public class LoginOptionsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Button btnLogin, btnRegister;
    private ImageButton btnGoogle, btnMicrosoft;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_options);

        // Referencias
        btnBack = findViewById(R.id.btnBack);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnMicrosoft = findViewById(R.id.btnMicrosoft);

        // Volver al inicio (WelcomeActivity)
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(LoginOptionsActivity.this, WelcomeActivity.class);
            startActivity(intent);
            finish();
        });

        // Ir a LoginActivity
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginOptionsActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        // Ir a RegisterActivity
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginOptionsActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Google y Microsoft (aún sin lógica)
        btnGoogle.setOnClickListener(v ->
                // Aquí luego añadiremos la autenticación con Google
                // Por ahora solo mostramos un mensaje
                android.widget.Toast.makeText(this, "Iniciar con Google (próximamente)", android.widget.Toast.LENGTH_SHORT).show()
        );

        btnMicrosoft.setOnClickListener(v ->
                android.widget.Toast.makeText(this, "Iniciar con Microsoft (próximamente)", android.widget.Toast.LENGTH_SHORT).show()
        );
    }
}
