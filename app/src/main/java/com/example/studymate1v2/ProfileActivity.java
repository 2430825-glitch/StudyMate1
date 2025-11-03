package com.example.studymate1v2;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.content.Intent;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import com.facebook.login.LoginManager;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private Button btnCerrarSesion, btnCambiarContrasena;
    private TextView txtNombreUsuario, txtRol, txtCodigoClase;

    // NUEVO: Firebase
    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;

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

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("users");

        // ← Botón volver a la pantalla anterior
        btnBack.setOnClickListener(v -> finish());

        // Botón cerrar sesión (volver al login) - ahora hace signOut de Firebase y Facebook si aplica
        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            // Si el usuario pudo haber iniciado sesión con Facebook, aseguramos logout también
            try { LoginManager.getInstance().logOut(); } catch (Exception ignored) {}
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

        // Cargar datos del usuario desde Firebase y mostrar nombre + apellido
        loadUserProfile();
    }

    // NUEVO: carga y muestra name + lastName y rol / codigo de clase
    private void loadUserProfile() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        dbRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                // Leer los campos exactamente como se guardan en RegisterActivity
                String name = snapshot.child("name").getValue(String.class);
                String lastName = snapshot.child("lastName").getValue(String.class); 
                String role = snapshot.child("role").getValue(String.class);
                String groupCode = snapshot.child("groupCode").getValue(String.class);

                // Mostrar nombre completo (manejar nulos)
                StringBuilder displayName = new StringBuilder("Alumno: ");
                if (name != null) {
                    displayName.append(name);
                    if (lastName != null && !lastName.isEmpty()) {
                        displayName.append(" ").append(lastName);
                    }
                } else {
                    displayName.append("(sin nombre)");
                }
                txtNombreUsuario.setText(displayName.toString());

                // Mostrar rol y código según lo almacenado
                if ("jefe".equals(role)) {
                    txtRol.setText("Perfil: Jefe de grupo");
                    if (groupCode != null && !groupCode.isEmpty()) {
                        txtCodigoClase.setText("Código de clase: " + groupCode);
                        txtCodigoClase.setVisibility(TextView.VISIBLE);
                    } else {
                        txtCodigoClase.setVisibility(TextView.GONE);
                    }
                } else {
                    txtRol.setText("Perfil: Alumno");
                    txtCodigoClase.setVisibility(TextView.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // no hacemos nada adicional
            }
        });
    }
}
