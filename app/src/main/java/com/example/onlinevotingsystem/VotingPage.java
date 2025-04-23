package com.example.onlinevotingsystem;

import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseException;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.TimeUnit;

public class VotingPage extends AppCompatActivity {
    private RadioGroup radioGroupCandidates;
    private Button submit;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String verificationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_voting_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        radioGroupCandidates = findViewById(R.id.radioGroupCandidates);
        submit = findViewById(R.id.submit);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        submit.setOnClickListener(v -> {
            submitVote();
            submit.setEnabled(false);
        });
    }

    private void submitVote() {
        int selectedId = radioGroupCandidates.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select a candidate", Toast.LENGTH_SHORT).show();
            submit.setEnabled(true);
            return;
        }

        RadioButton selectedRadioButton = findViewById(selectedId);
        String selectedCandidate = selectedRadioButton.getText().toString();
        String userId = auth.getCurrentUser().getUid();

        DocumentReference userRef = db.collection("Users").document(userId);
        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Boolean hasVoted = documentSnapshot.getBoolean("hasVoted");
                String mobile = documentSnapshot.getString("mobile");

                if (Boolean.TRUE.equals(hasVoted)) {
                    Toast.makeText(this, "You have already voted!", Toast.LENGTH_SHORT).show();
                    submit.setEnabled(false);
                } else if (mobile != null && !mobile.isEmpty()) {
                    sendOTP("+91" + mobile, () -> {
                        showConfirmationDialog(selectedCandidate, userId);
                    });
                } else {
                    Toast.makeText(this, "Mobile number not found for OTP verification", Toast.LENGTH_SHORT).show();
                    submit.setEnabled(true);
                }
            }
        });
    }

    private void showConfirmationDialog(String candidateName, String userId) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Your Vote")
                .setMessage("Are you sure you want to vote for " + candidateName + "?")
                .setPositiveButton("Yes", (dialog, which) -> updateVoteInFirestore(candidateName, userId))
                .setNegativeButton("No", (dialog, which) -> {
                    dialog.dismiss();
                    submit.setEnabled(true);
                })
                .show();
    }

    private void updateVoteInFirestore(String candidateName, String userId) {
        db.collection("Candidates")
                .whereEqualTo("name", candidateName)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        DocumentReference candidateRef = querySnapshot.getDocuments().get(0).getReference();
                        candidateRef.update("votes", com.google.firebase.firestore.FieldValue.increment(1))
                                .addOnSuccessListener(aVoid -> {
                                    db.collection("Users").document(userId)
                                            .update("hasVoted", true)
                                            .addOnSuccessListener(aVoid1 -> {
                                                Toast.makeText(this, "Vote cast successfully!", Toast.LENGTH_SHORT).show();
                                            })
                                            .addOnFailureListener(e -> {
                                                Log.e("FirestoreError", "Failed to update hasVoted: " + e.getMessage());
                                                Toast.makeText(this, "Failed to update user vote!", Toast.LENGTH_SHORT).show();
                                            });
                                })
                                .addOnFailureListener(e -> {
                                    Log.e("FirestoreError", "Failed to update candidate votes: " + e.getMessage());
                                    Toast.makeText(this, "Failed to update candidate votes!", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Toast.makeText(this, "Candidate not found!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendOTP(String phoneNumber, Runnable onVerifiedCallback) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        // Do not auto sign-in to main instance
                        verifyOTPInTempAuth(credential, onVerifiedCallback);
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        Toast.makeText(VotingPage.this, "OTP Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        submit.setEnabled(true);
                    }

                    @Override
                    public void onCodeSent(@NonNull String verId, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        verificationId = verId;
                        promptOTPDialog(onVerifiedCallback);
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void promptOTPDialog(Runnable onVerifiedCallback) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter OTP");

        final EditText otpInput = new EditText(this);
        otpInput.setHint("6-digit OTP");
        otpInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        otpInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        builder.setView(otpInput);

        builder.setPositiveButton("Verify", (dialog, which) -> {
            String otp = otpInput.getText().toString();
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
            verifyOTPInTempAuth(credential, onVerifiedCallback);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.cancel();
            submit.setEnabled(true);
        });

        builder.show();
    }

    private void verifyOTPInTempAuth(PhoneAuthCredential credential, Runnable onVerifiedCallback) {
        try {
            FirebaseOptions options = FirebaseApp.getInstance().getOptions();
            FirebaseApp tempApp;
            try {
                tempApp = FirebaseApp.initializeApp(this, options, "otpAuth");
            } catch (IllegalStateException e) {
                tempApp = FirebaseApp.getInstance("otpAuth");
            }

            FirebaseAuth tempAuth = FirebaseAuth.getInstance(tempApp);
            tempAuth.signInWithCredential(credential)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            onVerifiedCallback.run();
                            tempAuth.signOut();  // Sign out temp auth
                        } else {
                            Toast.makeText(this, "Invalid OTP!", Toast.LENGTH_SHORT).show();
                            submit.setEnabled(true);
                        }
                    });
        } catch (Exception e) {
            Log.e("OTP_ERROR", "Temp Auth Setup Failed: " + e.getMessage());
            Toast.makeText(this, "OTP verification setup failed!", Toast.LENGTH_SHORT).show();
            submit.setEnabled(true);
        }
    }
}
