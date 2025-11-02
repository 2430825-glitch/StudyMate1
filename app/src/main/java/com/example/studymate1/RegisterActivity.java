package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private EditText editName, editLastName, editEmail, editPassword;
    private Button btnRegister;
    private ImageView btnBack;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Ajustar header (por si usas EdgeToEdge)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        // Referencias a las vistas
        editName = findViewById(R.id.editName);
        editLastName = findViewById(R.id.editLastName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        // Botón regresar
        btnBack.setOnClickListener(v -> finish());

        // Acción de registrar
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = editName.getText().toString().trim();
        String lastName = editLastName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        // Validaciones básicas
        if (TextUtils.isEmpty(name)) {
            editName.setError("Ingresa tu nombre");
            return;
        }
        if (TextUtils.isEmpty(lastName)) {
            editLastName.setError("Ingresa tu apellido");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            editEmail.setError("Ingresa tu correo electrónico");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            editPassword.setError("Ingresa una contraseña");
            return;
        }
        if (password.length() < 6) {
            editPassword.setError("La contraseña debe tener al menos 6 caracteres");
            return;
        }

        // Crear usuario en Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // ✅ Usuario creado correctamente
                        String userId = mAuth.getCurrentUser().getUid();

                        // Crear objeto de usuario
                        User user = new User(name, lastName, email);

                        // Guardar en Realtime Database
                        usersRef.child(userId).setValue(user)
                                .addOnCompleteListener(saveTask -> {
                                    if (saveTask.isSuccessful()) {
                                        Toast.makeText(RegisterActivity.this, "Registro exitoso", Toast.LENGTH_SHORT).show();

                                        // Redirigir al Login o Home
                                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Toast.makeText(RegisterActivity.this, "Error al guardar los datos", Toast.LENGTH_SHORT).show();
                                    }
                                });

                    } else {
                        // ❌ Error al registrar
                        Toast.makeText(RegisterActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Clase auxiliar para guardar los datos del usuario
    public static class User {
        public String name, lastName, email;

        public User() {
            // Constructor vacío requerido por Firebase
        }

        public User(String name, String lastName, String email) {
            this.name = name;
            this.lastName = lastName;
            this.email = email;
        }
    }
}
