package com.example.studymate1;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class AgregarTareaActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion, etFecha;
    private Button btnGuardarTarea;
    private DatabaseReference tareasRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_tarea);

        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        etFecha = findViewById(R.id.etFecha);
        btnGuardarTarea = findViewById(R.id.btnGuardarTarea);

        mAuth = FirebaseAuth.getInstance();
        tareasRef = FirebaseDatabase.getInstance().getReference("tareas");

        btnGuardarTarea.setOnClickListener(v -> guardarTarea());
    }

    private void guardarTarea() {
        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String fecha = etFecha.getText().toString().trim();
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "desconocido";

        if (TextUtils.isEmpty(titulo) || TextUtils.isEmpty(descripcion) || TextUtils.isEmpty(fecha)) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        String tareaId = UUID.randomUUID().toString();
        String fechaCreacion = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        Tarea tarea = new Tarea(tareaId, titulo, descripcion, fecha, userId, fechaCreacion);

        tareasRef.child(tareaId).setValue(tarea)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Tarea guardada exitosamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Clase interna modelo
    public static class Tarea {
        public String id, titulo, descripcion, fechaLimite, userId, fechaCreacion;

        public Tarea() {}

        public Tarea(String id, String titulo, String descripcion, String fechaLimite, String userId, String fechaCreacion) {
            this.id = id;
            this.titulo = titulo;
            this.descripcion = descripcion;
            this.fechaLimite = fechaLimite;
            this.userId = userId;
            this.fechaCreacion = fechaCreacion;
        }
    }
}
