package com.example.bloodbucket.activities;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.mikhaellopez.circularimageview.CircularImageView;

public class ProfileActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String TAG = "ProfileActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Profile UI
    private CircularImageView profileImageIV;
    private TextView nameTV, emailTV, numberTV, addressTV, bloodTypeTV, dateOfBirthTV, lastDonationDateTV;
    private FloatingActionButton editProfileFAB, backFAB;
    private MaterialCardView profileCV;
    // Data variables
    private Animator currentAnimator;
    private int shortAnimationDuration;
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
        findViewById(R.id.profileFAB).setVisibility(View.GONE);
        nameTV = findViewById(R.id.nameTV);
        emailTV = findViewById(R.id.emailTV);
        numberTV = findViewById(R.id.numberTV);
        addressTV = findViewById(R.id.addressTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        dateOfBirthTV = findViewById(R.id.dateOfBirthTV);
        lastDonationDateTV = findViewById(R.id.lastDonationDateTV);
        editProfileFAB = findViewById(R.id.editProfileFAB);
        backFAB = findViewById(R.id.backFAB);

        bindListeners();
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
        editProfileFAB.setOnClickListener(this);
        profileImageIV.setOnClickListener(this);

        getUserFromSharedPreference();
    }

    private void getUserFromSharedPreference() {
        userModel = utilityClass.getUser();

        showData();
    }

    private void showData() {
        nameTV.setText(userModel.getFullName());
        emailTV.setText(userModel.getEmail());
        numberTV.setText(userModel.getNumber());
        addressTV.setText(userModel.getAddress());
        bloodTypeTV.setText(userModel.getBloodType());
        dateOfBirthTV.setText(userModel.getDateOfBirth());
        lastDonationDateTV.setText(userModel.getLastDonationDate().equals("") ? "-" : userModel.getLastDonationDate());
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
        } else if (v == profileImageIV) {
//            final ImageView expandedImageView = (ImageView) findViewById(
//                    R.id.expanded_image);
//            Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(expandedImageView);
//            expandedImageView.setVisibility(View.VISIBLE);
//            expandedImageView.bringToFront();
//            backFAB.bringToFront();

//            zoomImageFromThumb();
        } else if (v == editProfileFAB) {
            Intent intent = new Intent(activity, LoginSignupActivity.class);
            intent.putExtra("activityName", TAG);
            startActivityForResult(intent, 1);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
        }
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_OK);
        finish();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
               getUserFromSharedPreference();
            }
        }
    }

    
}