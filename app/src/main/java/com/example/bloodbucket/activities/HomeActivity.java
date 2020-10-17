package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.fragments.LoginFragment;
import com.google.android.material.navigation.NavigationView;
import com.infideap.drawerbehavior.Advance3DDrawerLayout;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "HomeActivity";
    private Activity activity;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Home UI
    private Advance3DDrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageView profileImageIV;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bindViews();
    }

    private void bindViews() {
        activity = this;
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = activity.findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("home");
        // Home UI
        drawerLayout = findViewById(R.id.drawerLayout);
        drawerLayout.setViewRotation(GravityCompat.START, 15); // set degree of Y-rotation ( value : 0 -> 45)
        drawerLayout.setViewScale(GravityCompat.START, 0.9f); //set height scale for main view (0f to 1f)
        drawerLayout.setViewElevation(GravityCompat.START, 20); //set main view elevation when drawer open (dimension)
        drawerLayout.setViewScrimColor(GravityCompat.START, Color.TRANSPARENT); //set drawer overlay coloe (color)
        drawerLayout.setDrawerElevation(20); //set drawer elevation (dimension)
        drawerLayout.setContrastThreshold(3); //set maximum of contrast ratio between white text and background color.
        drawerLayout.setRadius(GravityCompat.START, 25); //set end container's corner radius (dimension)
        navigationView = findViewById(R.id.navigationView);
        profileImageIV = findViewById(R.id.profileImageIV);
        profileImageIV.setClipToOutline(true);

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
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        return true;
    }
}