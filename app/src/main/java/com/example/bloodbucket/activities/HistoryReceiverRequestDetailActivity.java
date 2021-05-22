package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.DonorRVAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonorStatusModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.RequestModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.bloodbucket.classes.UtilityClass.calculateDateTime;
import static com.example.bloodbucket.classes.UtilityClass.firebaseDB;
import static com.example.bloodbucket.classes.UtilityClass.firebaseRTDB;

@SuppressLint("LongLogTag")
public class HistoryReceiverRequestDetailActivity extends AppCompatActivity implements View.OnClickListener, OnMapReadyCallback  {

    public static final String TAG = "HistoryReceiverRequestDetailActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Status Detail UI
    private TextView statusTV, timeTV, timeTypeTV, addressTV, descriptionTV, bloodTypeTV, quantityTV, donorQuantityTV, getDirectionBN;
    private RecyclerView donorRV;
    private MaterialButton completeBN;
    private LinearLayout completeLL;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Data variables
    private ReceiveBloodRequestModel receiveBloodRequestModel;
    private RequestModel requestModel;
    // Google Map
    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_receiver_request_detail);

        getValuesOnCreate();
        bindUI();
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            requestModel = (RequestModel) bundle.getSerializable("requestModel");
            receiveBloodRequestModel = requestModel.getReceiveBloodRequestModel();
        }
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Status Detail UI
        statusTV = findViewById(R.id.statusTV);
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
        completeLL = findViewById(R.id.completeLL);
        completeBN = findViewById(R.id.completeBN);
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);

        bindListeners();
    }

    private void bindListeners() {
        getDirectionBN.setOnClickListener(this);
        completeBN.setOnClickListener(this);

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
        String requestStatus = receiveBloodRequestModel.requestStatus;
        statusTV.setText(requestStatus.equalsIgnoreCase("Pending") ? "Pending" : requestStatus.equalsIgnoreCase("Accepted") ? "Pending" : "Completed");
        timeTV.setText(calculateDateTime(receiveBloodRequestModel.requestDateTime));
        timeTypeTV.setText(receiveBloodRequestModel.time);
        bloodTypeTV.setText(receiveBloodRequestModel.bloodType);
        quantityTV.setText(receiveBloodRequestModel.number_of_Bottles + (receiveBloodRequestModel.number_of_Bottles == 1 ? " bottle" : " bottles"));
        descriptionTV.setText(receiveBloodRequestModel.description);
        addressTV.setText(receiveBloodRequestModel.bloodBankLocationModel.getAddress());

        if (receiveBloodRequestModel.donorStatusModelList != null) {
            donorQuantityTV.setText(receiveBloodRequestModel.donorStatusModelList.size() + "/" + receiveBloodRequestModel.number_of_Bottles);
            setUpDonorRV();
        } else {
            donorQuantityTV.setText("0/" + receiveBloodRequestModel.number_of_Bottles);
        }

        if (requestStatus.equalsIgnoreCase("Completed")) {
            completeLL.setVisibility(View.GONE);
        }

        setUpMap();
    }

    private void setUpDonorRV() {
        DonorRVAdapter adapter = new DonorRVAdapter(activity, receiveBloodRequestModel.donorStatusModelList);
        donorRV.setAdapter(adapter);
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
        if (v ==  getDirectionBN) {
            String[] arr = receiveBloodRequestModel.bloodBankLocationModel.getAddress().split(",");
//            String uri = "http://maps.google.com/maps?q=loc:" + receiveBloodRequestModel.bloodBankLocationModel.getLatitude() + receiveBloodRequestModel.bloodBankLocationModel.getLongitude() + " (" + arr[0] + ")";
//            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
//            startActivity(intent);

            Uri gmmIntentUri = Uri.parse("geo:" + receiveBloodRequestModel.bloodBankLocationModel.getLatitude() + "," + receiveBloodRequestModel.bloodBankLocationModel.getLongitude() + "?q=" + arr[1].trim());
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            startActivity(mapIntent);
        } else if (v == completeBN) {
            validateCompleteRequest();
        }
    }

    private void validateCompleteRequest() {
        utilityClass.showProgressbar();
        firebaseRTDB.child("Receive-Blood-Request").child(requestModel.getUserID()).child(requestModel.getRequestID())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        ReceiveBloodRequestModel model = snapshot.getValue(ReceiveBloodRequestModel.class);
                        if (model.donorStatusModelList != null) {
                            String msg = "Are you sure you want to complete the request?";
                            for (DonorStatusModel donor: model.donorStatusModelList) {
                                String donorStatus = donor.getDonationStatus();
                                if (donorStatus.equalsIgnoreCase("Pending")) {
                                    msg = "There are some donors who haven't donated yet. Do you still want to complete the request?";
                                }
                            }
                            showCompletionDialog(msg);
                        } else {
                            showCompletionDialog("No donors have been found yet. Do you still want to complete the request?");
                        }
                        utilityClass.hideProgressbar();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(activity, error.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "onCancelled: validateCompleteRequest: " + error);
                        utilityClass.hideProgressbar();
                    }
                });

    }

    private void showCompletionDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("DONATION");
        builder.setMessage(message);
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                completeRequest();
                dialog.dismiss();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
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

    private void completeRequest() {
        utilityClass.showProgressbar();
        firebaseRTDB.child("Receive-Blood-Request").child(requestModel.getUserID()).child(requestModel.getRequestID())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        ReceiveBloodRequestModel model = snapshot.getValue(ReceiveBloodRequestModel.class);
                        Map<String, Object> values = new HashMap<>();
                        if (model.donorStatusModelList != null) {
                            List<DonorStatusModel> donorStatusModelList = new ArrayList<>();
                            for(DonorStatusModel donor: model.donorStatusModelList) {
                                String donorStatus = donor.getDonationStatus();
                                if (donorStatus.equalsIgnoreCase("Pending")) {
                                    donorStatusModelList.add(new DonorStatusModel(
                                            "Rejected",
                                            donor.getDonorUserModel()
                                    ));
                                } else {
                                    donorStatusModelList.add(new DonorStatusModel(
                                            donorStatus,
                                            donor.getDonorUserModel()
                                    ));
                                }
                                values.put("donorStatusModelList", donorStatusModelList);
                                model.setDonorStatusModelList(donorStatusModelList);
                            }
                        }
                        values.put("requestStatus", "Completed");
                        model.setRequestStatus("Completed");
                        firebaseRTDB.child("Receive-Blood-Request").child(requestModel.getUserID()).child(requestModel.getRequestID())
                                .updateChildren(values);
                        firebaseDB.collection("Users").document(requestModel.getUserID()).collection("Receiver-History").document(requestModel.getRequestID()).set(model)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        onBackPressed();
                                        utilityClass.hideProgressbar();
                                    }
                                });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(activity, error.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "onCancelled: completeRequest: " + error);
                        utilityClass.hideProgressbar();
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(activity, "Can not make a phone call permission denied.", Toast.LENGTH_LONG).show();
                }
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}