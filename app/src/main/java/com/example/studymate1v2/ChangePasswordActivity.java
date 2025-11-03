package com.example.studymate1v2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etActual, etNueva, etConfirmar;
    private Button btnCambiar;
    private ImageView btnBack;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        // Vistas
        etActual = findViewById(R.id.etActual);
        etNueva = findViewById(R.id.etNueva);
        etConfirmar = findViewById(R.id.etConfirmar);
        btnCambiar = findViewById(R.id.btnCambiar);
        btnBack = findViewById(R.id.btnBack);

        // Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Acción de retroceso
        btnBack.setOnClickListener(v -> finish());

        // Cambio de contraseña
        btnCambiar.setOnClickListener(v -> {
            String actual = etActual.getText().toString().trim();
            String nueva = etNueva.getText().toString().trim();
            String confirmar = etConfirmar.getText().toString().trim();

            if (actual.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!nueva.equals(confirmar)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser user = mAuth.getCurrentUser();
            if (user == null) {
                Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show();
                return;
            }

            String email = user.getEmail();
            if (email == null) {
                Toast.makeText(this, "Error: correo no encontrado", Toast.LENGTH_SHORT).show();
                return;
            }

            // Reautenticación
            com.google.firebase.auth.AuthCredential credential =
                    com.google.firebase.auth.EmailAuthProvider.getCredential(email, actual);

            user.reauthenticate(credential).addOnCompleteListener(authTask -> {
                if (!authTask.isSuccessful()) {
                    Toast.makeText(this, "Contraseña actual incorrecta", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Actualizar contraseña
                user.updatePassword(nueva).addOnCompleteListener(passTask -> {
                    if (passTask.isSuccessful()) {
                        Toast.makeText(this, "Contraseña cambiada exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al cambiar contraseña: " +
                                        (passTask.getException() != null ? passTask.getException().getMessage() : ""),
                                Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });
    }
}
