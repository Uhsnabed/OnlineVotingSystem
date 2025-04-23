package com.example.onlinevotingsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class AdminLogin extends AppCompatActivity {
    private EditText email,password;
    private Button login;
    private FirebaseFirestore db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        login = findViewById(R.id.login);
        db = FirebaseFirestore.getInstance();

        login.setOnClickListener(v->loginAdmin());
    }

    private void loginAdmin() {
        String id1 = email.getText().toString().trim();
        String pass = password.getText().toString().trim();

        if(TextUtils.isEmpty(id1) || TextUtils.isEmpty(pass))
        {
            Toast.makeText(this, "Enter Admin ID and passowrd", Toast.LENGTH_SHORT).show();
        }

        db.collection("Admin").whereEqualTo("id",id1).get()
                .addOnCompleteListener(task -> {
                    if(task.isSuccessful() && !task.getResult().isEmpty())
                    {
                        db.collection("Admin").whereEqualTo("password",pass).get()
                                .addOnCompleteListener(task1 -> {
                                    if (task1.isSuccessful() && !task1.getResult().isEmpty())
                                    {
                                        Toast.makeText(this, "Admin Login Successful", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(AdminLogin.this, AdminDashboard.class));
                                    }
                                    else
                                    {
                                        Toast.makeText(this, "Incorrect Admin password", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                    else
                    {
                        Toast.makeText(this, "Incorrect Admin ID", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(e -> Toast.makeText(this, "Error checking admin id from database", Toast.LENGTH_SHORT).show());

    }
}