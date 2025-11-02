package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btnMenu;
    private Button btnCambiarContrasena, btnCerrarSesion;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Referencias UI
        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);
        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // Abrir/cerrar menú lateral
        btnMenu.setOnClickListener(v -> {
            View menuView = findViewById(R.id.menuLateral);
            if (drawerLayout.isDrawerOpen(menuView)) {
                drawerLayout.closeDrawer(menuView);
            } else {
                drawerLayout.openDrawer(menuView);
            }
        });

        // Botón: cambiar contraseña
        btnCambiarContrasena.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });

        // Botón: cerrar sesión
        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // Evita que vuelva al Main
        });
    }
}
