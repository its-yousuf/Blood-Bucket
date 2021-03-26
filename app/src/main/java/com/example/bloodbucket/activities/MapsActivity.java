package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.models.BloodBankLocationModel;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Arrays;

@SuppressLint("MissingPermission")
public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, View.OnClickListener {

    public static final String TAG = "MapsActivity";
    private Activity activity;
    // Maps UI
    private FloatingActionButton backFAB, doneFAB;
    private RelativeLayout pickUpRL;
    private AutocompleteSupportFragment pickUpFragment;
    // Google map variables
    private GoogleMap mMap;
    private static final float DEFAULT_ZOOM = 15f;
    private FusedLocationProviderClient fusedLocationClient;
    // Data variables
    private String hospitalAddress;
    private BloodBankLocationModel bloodBankLocationModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        // Maps UI
        backFAB = findViewById(R.id.backFAB);
        doneFAB = findViewById(R.id.doneFAB);
        pickUpFragment = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.hospitalFragment);
        pickUpRL = findViewById(R.id.hospitalRL);

        bindListeners();
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
        doneFAB.setOnClickListener(this);

        setUpMap();
    }

    private void setUpMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        setUpPlacesAPI();
    }

    private void setUpPlacesAPI() {
        // Places variables
        Places.initialize(getApplicationContext(), getResources().getString(R.string.google_maps_key));
        PlacesClient placesClient = Places.createClient(activity);
        pickUpFragment.setCountry("PK");
        pickUpFragment.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.ADDRESS, Place.Field.LAT_LNG));
        pickUpFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(Place place) {
                // TODO: Get info about the selected place.
                Log.e(TAG, "Place: " + place.getName() + ", " + place.getId());
                doneFAB.setVisibility(View.VISIBLE);
                pickUpFragment.setText(place.getAddress());
                bloodBankLocationModel = new BloodBankLocationModel(
                        place.getName() + ", " + place.getAddress(),
                        place.getLatLng().latitude,
                        place.getLatLng().longitude);
                setMarkerAndMoveCamera(place.getLatLng(), "Selected Hospital");
//                setMarkerAndMoveCamera(place.getLatLng(), "Pick up Location");
//                pickUpLatLng = place.getLatLng();
//                fragmentExecuted = true;
            }

            @Override
            public void onError(Status status) {
                // TODO: Handle the error.
                Log.e(TAG, "An error occurred: " + status);
            }
        });
        pickUpFragment.getView().findViewById(R.id.places_autocomplete_clear_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doneFAB.setVisibility(View.GONE);
                pickUpFragment.setText("");
            }
        });
    }

    private void setMarkerAndMoveCamera(LatLng latLng, String locationTitle) {
        mMap.clear();
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, DEFAULT_ZOOM));
        MarkerOptions options = new MarkerOptions()
                .position(latLng).draggable(true)
                .title(locationTitle);
        mMap.addMarker(options);
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */

    private boolean locationPermissionCheck() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(new String []{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            }
            return false;
        }
        return true;
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (!locationPermissionCheck()) {
            return;
        }
        mMap.setMyLocationEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        getCurrentLocation();
    }

    private void getCurrentLocation() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        if (!locationPermissionCheck()) {
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        // Got last known location. In some rare situations this can be null.
                        if (location != null) {
                            // Logic to handle location object
                            LatLng coordinate = new LatLng(location.getLatitude(), location.getLongitude()); //Store these lat lng values somewhere. These should be constant.
                            CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngZoom(coordinate, DEFAULT_ZOOM);
                            mMap.animateCamera(cameraUpdate);
                        } else {
                            Log.e(TAG, "getCurrentLocation: onSuccess: No location found");
                            Toast.makeText(activity, "Current location not found.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
        } else if (v == doneFAB) {
            Intent intent = new Intent();
            intent.putExtra("hospitalLocationModel", bloodBankLocationModel);
            setResult(RESULT_OK, intent);
            finish();
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            boolean allPermissionsGiven = true;
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    onBackPressed();
                    allPermissionsGiven = false;
                    Toast.makeText(activity, "Enable location services.", Toast.LENGTH_SHORT).show();
                }
            }
            if (allPermissionsGiven) {
                onMapReady(mMap);
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!locationPermissionCheck()) {
            return;
        }
    }
}