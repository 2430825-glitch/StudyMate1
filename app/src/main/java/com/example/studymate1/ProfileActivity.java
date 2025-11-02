package com.tu_paquete.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.content.Intent;
import com.tu_paquete.R;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private Button btnCerrarSesion, btnCambiarContrasena;
    private TextView txtNombreUsuario, txtRol, txtCodigoClase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        btnBack = findViewById(R.id.btnBack);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);
        txtNombreUsuario = findViewById(R.id.txtNombreUsuario);
        txtRol = findViewById(R.id.txtRol);
        txtCodigoClase = findViewById(R.id.txtCodigoClase);

        // ← Botón volver a la pantalla anterior
        btnBack.setOnClickListener(v -> finish());

        // Botón cerrar sesión (volver al login)
        btnCerrarSesion.setOnClickListener(v -> {
            // Aquí pondremos el logout de Firebase
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Botón cambiar contraseña (abrir otra pantalla)
        btnCambiarContrasena.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });
    }
}
