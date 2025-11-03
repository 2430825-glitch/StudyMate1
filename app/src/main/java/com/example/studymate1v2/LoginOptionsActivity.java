package com.example.studymate1v2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class LoginOptionsActivity extends AppCompatActivity {

    private Button btnLogin, btnRegister;
    private String role;
    private String groupCode;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_options);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        // Obtener datos de WelcomeActivity
        role = getIntent().getStringExtra(WelcomeActivity.EXTRA_ROLE);
        groupCode = getIntent().getStringExtra(WelcomeActivity.EXTRA_GROUP_CODE);

        btnBack.setOnClickListener(v -> finish());

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginOptionsActivity.this, LoginActivity.class);
            intent.putExtra(WelcomeActivity.EXTRA_ROLE, role);
            intent.putExtra(WelcomeActivity.EXTRA_GROUP_CODE, groupCode);
            startActivity(intent);
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginOptionsActivity.this, RegisterActivity.class);
            intent.putExtra(WelcomeActivity.EXTRA_ROLE, role);
            intent.putExtra(WelcomeActivity.EXTRA_GROUP_CODE, groupCode);
            startActivity(intent);
        });
    }
}
