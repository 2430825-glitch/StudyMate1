package com.example.studymate1;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.widget.Toolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView textRole;
    private RecyclerView recyclerTasks;
    private FloatingActionButton btnAddTask;
    private DatabaseReference tasksRef, usersRef;
    private FirebaseAuth mAuth;
    private String currentRole, classCode, userId, userName;
    private List<Task> taskList = new ArrayList<>();
    private TaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        toolbar = findViewById(R.id.toolbar_info);
        textRole = findViewById(R.id.textRole);
        recyclerTasks = findViewById(R.id.recyclerTasks);
        btnAddTask = findViewById(R.id.btnAddTask);

        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(taskList, v -> {
            // Solo permitir eliminar si es jefe de grupo
            if (currentRole != null && (currentRole.equals("Jefe de grupo") || currentRole.equalsIgnoreCase("jefe"))) {
                String id = (String) v.getTag();
                showTaskOptions(id);
            }
            return true;
        });
        recyclerTasks.setAdapter(taskAdapter);

        // Configurar toolbar
        Toolbar mainToolbar = findViewById(R.id.mainToolbar);
        if (mainToolbar != null) {
            mainToolbar.setNavigationOnClickListener(v -> showUserMenu(v));
        }

        // Verificar si el usuario está autenticado
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userId = mAuth.getCurrentUser().getUid();
        loadUserData();

        btnAddTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void showUserMenu(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.menu_user, popup.getMenu());
        
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_profile) {
                showProfile();
                return true;
            } else if (item.getItemId() == R.id.menu_change_password) {
                showChangePasswordDialog();
                return true;
            } else if (item.getItemId() == R.id.menu_logout) {
                logout();
                return true;
            }
            return false;
        });
        
        popup.show();
    }

    private void showProfile() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Perfil de Usuario");
        
        String profileInfo = "Nombre: " + userName + "\n" +
                            "Rol: " + currentRole + "\n" +
                            "Email: " + mAuth.getCurrentUser().getEmail();
        
        builder.setMessage(profileInfo);
        builder.setPositiveButton("Cerrar", null);
        builder.show();
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cambiar Contraseña");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        EditText newPasswordInput = new EditText(this);
        newPasswordInput.setHint("Nueva contraseña");
        newPasswordInput.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText confirmPasswordInput = new EditText(this);
        confirmPasswordInput.setHint("Confirmar contraseña");
        confirmPasswordInput.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        layout.addView(newPasswordInput);
        layout.addView(confirmPasswordInput);

        builder.setView(layout);
        builder.setPositiveButton("Cambiar", (dialog, which) -> {
            String newPassword = newPasswordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPassword.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.getCurrentUser().updatePassword(newPassword)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al actualizar contraseña: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    mAuth.signOut();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showTaskOptions(String taskId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Opciones de Tarea");
        
        String[] options = {"Eliminar tarea"};
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                deleteTask(taskId);
            }
        });
        builder.show();
    }

    private void loadUserData() {
        usersRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    currentRole = snapshot.child("role").getValue(String.class);
                    classCode = snapshot.child("classCode").getValue(String.class);
                    userName = snapshot.child("name").getValue(String.class);

                    if (userName != null) {
                        textRole.setText("Rol: " + currentRole + " - " + userName);
                    } else {
                        textRole.setText("Rol: " + currentRole);
                    }

                    // Mostrar botón de agregar solo para jefes de grupo
                    if (currentRole != null && (currentRole.equals("Jefe de grupo") || currentRole.equalsIgnoreCase("jefe"))) {
                        btnAddTask.setVisibility(View.VISIBLE);
                    } else {
                        btnAddTask.setVisibility(View.GONE);
                    }

                    loadTasks();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTasks() {
        if (classCode != null && !classCode.isEmpty()) {
            tasksRef = FirebaseDatabase.getInstance().getReference("tasks").child(classCode);
            tasksRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    taskList.clear();
                    for (DataSnapshot taskSnap : snapshot.getChildren()) {
                        Task task = taskSnap.getValue(Task.class);
                        if (task != null) {
                            taskList.add(task);
                        }
                    }
                    taskAdapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(MainActivity.this, "Error al cargar tareas", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nueva Tarea");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        EditText titleInput = new EditText(this);
        titleInput.setHint("Título");
        EditText descInput = new EditText(this);
        descInput.setHint("Descripción");

        layout.addView(titleInput);
        layout.addView(descInput);

        builder.setView(layout);
        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String title = titleInput.getText().toString().trim();
            String desc = descInput.getText().toString().trim();

            if (title.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            String id = UUID.randomUUID().toString();
            Task task = new Task(id, title, desc);
            tasksRef.child(id).setValue(task);
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void deleteTask(String id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Tarea")
                .setMessage("¿Deseas eliminar esta tarea?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    tasksRef.child(id).removeValue();
                    Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
