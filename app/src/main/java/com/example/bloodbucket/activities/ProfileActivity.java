package com.example.bloodbucket.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ImageView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.models.UtilityClass;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private Activity activity;
    // Profile UI
    private ImageView profileImageIV;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        bindViews();
    }

    private void bindViews() {
        activity = this;
        // Signup UI
        profileImageIV = findViewById(R.id.profileImageIV);
        profileImageIV.setClipToOutline(true);
    }
}