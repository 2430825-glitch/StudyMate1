package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class JoinClassActivity extends AppCompatActivity {

    private EditText etCodigoClase;
    private Button btnUnirseClase;
    private DatabaseReference mDatabase;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_class);

        etCodigoClase = findViewById(R.id.etCodigoClase);
        btnUnirseClase = findViewById(R.id.btnUnirseClase);
        mDatabase = FirebaseDatabase.getInstance().getReference();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        btnUnirseClase.setOnClickListener(v -> {
            String codigo = etCodigoClase.getText().toString().trim();

            if (codigo.isEmpty()) {
                Toast.makeText(this, "Introduce un código de clase", Toast.LENGTH_SHORT).show();
                return;
            }

            if (codigo.length() != 6) {
                Toast.makeText(this, "El código debe tener 6 dígitos", Toast.LENGTH_SHORT).show();
                return;
            }

            verificarYUnirseAClase(codigo);
        });
    }

    /**
     * Verifica si el código de clase existe en Firebase antes de unirse.
     */
    private void verificarYUnirseAClase(String codigo) {
        DatabaseReference grupoRef = mDatabase.child("grupos").child(codigo);

        grupoRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(JoinClassActivity.this, "El código de clase no existe", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Guardar el código de clase en el perfil del usuario
                mDatabase.child("usuarios").child(uid).child("codigoClase").setValue(codigo)
                        .addOnSuccessListener(aVoid -> {
                            // Agregar usuario a la lista de miembros del grupo
                            grupoRef.child("miembros").child(uid).setValue(true)
                                    .addOnSuccessListener(aVoid2 -> {
                                        Toast.makeText(JoinClassActivity.this, "Te uniste correctamente a la clase", Toast.LENGTH_SHORT).show();

                                        // Redirigir al MainActivity
                                        Intent intent = new Intent(JoinClassActivity.this, MainActivity.class);
                                        intent.putExtra("codigoClase", codigo);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(JoinClassActivity.this, "Error al agregarte al grupo: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(JoinClassActivity.this, "Error al guardar tu clase: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(JoinClassActivity.this, "Error de base de datos: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
