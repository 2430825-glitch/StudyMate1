package com.example.studymate1v2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btnMenu;
    private Button btnCambiarContrasena, btnCerrarSesion;
    private FloatingActionButton btnAgregarTarea;
    private RecyclerView recyclerTareas;

    // 🔹 TextViews del menú lateral
    private TextView tvNombreUsuario, tvPerfil, tvCodigoClase;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private DatabaseReference tareasRef;

    private List<Tarea> tareaList;
    private TareaAdapter tareaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference("usuarios");
        String codigoClase = getIntent().getStringExtra("codigoClase");
        tareasRef = FirebaseDatabase.getInstance().getReference("grupos")
                .child(codigoClase)
                .child("tareas");


        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);
        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnAgregarTarea = findViewById(R.id.btnAgregarTarea);
        recyclerTareas = findViewById(R.id.recyclerTareas);

        // Referencias del menú lateral 🧾
        tvNombreUsuario = findViewById(R.id.tvNombreUsuario);
        tvPerfil = findViewById(R.id.tvPerfil);
        tvCodigoClase = findViewById(R.id.tvCodigoClase);

        // Configurar RecyclerView
        recyclerTareas.setLayoutManager(new LinearLayoutManager(this));
        tareaList = new ArrayList<>();
        tareaAdapter = new TareaAdapter(tareaList, codigoClase, false);

        recyclerTareas.setAdapter(tareaAdapter);

        // Cargar tareas
        cargarTareasFirebase();

        // Cargar datos del usuario actual
        cargarDatosUsuario();

        // Abrir menú lateral
        btnMenu.setOnClickListener(v -> {
            View menuView = findViewById(R.id.menuLateral);
            if (drawerLayout.isDrawerOpen(menuView)) {
                drawerLayout.closeDrawer(menuView);
            } else {
                drawerLayout.openDrawer(menuView);
            }
        });

        // Cambiar contraseña
        btnCambiarContrasena.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ChangePasswordActivity.class)));

        // Cerrar sesión
        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Agregar tarea
        btnAgregarTarea.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AgregarTareaActivity.class)));
    }

    private void cargarDatosUsuario() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "No hay usuario autenticado", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = currentUser.getUid();
        databaseRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(MainActivity.this, "Datos de usuario no encontrados", Toast.LENGTH_SHORT).show();
                    return;
                }

                String nombre = snapshot.child("nombre").getValue(String.class);
                String rol = snapshot.child("rol").getValue(String.class);
                String codigoClase = snapshot.child("codigoClase").getValue(String.class);

                if (nombre != null) {
                    tvNombreUsuario.setText("Alumno: " + nombre);
                } else {
                    tvNombreUsuario.setText("Alumno: (sin nombre)");
                }

                if (rol != null) {
                    if (rol.equalsIgnoreCase("jefe")) {
                        tvPerfil.setText("Perfil: Jefe de grupo");
                        if (codigoClase != null && !codigoClase.isEmpty()) {
                            tvCodigoClase.setVisibility(View.VISIBLE);
                            tvCodigoClase.setText("Código de clase: " + codigoClase);
                        } else {
                            tvCodigoClase.setVisibility(View.GONE);
                        }
                    } else {
                        tvPerfil.setText("Perfil: Alumno");
                        tvCodigoClase.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error al cargar datos del usuario", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarTareasFirebase() {
        tareasRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tareaList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Tarea tarea = data.getValue(Tarea.class);
                    if (tarea != null) {
                        tareaList.add(tarea);
                    }
                }
                tareaAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error al cargar tareas", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
