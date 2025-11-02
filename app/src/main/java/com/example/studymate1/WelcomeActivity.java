package com.example.studymate1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Random;

public class WelcomeActivity extends AppCompatActivity {

    public static final String EXTRA_ROLE = "USER_ROLE";
    public static final String EXTRA_GROUP_CODE = "GROUP_CODE";

    private Button btnCompanion, btnGroupLeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        btnCompanion = findViewById(R.id.btnCompanion);
        btnGroupLeader = findViewById(R.id.btnGroupLeader);

        // Alumno
        btnCompanion.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginOptionsActivity.class);
            intent.putExtra(EXTRA_ROLE, "alumno");
            startActivity(intent);
        });

        // Jefe de grupo
        btnGroupLeader.setOnClickListener(v -> {
            String groupCode = generateGroupCode();
            Intent intent = new Intent(WelcomeActivity.this, LoginOptionsActivity.class);
            intent.putExtra(EXTRA_ROLE, "jefe");
            intent.putExtra(EXTRA_GROUP_CODE, groupCode);
            startActivity(intent);
        });
    }

    private String generateGroupCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
