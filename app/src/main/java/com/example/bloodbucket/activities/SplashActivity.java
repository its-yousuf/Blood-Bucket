package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.UserModel;
import com.google.gson.Gson;

public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "SplashActivity";
    private Activity activity;
    private UtilityClass utilityClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(this);

        if (utilityClass.checkAllPermissions()) {
            checkIfAlreadyLoggedIn();
        }
    }

    private void checkIfAlreadyLoggedIn() {
        String userJson = utilityClass.getValueFromSharedPreference("userJson");
        Gson gson = new Gson();
        UserModel userModel = gson.fromJson(userJson, UserModel.class);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (userModel != null) {
                    startActivity(new Intent(activity, HomeActivity.class));
                } else {
                    startActivity(new Intent(activity, LoginSignupActivity.class));
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                }
                finish();
            }
        },2000 );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            boolean areAllPermissionGranted = true;
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    areAllPermissionGranted = false;
                }
            }
            if (!areAllPermissionGranted) {
                Toast.makeText(activity, "Permissions were not granted, some features will be disabled.", Toast.LENGTH_LONG).show();
            }
            checkIfAlreadyLoggedIn();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}