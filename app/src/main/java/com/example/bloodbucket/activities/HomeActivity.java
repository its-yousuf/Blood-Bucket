package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.infideap.drawerbehavior.Advance3DDrawerLayout;
import com.mikhaellopez.circularimageview.CircularImageView;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, View.OnClickListener {

    private static final String TAG = "HomeActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Home UI
    private Advance3DDrawerLayout drawerLayout;
    private NavigationView navigationView;
    private CircularImageView profileImageIV;
    private TextView nameTV, bloodTypeTV;
    private MaterialCardView donateBloodCV, receiveBloodCV;
    private LinearLayout mainLL;
    // Data variables
    private UserModel userModel;
    private String donateBloodRequestId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = activity.findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("home");
        // Home UI
        mainLL = findViewById(R.id.mainLL);
        profileImageIV = findViewById(R.id.profileImageIV);
        findViewById(R.id.profileFAB).setVisibility(View.GONE);
        nameTV = findViewById(R.id.nameTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        donateBloodCV = findViewById(R.id.donateBloodCV);
        receiveBloodCV = findViewById(R.id.receiveBloodCV);
        drawerLayout = findViewById(R.id.drawerLayout);
        drawerLayout.setViewRotation(GravityCompat.START, 15); // set degree of Y-rotation ( value : 0 -> 45)
        drawerLayout.setViewScale(GravityCompat.START, 0.9f); //set height scale for main view (0f to 1f)
        drawerLayout.setViewElevation(GravityCompat.START, 20); //set main view elevation when drawer open (dimension)
        drawerLayout.setViewScrimColor(GravityCompat.START, Color.TRANSPARENT); //set drawer overlay coloe (color)
        drawerLayout.setDrawerElevation(20); //set drawer elevation (dimension)
        drawerLayout.setContrastThreshold(3); //set maximum of contrast ratio between white text and background color.
        drawerLayout.setRadius(GravityCompat.START, 25); //set end container's corner radius (dimension)
        navigationView = findViewById(R.id.navigationView);

        setUpToolbar();
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        bindListeners();
    }

    private void bindListeners() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.setDrawerIndicatorEnabled(true);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);
        donateBloodCV.setOnClickListener(this);
        receiveBloodCV.setOnClickListener(this);
        mainLL.setOnClickListener(this);

        getUserFromSharedPreference();
    }

    private void getUserFromSharedPreference() {
        String userJson = utilityClass.getValueFromSharedPreference("userJson");
        Gson gson = new Gson();
        userModel = gson.fromJson(userJson, UserModel.class);
        donateBloodRequestId = utilityClass.getValueFromSharedPreference("donateBloodRequestId");
        showData();
    }

    private void showData() {
        nameTV.setText(userModel.getFullName());
        bloodTypeTV.setText(userModel.getBloodType());
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);

        if (donateBloodRequestId != null) {
            openDonateBloodActivity();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.nav_profile) {
            openProfileActivity();
        } else if (item.getItemId() == R.id.nav_donate_blood) {
            openDonateBloodActivity();
        } else if (item.getItemId() == R.id.nav_logout) {
            showLogoutDialog();
        }

        drawerLayout.closeDrawers();
        return true;
    }

    @Override
    public void onClick(View v) {
        if (v == donateBloodCV) {
            openDonateBloodActivity();
        } else if (v == receiveBloodCV) {
            openReceiveBloodActivity();
        } else if (v == mainLL) {
            openProfileActivity();
        }
    }

    private void openDonateBloodActivity() {
        startActivity(new Intent(activity, DonateBloodActivity.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
    }

    private void openProfileActivity() {
        startActivityForResult(new Intent(activity, ProfileActivity.class), 1);
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
    }

    private void openReceiveBloodActivity() {
        startActivity(new Intent(activity, ReceiveBloodActivity.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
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

    @Override
    public void onBackPressed() {
//        super.onBackPressed();
        showExitDialog();
    }

    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(R.string.dialog_exit_title);
        builder.setMessage(R.string.dialog_exit_msg);
        builder.setPositiveButton(R.string.yes_text, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finishAffinity();
            }
        });
        builder.setNegativeButton(R.string.no_text, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void showLogoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(R.string.dialog_logout_title);
        builder.setMessage(R.string.dialog_logout_msg);
        builder.setPositiveButton(R.string.logout_text, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                logoutMethod();
            }
        });
        builder.setNegativeButton(R.string.cancel_text, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void logoutMethod() {
        utilityClass.clearSharedPreference();
        startActivity(new Intent(activity, LoginSignupActivity.class));
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
        finish();
    }
}