package com.example.onlinevotingsystem;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import java.util.List;
import java.util.ArrayList;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AdminDashboard extends AppCompatActivity {
   private Button results,newElectionButton;
   private FirebaseFirestore fstore;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        fstore = FirebaseFirestore.getInstance();
        results = findViewById(R.id.results);
        newElectionButton = findViewById(R.id.newElectionButton);
        results.setOnClickListener(v->publishResults());
        newElectionButton.setOnClickListener(v -> startNewElection());

    }
    // Publish election results
    private void publishResults() {
        // First, check if "latestResult" already exists and its text is not "No result"
        fstore.collection("Results").document("latestResult")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String currentResult = documentSnapshot.getString("resultText");
                        if (!"Results not published yet!".equals(currentResult)) {
                            Toast.makeText(AdminDashboard.this, "Results already published!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    // If not already published, compute and publish new results
                    fstore.collection("Candidates")
                            .orderBy("votes", Query.Direction.DESCENDING)
                            .get()
                            .addOnSuccessListener(querySnapshot -> {
                                StringBuilder resultDetails = new StringBuilder();
                                long maxVotes = 0;
                                List<String> winners = new ArrayList<>();

                                for (DocumentSnapshot doc : querySnapshot) {
                                    String candidateName = doc.getString("name");
                                    Long votes = doc.getLong("votes");
                                    resultDetails.append(candidateName).append(": ").append(votes).append(" votes\n");
                                    if (votes != null) {
                                        if (votes > maxVotes) {
                                            maxVotes = votes;
                                            winners.clear();
                                            winners.add(candidateName);
                                        } else if (votes == maxVotes) {
                                            winners.add(candidateName);
                                        }
                                    }
                                }

                                String resultText;
                                if (winners.size() > 1) {
                                    // Tie scenario
                                    resultText = "Tie between: " + String.join(", ", winners) + " with " + maxVotes + " votes each.\n\n" + resultDetails.toString();
                                } else if (!winners.isEmpty()) {
                                    resultText = "Winner: " + winners.get(0) + " with " + maxVotes + " votes.\n\n" + resultDetails.toString();
                                } else {
                                    resultText = "No candidates found.";
                                }

                                Map<String, Object> resultData = new HashMap<>();
                                resultData.put("resultText", resultText);

                                fstore.collection("Results").document("latestResult")
                                        .set(resultData, SetOptions.merge())
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(AdminDashboard.this, "Results Published!", Toast.LENGTH_SHORT).show();
                                            // Optionally, navigate to the results page.
                                            startActivity(new Intent(AdminDashboard.this, Results.class));
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(AdminDashboard.this, "Error publishing results: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            Log.e(TAG, "Error publishing results", e);
                                        });
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(AdminDashboard.this, "Error fetching candidate data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "Error fetching candidate data", e);
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminDashboard.this, "Error checking published results: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error checking published results", e);
                });
    }

    // Reset votes to zero for all candidates (optional)
    private void resetVotes() {
        fstore.collection("Candidates")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot doc : querySnapshot) {
                        doc.getReference().update("votes", 0);
                    }
                    Log.d(TAG, "Votes reset successfully.");
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error resetting votes: ", e));
    }
    // New Election function: Clear published results and reset all users' voting status.
    private void startNewElection() {
        // Use set() with merge option to update or create the document "latestResult"
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("resultText", "Results not published yet!");

        fstore.collection("Results").document("latestResult")
                .set(resultData, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AdminDashboard.this, "Published results cleared!", Toast.LENGTH_SHORT).show();
                    // Reset all users' voting status
                    resetUserVotingStatus();
                    // Navigate to the ResultsActivity to show the updated result
                    startActivity(new Intent(AdminDashboard.this, Results.class));
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminDashboard.this, "Error clearing results: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("AdminDashboard", "Error clearing published results", e);
                });
    }


    // Reset the hasVoted field for all documents in the Users collection to false.
    private void resetUserVotingStatus() {
        fstore.collection("Users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        doc.getReference().update("hasVoted", false);
                    }
                    Toast.makeText(AdminDashboard.this, "User voting status reset!", Toast.LENGTH_SHORT).show();
                    resetVotes();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminDashboard.this, "Error resetting voting status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error resetting voting status", e);
                });
    }
}