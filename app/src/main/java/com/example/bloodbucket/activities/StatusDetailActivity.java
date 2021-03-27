package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class StatusDetailActivity extends AppCompatActivity implements View.OnClickListener, OnMapReadyCallback  {

    public static final String TAG = "StatusDetailActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Status Detail UI
    private TextView statusTV, nameTV, timeTV, timeTypeTV, addressTV, descriptionTV, bloodTypeTV, quantityTV, donorQuantityTV;
    private Button getDirectionBN;
    private RecyclerView donorRV;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Data variables
    private ReceiveBloodRequestModel receiveBloodRequestModel;
    // Google Map
    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status_detail);

        getValuesOnCreate();
        bindUI();
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            receiveBloodRequestModel = (ReceiveBloodRequestModel) bundle.getSerializable("receiveBloodRequestModel");
        }
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Status Detail UI
        statusTV = findViewById(R.id.statusTV);
        nameTV = findViewById(R.id.nameTV);
        timeTV = findViewById(R.id.timeTV);
        timeTypeTV = findViewById(R.id.timeTypeTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        quantityTV = findViewById(R.id.quantityTV);
        descriptionTV = findViewById(R.id.descriptionTV);
        addressTV = findViewById(R.id.addressTV);
        donorQuantityTV = findViewById(R.id.donorsQuantityTV);
        getDirectionBN = findViewById(R.id.getDirectionBN);
        donorRV = findViewById(R.id.donorRV);
        donorRV.setHasFixedSize(true);
        donorRV.setLayoutManager(new LinearLayoutManager(this));
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);

        bindListeners();
    }

    private void bindListeners() {
        getDirectionBN.setOnClickListener(this);

        setUpToolbar();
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
        statusTV.setText(receiveBloodRequestModel.requestStatus);
        nameTV.setText(receiveBloodRequestModel.receiverUserModel.getFullName());
        timeTV.setText(calculateDateTime(receiveBloodRequestModel.requestDateTime));
        timeTypeTV.setText(receiveBloodRequestModel.time);
        bloodTypeTV.setText(receiveBloodRequestModel.bloodType);
        quantityTV.setText(receiveBloodRequestModel.number_of_Bottles + (receiveBloodRequestModel.number_of_Bottles == 1 ? " bottle" : " bottles"));
        descriptionTV.setText(receiveBloodRequestModel.description);
        addressTV.setText(receiveBloodRequestModel.bloodBankLocationModel.getAddress());

        UserModel userModel = utilityClass.getUser();

        setUpMap();
    }

    private String calculateDateTime(String date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy, hh:mm a");
        Date requestDate = null;
        try {
            requestDate = formatter.parse(date);
        } catch (ParseException e) {
            Log.e(TAG, "calculateDateTime: " + e);
            e.printStackTrace();
            return date;
        }
        long different = System.currentTimeMillis() - requestDate.getTime();

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;
        different = different % daysInMilli;

        long elapsedHours = different / hoursInMilli;
        different = different % hoursInMilli;

        long elapsedMinutes = different / minutesInMilli;
        different = different % minutesInMilli;

        long elapsedSeconds = different / secondsInMilli;

        String output = "";
        if (elapsedDays > 0) output += elapsedDays + (elapsedDays == 1 ? " day" : " days");
        else if (elapsedHours > 0) output += elapsedHours + (elapsedHours == 1 ? " hour" : " hours");
        else if (elapsedMinutes > 0) output += elapsedMinutes + (elapsedMinutes == 1 ? " minute" : " minutes");
        else if (elapsedSeconds > 0) output += elapsedSeconds + (elapsedSeconds == 1 ? " second" : " seconds");

        return output + " ago";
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
        LatLng bloodBankLatLng = new LatLng(receiveBloodRequestModel.bloodBankLocationModel.getLatitude(), receiveBloodRequestModel.bloodBankLocationModel.getLongitude());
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

    @Override
    public void onClick(View v) {
        String[] arr = receiveBloodRequestModel.bloodBankLocationModel.getAddress().split(",");
        if (v ==  getDirectionBN) {
            String uri = "http://maps.google.com/maps?q=loc:" + receiveBloodRequestModel.bloodBankLocationModel.getLatitude() + receiveBloodRequestModel.bloodBankLocationModel.getLongitude() + " (" + arr[0] + ")";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            startActivity(intent);
        }
    }
}