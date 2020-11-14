package com.example.bloodbucket.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

public class ProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "ProfileActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Profile UI
    private ImageView profileImageIV;
    private TextView nameTV, emailTV, numberTV, addressTV, bloodTypeTV;
    private FloatingActionButton editPhotoFAB, editProfileFAB, backFAB;
    // Data variables
    private UserModel userModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Profile UI
        profileImageIV = findViewById(R.id.profileImageIV);
        profileImageIV.setClipToOutline(true);
        nameTV = findViewById(R.id.nameTV);
        emailTV = findViewById(R.id.emailTV);
        numberTV = findViewById(R.id.numberTV);
        addressTV = findViewById(R.id.addressTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        editPhotoFAB = findViewById(R.id.editPhotoFAB);
        editProfileFAB = findViewById(R.id.editProfileFAB);
        backFAB = findViewById(R.id.backFAB);

        bindListeners();
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
        editPhotoFAB.setOnClickListener(this);
        editProfileFAB.setOnClickListener(this);

        getUserFromSharedPreference();
    }

    private void getUserFromSharedPreference() {
        String userJson = utilityClass.getValueFromSharedPreference("userJson");
        Gson gson = new Gson();
        userModel = gson.fromJson(userJson, UserModel.class);

        showData();
    }

    private void showData() {
        nameTV.setText(userModel.getFullName());
        emailTV.setText(userModel.getEmail());
        numberTV.setText(userModel.getNumber());
        addressTV.setText(userModel.getAddress());
        bloodTypeTV.setText(userModel.getBloodType());
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
        }
    }
}