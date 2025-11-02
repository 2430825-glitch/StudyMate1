package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btnMenu;
    private Button btnCambiarContrasena, btnCerrarSesion;
    private FloatingActionButton btnAgregarTarea;
    private RecyclerView recyclerTareas;

    private FirebaseAuth mAuth;
    private DatabaseReference tareasRef;

    private List<Tarea> tareaList;
    private TareaAdapter tareaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        tareasRef = FirebaseDatabase.getInstance().getReference("tareas");

        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);
        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnAgregarTarea = findViewById(R.id.btnAgregarTarea);
        recyclerTareas = findViewById(R.id.recyclerTareas);

        // Configurar RecyclerView
        recyclerTareas.setLayoutManager(new LinearLayoutManager(this));
        tareaList = new ArrayList<>();
        tareaAdapter = new TareaAdapter(tareaList);
        recyclerTareas.setAdapter(tareaAdapter);

        // Cargar tareas desde Firebase
        cargarTareasFirebase();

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
