package com.example.studymate1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etLastName, etEmail, etPassword;
    private Button btnRegister;
    private ImageButton btnBack;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef, groupsRef;

    private String role, groupCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inicializar vistas
        etName = findViewById(R.id.editName);
        etLastName = findViewById(R.id.editLastName);
        etEmail = findViewById(R.id.editEmail);
        etPassword = findViewById(R.id.editPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("users");
        groupsRef = FirebaseDatabase.getInstance().getReference("groups");

        // Obtener rol y código de grupo desde la actividad anterior
        role = getIntent().getStringExtra(WelcomeActivity.EXTRA_ROLE);
        groupCode = getIntent().getStringExtra(WelcomeActivity.EXTRA_GROUP_CODE);

        btnBack.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (name.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear usuario en Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(this, "Error al registrar usuario: " +
                                (task.getException() != null ? task.getException().getMessage() : ""), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    if (firebaseUser == null) return;

                    String uid = firebaseUser.getUid();
                    // Si es jefe, asignamos el groupCode; si es compañero, null por ahora
                    User newUser = new User(name, lastName, email, role, role.equals("jefe") ? groupCode : null);

                    dbRef.child(uid).setValue(newUser).addOnCompleteListener(userTask -> {
                        if (!userTask.isSuccessful()) {
                            Toast.makeText(this, "Error al guardar usuario", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Flujo según rol
                        if ("jefe".equals(role)) {
                            // Crear grupo automáticamente en Firebase
                            groupsRef.child(groupCode).child("members").child(uid).setValue(true);
                            Intent i = new Intent(RegisterActivity.this, GroupLeaderMainActivity.class);
                            i.putExtra("codigoClase", groupCode);
                            startActivity(i);
                            finish();
                        } else {
                            // Compañero → ir a JoinClassActivity
                            Intent i = new Intent(RegisterActivity.this, JoinClassActivity.class);
                            startActivity(i);
                            finish();
                        }
                    });

                    // Guardar email y contraseña en SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
                    prefs.edit()
                         .putString("email", email)
                         .putString("password", password) // o hash(password)
                         .apply();
                });
    }
}
