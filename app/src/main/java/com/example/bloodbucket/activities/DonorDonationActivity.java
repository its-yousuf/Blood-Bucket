package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonateBloodRequestModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.RequestModel;
import com.example.bloodbucket.models.UserModel;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static com.example.bloodbucket.classes.UtilityClass.calculateDateTime;
import static com.example.bloodbucket.classes.UtilityClass.firebaseDB;
import static com.example.bloodbucket.classes.UtilityClass.firebaseRTDB;

public class DonorDonationActivity extends AppCompatActivity implements View.OnClickListener, OnMapReadyCallback {

    public static final String TAG = "DonorDonationActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Donor Donation UI
    private CircularImageView profileImageIV;
    private TextView nameTV, timeTV, timeTypeTV, addressTV, descriptionTV, bloodTypeTV, quantityTV, getDirectionBN;
    private MaterialButton donateBN, cancelBN;
    private Button viewProfileBN;
    private FloatingActionButton callFAB;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Data variables
    private RequestModel requestModel;
    private ReceiveBloodRequestModel receiveBloodRequestModel;
    // Google Map
    private GoogleMap mMap;
    // Profile Dialog UI
    private AlertDialog profileDialog;
    private CircularImageView profile_profileImageIV;
    private TextView profile_nameTV, profile_emailTV, profile_numberTV, profile_addressTV, profile_bloodTypeTV, profile_dateOfBirthTV, profile_lastDonationDateTV;
    private ImageButton profile_closeIB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_donation);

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
        // Donor Donation UI
        profileImageIV = findViewById(R.id.profileImageIV);
        nameTV = findViewById(R.id.nameTV);
        timeTV = findViewById(R.id.timeTV);
        timeTypeTV = findViewById(R.id.timeTypeTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        quantityTV = findViewById(R.id.quantityTV);
        descriptionTV = findViewById(R.id.descriptionTV);
        addressTV = findViewById(R.id.addressTV);
        callFAB = findViewById(R.id.callFAB);
        viewProfileBN = findViewById(R.id.viewProfileBN);
        getDirectionBN = findViewById(R.id.getDirectionBN);
        donateBN = findViewById(R.id.donateBN);
        cancelBN = findViewById(R.id.cancelBN);
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);

        setUpToolbar();
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbarTitleTV.setText("Donation Request Details");

        bindListeners();
    }

        private void bindListeners() {
        callFAB.setOnClickListener(this);
        viewProfileBN.setOnClickListener(this);
        getDirectionBN.setOnClickListener(this);
        donateBN.setOnClickListener(this);
        cancelBN.setOnClickListener(this);

        showData();
    }


    private void showData() {
        Glide.with(activity).load(receiveBloodRequestModel.receiverUserModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);
        nameTV.setText(receiveBloodRequestModel.receiverUserModel.getFullName());
        timeTV.setText(calculateDateTime(receiveBloodRequestModel.requestDateTime));
        timeTypeTV.setText(receiveBloodRequestModel.time);
        bloodTypeTV.setText(receiveBloodRequestModel.bloodType);
        quantityTV.setText(receiveBloodRequestModel.number_of_Bottles + (receiveBloodRequestModel.number_of_Bottles == 1 ? " bottle" : " bottles"));
        descriptionTV.setText(receiveBloodRequestModel.description);
        addressTV.setText(receiveBloodRequestModel.bloodBankLocationModel.getAddress());

        setUpMap();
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
    public void onClick(View v) {
        if (v ==  getDirectionBN) {
            openLocationInGoogleMap();
        } else if (v == viewProfileBN) {
            showProfileDialog();
        } else if (v == callFAB) {
            callBloodReceiver();
        } else if (v == donateBN) {
            showAlertDialog("You are about to donate blood, do you wish to continue?", "Donated");
        } else if (v == cancelBN) {
            showAlertDialog("You are about to cancel the request, do you wish to continue?", "Cancelled");
        }
    }

    private void openLocationInGoogleMap() {
        String[] arr = receiveBloodRequestModel.bloodBankLocationModel.getAddress().split(",");
//        String uri = "http://maps.google.com/maps?q=loc:" + receiveBloodRequestModel.bloodBankLocationModel.getLatitude() + receiveBloodRequestModel.bloodBankLocationModel.getLongitude() + " (" + arr[0] + ")";
//        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
//        startActivity(intent);

        Uri gmmIntentUri = Uri.parse("geo:" + receiveBloodRequestModel.bloodBankLocationModel.getLatitude() + "," + receiveBloodRequestModel.bloodBankLocationModel.getLongitude() + "?q=" + arr[1].trim());
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        startActivity(mapIntent);
    }

    private void showProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_profile, null);
        builder.setView(dialogView);

        bindDialogControls(dialogView);


        profileDialog = builder.create();
        profileDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        profileDialog.setCanceledOnTouchOutside(true);
        profileDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        profileDialog.show();
    }

    private void bindDialogControls(View dialogView) {
        profile_profileImageIV = dialogView.findViewById(R.id.profileImageIV);
        dialogView.findViewById(R.id.profileFAB).setVisibility(View.GONE);
        profile_nameTV = dialogView.findViewById(R.id.nameTV);
        profile_emailTV = dialogView.findViewById(R.id.emailTV);
        profile_numberTV = dialogView.findViewById(R.id.numberTV);
        profile_addressTV = dialogView.findViewById(R.id.addressTV);
        profile_bloodTypeTV = dialogView.findViewById(R.id.bloodTypeTV);
        profile_dateOfBirthTV = dialogView.findViewById(R.id.dateOfBirthTV);
        profile_lastDonationDateTV = dialogView.findViewById(R.id.lastDonationDateTV);
        profile_closeIB = dialogView.findViewById(R.id.dialog_closeIB);

        bindDialogListeners();
    }

    private void bindDialogListeners() {
        profile_closeIB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                profileDialog.dismiss();
            }
        });
        showDialogData();
    }

    private void showDialogData() {
        profile_nameTV.setText(receiveBloodRequestModel.receiverUserModel.getFullName());
        profile_emailTV.setText(receiveBloodRequestModel.receiverUserModel.getEmail());
        profile_numberTV.setText(receiveBloodRequestModel.receiverUserModel.getNumber());
        profile_addressTV.setText(receiveBloodRequestModel.receiverUserModel.getAddress());
        profile_bloodTypeTV.setText(receiveBloodRequestModel.receiverUserModel.getBloodType());
        profile_dateOfBirthTV.setText(receiveBloodRequestModel.receiverUserModel.getDateOfBirth());
        profile_lastDonationDateTV.setText(receiveBloodRequestModel.receiverUserModel.getLastDonationDate().equals("") ? "-" : receiveBloodRequestModel.receiverUserModel.getLastDonationDate());
        Glide.with(activity).load(receiveBloodRequestModel.receiverUserModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profile_profileImageIV);
    }

    private void callBloodReceiver() {
        if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(new String []{Manifest.permission.CALL_PHONE}, 1);
            }
            return;
        }
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + receiveBloodRequestModel.receiverUserModel.getNumber()));
        startActivity(callIntent);
    }

    private void showAlertDialog(String message, String status) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("DONATION");
        builder.setMessage(message);

        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                changeDonorStatus(status);
                dialog.dismiss();
            }
        });

        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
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

    private void changeDonorStatus(String status) {
        utilityClass.showProgressbar();
        UserModel userModel = utilityClass.getUser();
        firebaseRTDB.child("Receive-Blood-Request").child(requestModel.getUserID()).child(requestModel.getRequestID())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        ReceiveBloodRequestModel c_receiveBloodRequestModel = snapshot.getValue(ReceiveBloodRequestModel.class);
                        if (c_receiveBloodRequestModel.requestStatus.equalsIgnoreCase("Pending")) {
                            for (int i = 0; i < c_receiveBloodRequestModel.donorStatusModelList.size(); i++) {
                                String donorId = c_receiveBloodRequestModel.donorStatusModelList.get(i).getDonorUserModel().getDocumentId();
                                if (donorId.equalsIgnoreCase(userModel.getDocumentId())) {
                                    firebaseRTDB.child("Receive-Blood-Request").child(requestModel.getUserID()).child(requestModel.getRequestID())
                                            .child("donorStatusModelList").child(String.valueOf(i)).child("donationStatus").setValue(status)
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void aVoid) {
                                                    if (status.equalsIgnoreCase("Donated")) {
                                                        String currentDate = new SimpleDateFormat("EEE, dd MMM, yyyy", Locale.getDefault()).format(new Date());
                                                        firebaseDB.collection("Users").document(userModel.getDocumentId())
                                                                .update("lastDonationDate", currentDate)
                                                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                    @Override
                                                                    public void onSuccess(Void aVoid) {
                                                                        userModel.setLastDonationDate(currentDate);
                                                                        Gson gson = new Gson();
                                                                        String userJson = gson.toJson(userModel);
                                                                        utilityClass.putValueInSharedPreference("userJson", userJson);
                                                                    }
                                                                });
                                                    }
                                                    DonateBloodRequestModel model = new DonateBloodRequestModel(
                                                            c_receiveBloodRequestModel.receiverUserModel.getFullName(),
                                                            c_receiveBloodRequestModel.receiverUserModel.getNumber(),
                                                            c_receiveBloodRequestModel.bloodType,
                                                            c_receiveBloodRequestModel.time,
                                                            status,
                                                            c_receiveBloodRequestModel.bloodBankLocationModel
                                                    );
                                                    firebaseDB.collection("Users").document(userModel.getDocumentId())
                                                            .collection("Donor-History").document(requestModel.getRequestID()).set(model)
                                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                @Override
                                                                public void onSuccess(Void aVoid) {
                                                                    utilityClass.putValueInSharedPreference("receiveBloodUserId", null);
                                                                    utilityClass.putValueInSharedPreference("receiveBloodRequestId", null);
                                                                    activity.finish();
                                                                    activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
                                                                    utilityClass.hideProgressbar();
                                                                }
                                                            });

                                                }
                                            });
                                }

                            }

                        } else if (c_receiveBloodRequestModel.requestStatus.equalsIgnoreCase("Completed")) {
                            DonateBloodRequestModel model = new DonateBloodRequestModel(
                                    c_receiveBloodRequestModel.receiverUserModel.getFullName(),
                                    c_receiveBloodRequestModel.receiverUserModel.getNumber(),
                                    c_receiveBloodRequestModel.bloodType,
                                    c_receiveBloodRequestModel.time,
                                    "Rejected",
                                    c_receiveBloodRequestModel.bloodBankLocationModel
                            );
                            firebaseDB.collection("Users").document(userModel.getDocumentId())
                                    .collection("Donor-History").document(requestModel.getRequestID()).set(model)
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            utilityClass.putValueInSharedPreference("receiveBloodUserId", null);
                                            utilityClass.putValueInSharedPreference("receiveBloodRequestId", null);
                                            showAlertDialog();
                                            utilityClass.hideProgressbar();
                                        }
                                    });
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(activity, "" + error.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "changeDonorStatus: onCancelled: " + error);
                        utilityClass.hideProgressbar();
                    }
                });
    }

    private void showAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("DONATION");
        builder.setMessage("Unfortunately you did not donate on time, the request has been completed.");

        builder.setNeutralButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                activity.finish();
                activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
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

    @Override
    public void onBackPressed() {
        showExitDialog();
    }

    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("EXIT APPLICATION");
        builder.setMessage("Do you wish to exit the application?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finishAffinity();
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
}