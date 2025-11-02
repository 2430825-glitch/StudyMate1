package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginOptionsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_options);

        // Ajustar el header (status bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        // Referencias a elementos del layout
        ImageView btnBack = findViewById(R.id.btnBack);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);
        ImageButton btnGoogle = findViewById(R.id.btnGoogle);
        ImageButton btnMicrosoft = findViewById(R.id.btnMicrosoft);

        // Acción de regresar (volver a la pantalla anterior)
        btnBack.setOnClickListener(v -> finish());

        // Ir a pantalla de inicio de sesión
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginOptionsActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        // Ir a pantalla de registro
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginOptionsActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // (Opcional) Google y Microsoft: aún no implementado
        // Solo muestran un mensaje o log
        btnGoogle.setOnClickListener(v -> {
            // Aquí luego puedes agregar login con Google
            // Ejemplo: startGoogleSignIn();
        });

        btnMicrosoft.setOnClickListener(v -> {
            // Aquí luego puedes agregar login con Microsoft
            // Ejemplo: startMicrosoftSignIn();
        });
    }
}
