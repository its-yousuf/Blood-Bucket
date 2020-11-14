package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.infideap.drawerbehavior.Advance3DDrawerLayout;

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
    private ImageView profileImageIV, nav_profileImageIV;
    private TextView nav_nameTV, nav_emailTV, nameTV, addressTV;
    private MaterialCardView donateBloodCV;
    // Data variables
    private UserModel userModel;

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
        profileImageIV = findViewById(R.id.profileImageIV);
        profileImageIV.setClipToOutline(true);
        nameTV = findViewById(R.id.nameTV);
        addressTV = findViewById(R.id.addressTV);
        donateBloodCV = findViewById(R.id.donateBloodCV);
        drawerLayout = findViewById(R.id.drawerLayout);
        drawerLayout.setViewRotation(GravityCompat.START, 15); // set degree of Y-rotation ( value : 0 -> 45)
        drawerLayout.setViewScale(GravityCompat.START, 0.9f); //set height scale for main view (0f to 1f)
        drawerLayout.setViewElevation(GravityCompat.START, 20); //set main view elevation when drawer open (dimension)
        drawerLayout.setViewScrimColor(GravityCompat.START, Color.TRANSPARENT); //set drawer overlay coloe (color)
        drawerLayout.setDrawerElevation(20); //set drawer elevation (dimension)
        drawerLayout.setContrastThreshold(3); //set maximum of contrast ratio between white text and background color.
        drawerLayout.setRadius(GravityCompat.START, 25); //set end container's corner radius (dimension)
        navigationView = findViewById(R.id.navigationView);
        nav_profileImageIV = navigationView.getHeaderView(0).findViewById(R.id.nav_profileImageIV);
        nav_profileImageIV.setClipToOutline(true);
        nav_nameTV = navigationView.getHeaderView(0).findViewById(R.id.nav_emailTV);
        nav_emailTV = navigationView.getHeaderView(0).findViewById(R.id.nav_emailTV);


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
        addressTV.setText(userModel.getAddress());
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);

        nav_nameTV.setText(userModel.getFullName());
        nav_emailTV.setText(userModel.getEmail());
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(nav_profileImageIV);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.nav_profile) {
            startActivity(new Intent(activity, ProfileActivity.class));
        } else if (item.getItemId() == R.id.nav_donate_blood) {
            startActivity(new Intent(activity, DonateBloodActivity.class));
        }

        drawerLayout.closeDrawers();
        return true;
    }

    @Override
    public void onClick(View v) {
        if (v == donateBloodCV) {
            startActivity(new Intent(activity, DonateBloodActivity.class));
        }
    }
}