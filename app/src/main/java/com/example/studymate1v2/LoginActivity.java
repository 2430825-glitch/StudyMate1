package com.example.studymate1v2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ImageView btnBack;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;

    private String role, groupCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.editEmail);
        etPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnBack = findViewById(R.id.btnBack);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("users");

        // Obtener rol y código desde la pantalla anterior
        role = getIntent().getStringExtra(WelcomeActivity.EXTRA_ROLE);
        groupCode = getIntent().getStringExtra(WelcomeActivity.EXTRA_GROUP_CODE);

        btnBack.setOnClickListener(v -> finish());
        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(this, "Error al iniciar sesión: " +
                                        (task.getException() != null ? task.getException().getMessage() : ""),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) checkUserRole(user.getUid());
                });
    }

    private void checkUserRole(String uid) {
        dbRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(LoginActivity.this, "Usuario no encontrado", Toast.LENGTH_SHORT).show();
                    return;
                }

                String userRole = snapshot.child("role").getValue(String.class);
                String userGroupCode = snapshot.child("groupCode").getValue(String.class);

                if ("jefe".equals(userRole)) {
                    // Jefe → directo al panel de jefe
                    Intent i = new Intent(LoginActivity.this, GroupLeaderMainActivity.class);
                    i.putExtra("codigoClase", userGroupCode);
                    startActivity(i);
                    finish();
                } else if ("companion".equals(userRole)) {
                    // Compañero → revisar si ya está en grupo
                    if (userGroupCode == null || userGroupCode.isEmpty()) {
                        startActivity(new Intent(LoginActivity.this, JoinClassActivity.class));
                    } else {
                        Intent i = new Intent(LoginActivity.this, CompanionMainActivity.class);
                        i.putExtra("codigoClase", userGroupCode);
                        startActivity(i);
                    }
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Rol desconocido", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Error al obtener datos del usuario", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
