package com.example.studymate1v2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.Random;

public class WelcomeActivity extends AppCompatActivity {

    // Constantes para pasar datos entre actividades
    public static final String EXTRA_ROLE = "USER_ROLE";
    public static final String EXTRA_GROUP_CODE = "GROUP_CODE";

    private Button btnCompanion, btnGroupLeader;
    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("users");

        // Ajuste de padding para la barra de sistema (estatus, notch)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        btnCompanion = findViewById(R.id.btnCompanion);
        btnGroupLeader = findViewById(R.id.btnGroupLeader);

        // Verificar si el usuario ya está autenticado
        checkAuthState();

        // -------------------------------
        // Opción Compañero
        // -------------------------------
        // El compañero se une a un grupo existente.
        // En este punto todavía no tiene código, lo ingresará luego en la siguiente pantalla.
        btnCompanion.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginOptionsActivity.class);
            intent.putExtra(EXTRA_ROLE, "companion"); // Rol compañero
            intent.putExtra(EXTRA_GROUP_CODE, (String) null); // No tiene código todavía
            startActivity(intent);
        });

        // -------------------------------
        // Opción Jefe de grupo
        // -------------------------------
        // El jefe de grupo crea un nuevo grupo generando un código único
        btnGroupLeader.setOnClickListener(v -> {
            String groupCode = generateGroupCode(); // Código de 6 dígitos
            Intent intent = new Intent(WelcomeActivity.this, LoginOptionsActivity.class);
            intent.putExtra(EXTRA_ROLE, "jefe"); // Rol jefe de grupo
            intent.putExtra(EXTRA_GROUP_CODE, groupCode); // Pasamos el código generado
            startActivity(intent);
        });
    }

    /**
     * Verifica si hay un usuario autenticado y lo redirige automáticamente
     */
    private void checkAuthState() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // Usuario ya está autenticado, verificar su rol
            checkUserRoleAndRedirect(currentUser.getUid());
        }
    }

    /**
     * Verifica el rol del usuario y lo redirige a la actividad correspondiente
     */
    private void checkUserRoleAndRedirect(String uid) {
        dbRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    // No hay datos del usuario, permitir selección de rol
                    return;
                }

                String userRole = snapshot.child("role").getValue(String.class);
                String userGroupCode = snapshot.child("groupCode").getValue(String.class);

                Intent intent;
                if ("jefe".equals(userRole)) {
                    // Jefe → directo al panel de jefe
                    intent = new Intent(WelcomeActivity.this, GroupLeaderMainActivity.class);
                    intent.putExtra("codigoClase", userGroupCode);
                } else if ("companion".equals(userRole)) {
                    // Compañero → revisar si ya está en grupo
                    if (userGroupCode == null || userGroupCode.isEmpty()) {
                        intent = new Intent(WelcomeActivity.this, JoinClassActivity.class);
                    } else {
                        intent = new Intent(WelcomeActivity.this, CompanionMainActivity.class);
                        intent.putExtra("codigoClase", userGroupCode);
                    }
                } else {
                    // Rol desconocido, permitir selección de rol
                    return;
                }
                startActivity(intent);
                finish();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Error al obtener datos, permitir selección de rol
            }
        });
    }

    /**
     * Genera un código aleatorio de 6 dígitos para el grupo.
     * Este código será compartido con los compañeros para unirse a la clase.
     */
    private String generateGroupCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); // 100000 a 999999
        return String.valueOf(code);
    }
}
