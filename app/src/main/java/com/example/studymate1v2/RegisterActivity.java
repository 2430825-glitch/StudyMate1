package com.example.studymate1v2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.*;
import com.google.firebase.database.*;

import java.util.Arrays;

public class RegisterActivity extends AppCompatActivity {

    private static final int RC_GOOGLE_SIGN_IN = 1001;

    private EditText etName, etLastName, etEmail, etPassword;
    private Button btnRegister;
    private ImageButton btnBack, btnGoogle, btnFacebook;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef, groupsRef;
    private GoogleSignInClient googleSignInClient;
    private CallbackManager callbackManager;

    private String role, groupCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inicializar vistas
        etName = findViewById(R.id.editName);
        etLastName = findViewById(R.id.editLastName);
        etEmail = findViewById(R.id.editEmail);
        etPassword = findViewById(R.id.editPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnFacebook = findViewById(R.id.btnMicrosoft); // Asegúrate de tenerlo en tu XML

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("users");
        groupsRef = FirebaseDatabase.getInstance().getReference("groups");

        // Obtener rol y código de grupo
        role = getIntent().getStringExtra(WelcomeActivity.EXTRA_ROLE);
        groupCode = getIntent().getStringExtra(WelcomeActivity.EXTRA_GROUP_CODE);

        btnBack.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> registerUser());

        setupGoogleSignIn();
        setupFacebookSignIn();
    }

    // ------------------- REGISTRO NORMAL -------------------
    private void registerUser() {
        String name = etName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (name.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(this, "Error al registrar usuario: " +
                                (task.getException() != null ? task.getException().getMessage() : ""), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    if (firebaseUser == null) return;

                    saveUserData(firebaseUser.getUid(), name, lastName, email);
                    saveCredentials(email, password);
                });
    }

    // ------------------- GOOGLE SIGN-IN -------------------
    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) // viene del archivo google-services.json
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        btnGoogle.setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        // Procesar primero Facebook (callback registrado antes de iniciar login)
        if (callbackManager != null) {
            callbackManager.onActivityResult(requestCode, resultCode, data);
        }

        // Luego Google
        if (requestCode == RC_GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    firebaseAuthWithGoogle(account.getIdToken());
                } else {
                    Toast.makeText(this, "Error con Google: cuenta nula", Toast.LENGTH_SHORT).show();
                }
            } catch (ApiException e) {
                Toast.makeText(this, "Error con Google: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

        super.onActivityResult(requestCode, resultCode, data);
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            String displayName = user.getDisplayName() != null ? user.getDisplayName() : "";
                            String[] parts = displayName.split(" ", 2);
                            String name = parts.length > 0 ? parts[0] : "";
                            String lastName = parts.length > 1 ? parts[1] : "";

                            // email puede ser null en casos raros; validar
                            String email = user.getEmail();
                            if (email == null || email.isEmpty()) {
                                Toast.makeText(this, "No se obtuvo correo de Google. Usa registro por correo.", Toast.LENGTH_LONG).show();
                                mAuth.signOut();
                                return;
                            }

                            // Comprueba si ya existe en la DB; si no existe, lo crea; si existe, redirige acorde a rol en BD
                            checkIfUserExistsAndSave(user.getUid(), name, lastName, email);
                        }
                    } else {
                        Toast.makeText(this, "Fallo autenticación Google", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ------------------- FACEBOOK SIGN-IN -------------------
    private void setupFacebookSignIn() {
        callbackManager = CallbackManager.Factory.create();

        // Registrar callback ANTES de iniciar el login para evitar perder la respuesta
        LoginManager.getInstance().registerCallback(callbackManager,
                new FacebookCallback<LoginResult>() {
                    @Override
                    public void onSuccess(LoginResult loginResult) {
                        handleFacebookAccessToken(loginResult.getAccessToken());
                    }

                    @Override
                    public void onCancel() {
                        Toast.makeText(RegisterActivity.this, "Inicio cancelado", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(FacebookException error) {
                        Toast.makeText(RegisterActivity.this, "Error Facebook: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

        btnFacebook.setOnClickListener(v -> {
            // Asegurar estado limpio antes de iniciar
            LoginManager.getInstance().logOut();
            LoginManager.getInstance().logInWithReadPermissions(
                    RegisterActivity.this, Arrays.asList("email", "public_profile")
            );
        });
    }

    private void handleFacebookAccessToken(AccessToken token) {
        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            String displayName = user.getDisplayName() != null ? user.getDisplayName() : "";
                            String[] parts = displayName.split(" ", 2);
                            String name = parts.length > 0 ? parts[0] : "";
                            String lastName = parts.length > 1 ? parts[1] : "";
                            String email = user.getEmail();

                            if (email == null || email.isEmpty()) {
                                // Facebook a veces no devuelve email si no está verificado. Evitar crear usuario incompleto.
                                Toast.makeText(this, "No se obtuvo correo de Facebook. Usa registro por correo.", Toast.LENGTH_LONG).show();
                                LoginManager.getInstance().logOut();
                                mAuth.signOut();
                                return;
                            }

                            checkIfUserExistsAndSave(user.getUid(), name, lastName, email);
                        }
                    } else {
                        Toast.makeText(this, "Error al autenticar con Facebook", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ------------------- NUEVO: comprobar existencia y crear si corresponde -------------------
    private void checkIfUserExistsAndSave(String uid, String name, String lastName, String email) {
        dbRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Ya existe usuario en la BD → redirigir según rol guardado
                    redirectBasedOnDb(uid, snapshot);
                } else {
                    // No existe → crear usando la misma lógica que el registro por correo
                    saveUserData(uid, name, lastName, email);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(RegisterActivity.this, "Error al acceder a la base de datos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Redirige basándose en los datos existentes en la BD (no sobrescribe)
    private void redirectBasedOnDb(String uid, DataSnapshot snapshot) {
        String userRole = snapshot.child("role").getValue(String.class);
        String userGroupCode = snapshot.child("groupCode").getValue(String.class);

        if ("jefe".equals(userRole)) {
            Intent i = new Intent(RegisterActivity.this, GroupLeaderMainActivity.class);
            i.putExtra("codigoClase", userGroupCode != null ? userGroupCode : groupCode);
            startActivity(i);
            finish();
        } else if ("companion".equals(userRole)) {
            if (userGroupCode == null || userGroupCode.isEmpty()) {
                startActivity(new Intent(RegisterActivity.this, JoinClassActivity.class));
                finish();
            } else {
                Intent i = new Intent(RegisterActivity.this, CompanionMainActivity.class);
                i.putExtra("codigoClase", userGroupCode);
                startActivity(i);
                finish();
            }
        } else {
            // Si por alguna razón no hay rol en BD pero la intención actual incluye rol, lo creamos
            if (role != null && !role.isEmpty()) {
                saveUserData(uid,
                        snapshot.child("name").getValue(String.class) != null ? snapshot.child("name").getValue(String.class) : "",
                        snapshot.child("lastName").getValue(String.class) != null ? snapshot.child("lastName").getValue(String.class) : "",
                        snapshot.child("email").getValue(String.class) != null ? snapshot.child("email").getValue(String.class) : "");
            } else {
                // Fallback: pedir login manual
                Toast.makeText(this, "Rol de usuario no definido. Inicia sesión con correo.", Toast.LENGTH_SHORT).show();
                mAuth.signOut();
            }
        }
    }

    // ------------------- GUARDAR USUARIO -------------------
    private void saveUserData(String uid, String name, String lastName, String email) {
        User newUser = new User(name, lastName, email, role, role.equals("jefe") ? groupCode : null);

        dbRef.child(uid).setValue(newUser).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Error al guardar usuario", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("jefe".equals(role)) {
                groupsRef.child(groupCode).child("members").child(uid).setValue(true);
                Intent i = new Intent(RegisterActivity.this, GroupLeaderMainActivity.class);
                i.putExtra("codigoClase", groupCode);
                startActivity(i);
            } else {
                startActivity(new Intent(RegisterActivity.this, JoinClassActivity.class));
            }
            finish();
        });
    }

    private void saveCredentials(String email, String password) {
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);
        prefs.edit()
                .putString("email", email)
                .putString("password", password)
                .apply();
    }
}
