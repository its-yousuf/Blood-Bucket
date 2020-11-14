package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.chaos.view.PinView;
import com.example.bloodbucket.R;
import com.example.bloodbucket.models.UserModel;
import com.example.bloodbucket.classes.UtilityClass;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;

public class OTPActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "OTPActivity";
    private static final String LOGIN_TAG = "LoginFragment";
    private static final String SIGNUP_TAG = "SignupFragment";
    private static final String PROFILE_TAG = "OTPActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // OTP UI
    private FloatingActionButton backFAB;
    private PinView codePV;
    private TextView numberTV;
    private RelativeLayout mainRL;
    private Snackbar resendCodeSB;
    // Firebase variables
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseDB;
    private StorageReference firebaseST;
    private String firebaseVerificationId;
    // Data variables
    private String activityName;
    private UserModel userModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        getValuesOnCreate();

    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            activityName = bundle.getString("activityName", null);
            userModel = (UserModel) bundle.getSerializable("userModel");
//            if (activityName.equalsIgnoreCase(ProfileTAG)) {
//                oldNumber = bundle.getString("oldNumber", null);
//            }
        }

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // OTP UI
        backFAB = findViewById(R.id.backFAB);
        codePV = findViewById(R.id.otpCodePV);
        numberTV = findViewById(R.id.numberTV);
        numberTV.setText(getString(R.string.otp_code_text) + " " + userModel.getNumber());
        mainRL = findViewById(R.id.mainRL);
        // Firebase variables
        firebaseAuth = FirebaseAuth.getInstance();
//        firebaseAuth.getFirebaseAuthSettings().setAppVerificationDisabledForTesting(true);
//        firebaseAuth.getFirebaseAuthSettings().forceRecaptchaFlowForTesting(false);
        firebaseDB = FirebaseFirestore.getInstance();
        firebaseST = FirebaseStorage.getInstance().getReference();

        setUpPVTextWatcher();
    }

    private void setUpPVTextWatcher() {
        codePV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(final Editable editable) {
                if (editable.length() == 6) {
                    utilityClass.hideSoftKeyboard();
                    verifyCode(editable.toString());
                }
            }
        });

        sendVerificationCode("+92" + userModel.getNumber().substring(1));
    }

    private void verifyCode(String code){
        try {
//            progressDialog.show();
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(firebaseVerificationId, code);
            signInWithCredential(credential);
        } catch (Exception e){
            Log.e(TAG, "verifyCode: " + e);
            Toast.makeText(activity, "Invalid Code", Toast.LENGTH_SHORT).show();
//            progressDialog.dismiss();
        }
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            if (activityName.equalsIgnoreCase(LOGIN_TAG)) {
                                loginUser();
                            } else if (activityName.equalsIgnoreCase(SIGNUP_TAG)) {
                                signupUser();
                            } else if (activityName.equalsIgnoreCase(PROFILE_TAG)) {
                                updateUserProfile();
                            }
                        } else {
                            Toast.makeText(getApplicationContext(), "Invalid Code", Toast.LENGTH_LONG).show();
//                            progressDialog.dismiss();
                        }
                    }
                });
    }

    private void loginUser() {
        Gson gson = new Gson();
        String userJson = gson.toJson(userModel);
        utilityClass.putValueInSharedPreference("userJson", userJson);
        finishAffinity();
        startActivity(new Intent(activity, HomeActivity.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
//        progressDialog.dismiss();
    }

    private void signupUser() {
        ByteArrayOutputStream byteArray = new ByteArrayOutputStream();
        Bitmap bitmap = BitmapFactory.decodeFile(userModel.getProfileImageURL(), new BitmapFactory.Options());
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArray);
        final StorageReference imageRef = firebaseST.child("profile_photo_" + firebaseAuth.getUid());
        imageRef.putBytes(byteArray.toByteArray())
                .addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                        imageRef.getDownloadUrl()
                                .addOnCompleteListener(new OnCompleteListener<Uri>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Uri> task) {
                                        userModel.setProfileImageURL(task.getResult().toString());
                                        firebaseDB.collection("Users").document(firebaseAuth.getUid()).set(userModel)
                                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                    @Override
                                                    public void onSuccess(Void aVoid) {
                                                        Toast.makeText(activity, "User signed up successfully.", Toast.LENGTH_SHORT).show();
                                                        setResult(RESULT_OK);
                                                        finish();
                                                    }
                                                });
                                    }
                                });
                    }
                });

    }

    private void updateUserProfile() {

    }

    private void sendVerificationCode(final String number){
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                number,
                60,
                TimeUnit.SECONDS,
                activity,
                mCallBack
        );
//        PhoneAuthOptions options =
//                PhoneAuthOptions.newBuilder(firebaseAuth)
//                        .setPhoneNumber(number)       // Phone number to verify
//                        .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
//                        .setActivity(activity)                 // Activity (for callback binding)
//                        .setCallbacks(mCallBack)          // OnVerificationStateChangedCallbacks
//                        .build();
//        PhoneAuthProvider.verifyPhoneNumber(options);
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                showResendCodeSnackBar(number);
            }
        }, 60000);
    }

    private void showResendCodeSnackBar(final String number) {
        resendCodeSB = Snackbar.make(mainRL, "Resend Code", Snackbar.LENGTH_INDEFINITE);
        resendCodeSB.setAction("SEND", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendVerificationCode(number);
            }
        });
        resendCodeSB.show();
    }

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks
            mCallBack = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        @Override
        public void onCodeSent(String verificationID, PhoneAuthProvider.ForceResendingToken forceResendingToken) {
            super.onCodeSent(verificationID, forceResendingToken);
            firebaseVerificationId = verificationID;
        }

        @Override
        public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {
            String code = phoneAuthCredential.getSmsCode();
            if (code != null){
                verifyCode(code);
            }
        }

        @Override
        public void onVerificationFailed(FirebaseException e) {
            Toast.makeText(activity, "Not an authorized user", Toast.LENGTH_LONG).show();
            Log.e(TAG, "onVerificationFailed: " + e);
        }
    };

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
        }
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
    }
}