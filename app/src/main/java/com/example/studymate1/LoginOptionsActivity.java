package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class LoginOptionsActivity extends AppCompatActivity {

    private Button btnLogin, btnRegister;
    private ImageView btnBack;
    private String userRole;
    private String groupCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_options);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        Intent intent = getIntent();
        userRole = intent.getStringExtra(WelcomeActivity.EXTRA_ROLE);
        groupCode = intent.getStringExtra(WelcomeActivity.EXTRA_GROUP_CODE);

        btnLogin.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.putExtra(WelcomeActivity.EXTRA_ROLE, userRole);
            startActivity(i);
        });

        btnRegister.setOnClickListener(v -> {
            Intent i = new Intent(this, RegisterActivity.class);
            i.putExtra(WelcomeActivity.EXTRA_ROLE, userRole);
            i.putExtra(WelcomeActivity.EXTRA_GROUP_CODE, groupCode);
            startActivity(i);
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
