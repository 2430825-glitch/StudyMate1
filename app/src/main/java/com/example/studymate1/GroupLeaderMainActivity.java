package com.example.studymate1;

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
import java.util.Iterator;
import java.util.List;

public class GroupLeaderMainActivity extends AppCompatActivity {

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
        setContentView(R.layout.activity_main); // ajusta si tu layout difiere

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
        recyclerTareas = findViewById(R.id.recyclerTareas); // asegúrate que exista en tu layout
        tvNombreUsuario = findViewById(R.id.tvNombreUsuario);
        tvPerfil = findViewById(R.id.tvPerfil);
        tvCodigoClase = findViewById(R.id.tvCodigoClase);

        // Configurar RecyclerView
        recyclerTareas.setLayoutManager(new LinearLayoutManager(this));
        tareaList = new ArrayList<>();
        tareaAdapter = new TareaAdapter(tareaList, codigoClase, true);
        recyclerTareas.setAdapter(tareaAdapter);

        // Cargar datos
        cargarDatosUsuario();
        cargarTareasFirebase();

        // Menú lateral
        btnMenu.setOnClickListener(v -> {
            View menuView = findViewById(R.id.menuLateral);
            if(drawerLayout.isDrawerOpen(menuView)) drawerLayout.closeDrawer(menuView);
            else drawerLayout.openDrawer(menuView);
        });

        btnCambiarContrasena.setOnClickListener(v ->
                startActivity(new Intent(GroupLeaderMainActivity.this, ChangePasswordActivity.class)));

        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(GroupLeaderMainActivity.this, WelcomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        });

        btnAgregarTarea.setOnClickListener(v -> {
            Intent i = new Intent(GroupLeaderMainActivity.this, AgregarTareaActivity.class);
            i.putExtra("codigoClase", codigoClase);
            startActivity(i);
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
                String codigoClase = snapshot.child("groupCode").getValue(String.class);

                tvNombreUsuario.setText("Jefe: " + (nombre != null ? nombre : "(sin nombre)"));
                tvPerfil.setText("Perfil: Jefe de grupo");
                tvCodigoClase.setText("Código de clase: " + (codigoClase != null ? codigoClase : "*****"));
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
                Toast.makeText(GroupLeaderMainActivity.this, "Error al cargar tareas", Toast.LENGTH_SHORT).show();
            }
        });
    }
}


