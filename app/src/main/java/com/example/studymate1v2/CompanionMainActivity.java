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

public class CompanionMainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btnMenu;
    private Button btnCambiarContrasena, btnCerrarSesion;
    private FloatingActionButton btnAgregarTarea;
    private RecyclerView recyclerTareas;

    private TextView tvNombreUsuario, tvPerfil, tvCodigoClase;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;
    private DatabaseReference tareasRef;

    private List<Tarea> tareaList;
    private TareaAdapter tareaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("users");

        String codigoClase = getIntent().getStringExtra("codigoClase");
        tareasRef = FirebaseDatabase.getInstance().getReference("groups")

                .child(codigoClase)
                .child("tareas");

        // Inicializar vistas
        drawerLayout = findViewById(R.id.drawerLayout);
        btnMenu = findViewById(R.id.btnMenu);
        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnAgregarTarea = findViewById(R.id.btnAgregarTarea);
        recyclerTareas = findViewById(R.id.recyclerTareas);
        tvNombreUsuario = findViewById(R.id.tvNombreUsuario);
        tvPerfil = findViewById(R.id.tvPerfil);
        tvCodigoClase = findViewById(R.id.tvCodigoClase);

        // RecyclerView
        recyclerTareas.setLayoutManager(new LinearLayoutManager(this));
        tareaList = new ArrayList<>();
        tareaAdapter = new TareaAdapter(tareaList, codigoClase, false);
        recyclerTareas.setAdapter(tareaAdapter);

        cargarDatosUsuario();
        cargarTareasFirebase();

        // Menú lateral
        btnMenu.setOnClickListener(v -> {
            View menuView = findViewById(R.id.menuLateral);
            if(drawerLayout.isDrawerOpen(menuView)) drawerLayout.closeDrawer(menuView);
            else drawerLayout.openDrawer(menuView);
        });

        btnCambiarContrasena.setOnClickListener(v ->
                startActivity(new Intent(CompanionMainActivity.this, ChangePasswordActivity.class)));

        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(CompanionMainActivity.this, WelcomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        });

        // Compañero no agrega tareas
        // ✅ Ahora el compañero también puede agregar tareas
        btnAgregarTarea.setVisibility(View.VISIBLE);
        btnAgregarTarea.setOnClickListener(v -> {
            Intent intent = new Intent(CompanionMainActivity.this, AgregarTareaActivity.class);
            intent.putExtra("codigoClase", getIntent().getStringExtra("codigoClase"));
            startActivity(intent);
        });

    }

    private void cargarDatosUsuario() {
        FirebaseUser user = mAuth.getCurrentUser();
        if(user == null) return;

        dbRef.child(user.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(!snapshot.exists()) return;

                String nombre = snapshot.child("name").getValue(String.class);
                String rol = snapshot.child("role").getValue(String.class);

                tvNombreUsuario.setText("Alumno: " + (nombre != null ? nombre : "(sin nombre)"));
                tvPerfil.setText("Perfil: Alumno");
                tvCodigoClase.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void cargarTareasFirebase() {
        tareasRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tareaList.clear();
                for(DataSnapshot data : snapshot.getChildren()) {
                    Tarea tarea = data.getValue(Tarea.class);
                    if(tarea != null) tareaList.add(tarea);
                }
                tareaAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CompanionMainActivity.this, "Error al cargar tareas", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
