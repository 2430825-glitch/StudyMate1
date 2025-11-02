package com.example.studymate1;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class AgregarTareaActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion, etFecha;
    private Button btnGuardarTarea;
    private ImageButton btnBack;
    private DatabaseReference tareasRef;
    private FirebaseAuth mAuth;
    private String codigoClase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_tarea);

        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        etFecha = findViewById(R.id.etFecha);
        btnGuardarTarea = findViewById(R.id.btnGuardarTarea);
        btnBack = findViewById(R.id.btnBack);

        mAuth = FirebaseAuth.getInstance();

        // Obtener código de clase del intent
        codigoClase = getIntent().getStringExtra("codigoClase");
        if (codigoClase != null) {
            tareasRef = FirebaseDatabase.getInstance().getReference("groups")
                    .child(codigoClase)
                    .child("tareas");
        } else {
            Toast.makeText(this, "Error: código de clase no encontrado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Configurar DatePicker en etFecha
        etFecha.setShowSoftInputOnFocus(false); // Evitar teclado
        etFecha.setKeyListener(null); // Evitar escritura manual
        etFecha.setOnClickListener(v -> mostrarDatePicker());

        // Guardar tarea
        btnGuardarTarea.setOnClickListener(v -> guardarTarea());

        // Retroceso
        btnBack.setOnClickListener(v -> finish());
    }

    private void mostrarDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Ajuste de mes (0-11)
                    String fechaSeleccionada = String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                    etFecha.setText(fechaSeleccionada);
                },
                year, month, day
        );

        datePickerDialog.show();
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
}
