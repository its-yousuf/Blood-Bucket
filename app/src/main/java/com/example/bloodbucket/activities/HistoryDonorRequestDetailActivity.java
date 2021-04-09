package com.example.bloodbucket.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonateBloodRequestModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import static com.example.bloodbucket.classes.UtilityClass.calculateDateTime;

@SuppressLint("LongLogTag")
public class HistoryDonorRequestDetailActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "HistoryDonorRequestDetailActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Request Detail UI
    private TextView nameTV, statusTV, timeTV, timeTypeTV, addressTV, bloodTypeTV;
    private FloatingActionButton callFAB;
    private LinearLayout bloodBankLL;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Data variables
    private DonateBloodRequestModel donateBloodRequestModel;
    // Google Map
    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_donor_request_detail);

        getValuesOnCreate();
        bindUI();
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            donateBloodRequestModel = (DonateBloodRequestModel) bundle.getSerializable("donateBloodRequestModel");
        }
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Status Detail UI
        nameTV = findViewById(R.id.nameTV);
        statusTV = findViewById(R.id.statusTV);
        timeTV = findViewById(R.id.timeTV);
        timeTypeTV = findViewById(R.id.timeTypeTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        addressTV = findViewById(R.id.addressTV);
        callFAB = findViewById(R.id.callFAB);
        bloodBankLL = findViewById(R.id.bloodBankLL);
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);

        bindListeners();
    }

    private void bindListeners() {
        callFAB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callBloodReceiver();
            }
        });

        setUpToolbar();
    }


    private void callBloodReceiver() {
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(new String []{Manifest.permission.CALL_PHONE}, 1);
            }
            return;
        }
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + donateBloodRequestModel.number));
        startActivity(callIntent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            boolean permissionGranted = true;
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    permissionGranted = false;
                }
            }
            if (!permissionGranted) {
                Toast.makeText(activity, "Can not make a phone call permission denied.", Toast.LENGTH_LONG).show();
            } else {
                callBloodReceiver();
            }

        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbarTitleTV.setText("Request Details");

        showData();
    }

    private void showData() {
        nameTV.setText(donateBloodRequestModel.name);
        statusTV.setText(donateBloodRequestModel.requestStatus);
        timeTV.setText(calculateDateTime(donateBloodRequestModel.requestDateTime));
        timeTypeTV.setText(donateBloodRequestModel.time == null ? "-" : donateBloodRequestModel.time);
        bloodTypeTV.setText(donateBloodRequestModel.bloodType);

        if (donateBloodRequestModel.bloodBankLocationModel == null) {
            bloodBankLL.setVisibility(View.GONE);
            callFAB.setVisibility(View.GONE);
        } else if (donateBloodRequestModel.bloodBankLocationModel != null) {
            addressTV.setText(donateBloodRequestModel.bloodBankLocationModel.getAddress());
            setUpMap();
        }
    }

    private void setUpMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setAllGesturesEnabled(false);
        mMap.setOnMapClickListener(null);
        mMap.setOnMarkerClickListener(null);
        mMap.getUiSettings().setMapToolbarEnabled(false);
        mMap.getUiSettings().setZoomControlsEnabled(false);
        LatLng bloodBankLatLng = new LatLng(donateBloodRequestModel.bloodBankLocationModel.getLatitude(), donateBloodRequestModel.bloodBankLocationModel.getLongitude());
        MarkerOptions bloodBankMarker = new MarkerOptions()
                .position(bloodBankLatLng)
                .draggable(false)
                .icon(bitmapDescriptorFromVector(R.drawable.ic_blood_bank_48dp));
        mMap.addMarker(bloodBankMarker);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(bloodBankLatLng, 15f));
    }

    private BitmapDescriptor bitmapDescriptorFromVector(int vectorResId) {
        Drawable vectorDrawable = ContextCompat.getDrawable(activity, vectorResId);
        vectorDrawable.setBounds(0, 0, vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight());
        Bitmap bitmap = Bitmap.createBitmap(vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
    }
}