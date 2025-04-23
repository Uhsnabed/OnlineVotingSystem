package com.example.onlinevotingsystem;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class Results extends AppCompatActivity {
    private TextView resultsTextView;
    private FirebaseFirestore fstore;
    private static final String TAG = "ResultsActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_results);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        resultsTextView = findViewById(R.id.resultsTextView);
        fstore = FirebaseFirestore.getInstance();
        fetchResults();
    }
    private void fetchResults() {
        fstore.collection("Results").document("latestResult")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String resultText = documentSnapshot.getString("resultText");
                        resultsTextView.setText(resultText);
                    } else {
                        Toast.makeText(Results.this, "No results found!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Results.this, "Error fetching results: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error fetching results: ", e);
                });
    }
}