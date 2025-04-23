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
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Firebase;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;
import com.google.firebase.FirebaseException;


import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RegisterUser extends AppCompatActivity {
    private EditText email, password, fullname, aadhar, voterid, mobile;
    private Button register;
    private FirebaseAuth fAuth;
    private FirebaseFirestore fstore;
    private String verificationId;
    String userID; //unique id assigned to each users

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register_user);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        register = findViewById(R.id.register);
        fullname = findViewById(R.id.fullname);
        aadhar = findViewById(R.id.aadhar);
        voterid = findViewById(R.id.voterid);
        mobile = findViewById(R.id.mobile);
        fAuth = FirebaseAuth.getInstance();
        fstore = FirebaseFirestore.getInstance();


        register.setOnClickListener(view -> {
            String myemail = email.getText().toString().trim();
            String mypass = password.getText().toString().trim();
            String myfullname = fullname.getText().toString().trim();
            String myaadhar = aadhar.getText().toString().trim();
            String myvoter = voterid.getText().toString().trim();
            String mymobile = mobile.getText().toString().trim();

            if (TextUtils.isEmpty(myemail) || TextUtils.isEmpty(mypass) || TextUtils.isEmpty(myfullname) ||
                    TextUtils.isEmpty(myaadhar) || TextUtils.isEmpty(myvoter) || TextUtils.isEmpty(mymobile)) {
                Toast.makeText(RegisterUser.this, "All fields are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (mypass.length() < 6) {
                Toast.makeText(RegisterUser.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔹 Step 1: Check if Aadhar exists in "Aadhar" collection and mobile number matches with linked aadhar or not
            fstore.collection("Aadhar").whereEqualTo("aadhar", myaadhar).get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            // ✅ Aadhar exists, now check if mobile matches
                            String registeredMobile = task.getResult().getDocuments().get(0).getString("mobile");

                            if (registeredMobile != null && registeredMobile.equals(mymobile)) {
                                // ✅ Mobile matches Aadhaar

                                    checkVoterIdExists(myemail, mypass, myfullname, myaadhar, myvoter, mymobile);

                            } else {
                                Toast.makeText(RegisterUser.this, "Mobile number does not match the one linked with Aadhaar!", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(RegisterUser.this, "Invalid Aadhar Number!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(RegisterUser.this, "Error checking Aadhar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );

        });

    }
    private void sendOTP(String phoneNumber, Runnable onVerifiedCallback) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(fAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        fAuth.signInWithCredential(credential)
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {

                                        onVerifiedCallback.run(); // ✅ Proceed with voterID check
                                    } else {
                                        Toast.makeText(RegisterUser.this, "OTP Auto Verification Failed!", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        Toast.makeText(RegisterUser.this, "OTP Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId,
                                           @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        RegisterUser.this.verificationId = verificationId;
                        promptOTPDialog(onVerifiedCallback);
                    }
                }).build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void promptOTPDialog(Runnable onVerifiedCallback) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter OTP");

        final EditText otpInput = new EditText(this);
        otpInput.setHint("6-digit OTP");
        otpInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        otpInput.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        builder.setView(otpInput);

        builder.setPositiveButton("Verify", (dialog, which) -> {
            String otp = otpInput.getText().toString();
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
            fAuth.signInWithCredential(credential)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseAuth.getInstance().signOut();
                            onVerifiedCallback.run();  // ✅ OTP correct, continue registration
                        } else {
                            Toast.makeText(this, "Invalid OTP!", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }



    private void checkVoterIdExists(String myemail, String mypass, String myfullname, String myaadhar, String myvoter, String mymobile) {
        fstore.collection("VoterId").whereEqualTo("voterid", myvoter).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // ✅ Voter ID exists, now check for uniqueness in Users collection
                        checkUniqueAadharAndVoterID(myemail, mypass, myfullname, myaadhar, myvoter, mymobile);
                    } else {
                        Toast.makeText(RegisterUser.this, "Invalid Voter ID!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(RegisterUser.this, "Error checking Voter ID: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
    private void checkUniqueAadharAndVoterID(String myemail, String mypass, String myfullname, String myaadhar, String myvoter, String mymobile) {
        fstore.collection("Users").whereEqualTo("aadhar", myaadhar).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        Toast.makeText(RegisterUser.this, "Aadhar number already registered!", Toast.LENGTH_SHORT).show();
                    } else {
                        // 🔹 Check if Voter ID is unique
                        fstore.collection("Users").whereEqualTo("voterid", myvoter).get()
                                .addOnCompleteListener(task2 -> {
                                    if (task2.isSuccessful() && !task2.getResult().isEmpty()) {
                                        Toast.makeText(RegisterUser.this, "Voter ID already registered!", Toast.LENGTH_SHORT).show();
                                    } else {
                                        // ✅ Aadhar & Voter ID verified, proceed with OTP check

                                        sendOTP("+91" + mymobile, () -> {
                                            registerNewUser(myemail, mypass, myfullname, myaadhar, myvoter, mymobile);

                                        });


                                    }
                                })
                                .addOnFailureListener(e -> Toast.makeText(RegisterUser.this, "Error checking Voter ID: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(RegisterUser.this, "Error checking Aadhar: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }


    private void registerNewUser(String myemail, String mypass, String myfullname, String myaadhar, String myvoter, String mymobile) {

        fAuth.createUserWithEmailAndPassword(myemail, mypass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = fAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            String userID = firebaseUser.getUid();

                            // Creating user data
                            Map<String, Object> user = new HashMap<>();
                            user.put("fullname", myfullname);
                            user.put("aadhar", myaadhar);
                            user.put("voterid", myvoter);
                            user.put("mobile", mymobile);
                            user.put("email", myemail);
                            user.put("hasVoted", false);  // Default voting status

                            // Store user data in Firestore
                            fstore.collection("Users").document(userID)
                                    .set(user)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(RegisterUser.this, "User data saved", Toast.LENGTH_SHORT).show();
                                        FirebaseAuth.getInstance().signOut(); // sign out after storing
                                        startActivity(new Intent(RegisterUser.this, UserLogin.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(RegisterUser.this, "Failed to store user data: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        String errorMessage = Objects.requireNonNull(task.getException()).getMessage();
                        if (errorMessage != null && errorMessage.contains("email address is already in use")) {
                            Toast.makeText(this, "User already exists! Please login.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Registration failed: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

}






