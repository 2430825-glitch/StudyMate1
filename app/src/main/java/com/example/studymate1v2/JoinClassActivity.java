package com.example.studymate1v2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class JoinClassActivity extends AppCompatActivity {

    private EditText etCodigoClase;
    private Button btnUnirseClase;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef, groupsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_class);

        etCodigoClase = findViewById(R.id.etCodigoClase);
        btnUnirseClase = findViewById(R.id.btnUnirseClase);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("users");
        groupsRef = FirebaseDatabase.getInstance().getReference("groups");

        btnUnirseClase.setOnClickListener(v -> unirClase());
    }

    private void unirClase() {
        String codigo = etCodigoClase.getText().toString().trim();

        if(codigo.isEmpty() || codigo.length() != 6) {
            Toast.makeText(this, "Ingresa un código válido de 6 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        groupsRef.child(codigo).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if(!snapshot.exists()) {
                    Toast.makeText(JoinClassActivity.this, "Código no encontrado", Toast.LENGTH_SHORT).show();
                    return;
                }

                FirebaseUser user = mAuth.getCurrentUser();
                if(user == null) return;

                String uid = user.getUid();

                dbRef.child(uid).child("groupCode").setValue(codigo);
                groupsRef.child(codigo).child("members").child(uid).setValue(true)
                        .addOnCompleteListener(task -> {
                            if(task.isSuccessful()) {
                                Intent i = new Intent(JoinClassActivity.this, CompanionMainActivity.class);
                                i.putExtra("codigoClase", codigo);
                                startActivity(i);
                                finish();
                            } else {
                                Toast.makeText(JoinClassActivity.this, "Error al unirse al grupo", Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(JoinClassActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
