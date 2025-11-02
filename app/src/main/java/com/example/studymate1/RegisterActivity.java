package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private EditText editName, editEmail, editPassword;
    private Button btnRegister;
    private String role = "companion"; // valor por defecto
    private String groupCode = null;

    public static final String EXTRA_ROLE = "userRole";
    public static final String EXTRA_GROUP_CODE = "groupCode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnRegister = findViewById(R.id.btnRegister);
        ImageView btnBack = findViewById(R.id.btnBack);

        Intent intent = getIntent();
        if (intent != null) {
            String receivedRole = intent.getStringExtra(EXTRA_ROLE);
            String receivedCode = intent.getStringExtra(EXTRA_GROUP_CODE);

            if (receivedRole != null) role = receivedRole;
            if (receivedCode != null) groupCode = receivedCode;
        }

        btnBack.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String email = editEmail.getText().toString().trim();
            String password = editPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            registerUser(name, email, password);
        });
    }

    private void registerUser(String name, String email, String password) {
        btnRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    btnRegister.setEnabled(true);

                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserData(user.getUid(), name, email);
                        }
                    } else {
                        Toast.makeText(this, "Error al registrar usuario", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserData(String uid, String name, String email) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("nombre", name);
        userData.put("email", email);
        userData.put("rol", role);

        // 🔹 Si es jefe, asignar su código y crear grupo
        if ("jefe".equalsIgnoreCase(role) && groupCode != null) {
            userData.put("codigoClase", groupCode);

            Map<String, Object> grupoData = new HashMap<>();
            grupoData.put("jefeId", uid);
            grupoData.put("nombreJefe", name);
            mDatabase.child("grupos").child(groupCode).setValue(grupoData);
        }

        mDatabase.child("usuarios").child(uid).setValue(userData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show();

                    Intent next;

                    // 🔹 Si es compañero → debe unirse a una clase
                    if ("companion".equalsIgnoreCase(role)) {
                        next = new Intent(this, JoinClassActivity.class);
                    } else {
                        // 🔹 Si es jefe → entra directo a MainActivity
                        next = new Intent(this, MainActivity.class);
                        next.putExtra("codigoClase", groupCode);
                    }

                    next.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(next);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al guardar datos: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
