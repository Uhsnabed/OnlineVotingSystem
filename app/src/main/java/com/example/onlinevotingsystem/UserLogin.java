package com.example.onlinevotingsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class UserLogin extends AppCompatActivity {
    private EditText emailid,password;
    private Button login,register,home;
    private FirebaseAuth fAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        emailid = findViewById(R.id.emailid);
        password = findViewById(R.id.password);
        fAuth = FirebaseAuth.getInstance();
        login = findViewById(R.id.login);
        home = findViewById(R.id.home);
        register = findViewById(R.id.register);

        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(UserLogin.this, MainActivity.class));
            }
        });

        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(UserLogin.this, RegisterUser.class));
            }
        });

        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String myemail = emailid.getText().toString();
                String mypass = password.getText().toString();
                if(TextUtils.isEmpty(myemail))
                {
                    Toast.makeText(UserLogin.this, "Email is required", Toast.LENGTH_SHORT).show();
                }
                if(TextUtils.isEmpty(mypass))
                {
                    Toast.makeText(UserLogin.this, "Password is required", Toast.LENGTH_SHORT).show();
                }

                //authenticate the user(for login checking if details match with database)
                fAuth.signInWithEmailAndPassword(myemail,mypass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if(task.isSuccessful())
                        {
                             startActivity(new Intent(UserLogin.this, UserDashboard.class));
                        }
                        else
                        {
                            Toast.makeText(UserLogin.this, "Login Unsuccessful", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

            }



        });
    }
}