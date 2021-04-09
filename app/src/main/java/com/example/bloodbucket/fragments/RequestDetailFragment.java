package com.example.bloodbucket.fragments;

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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonorStatusModel;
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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.example.bloodbucket.classes.UtilityClass.calculateDateTime;
import static com.example.bloodbucket.classes.UtilityClass.firebaseDB;
import static com.example.bloodbucket.classes.UtilityClass.firebaseRTDB;

public class RequestDetailFragment extends Fragment implements View.OnClickListener, OnMapReadyCallback {

    public static final String TAG = "RequestDetailFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Request Detail UI
    private CircularImageView profileImageIV;
    private TextView nameTV, timeTV, timeTypeTV, addressTV, descriptionTV, bloodTypeTV, quantityTV, getDirectionBN;
    private MaterialButton donateBN;
    private Button viewProfileBN;
    private FloatingActionButton callFAB;
    private View secondVW;
    // Data variables
    private RequestModel requestModel;
    private ReceiveBloodRequestModel receiveBloodRequestModel;
    private UserModel userModel;
    // Google Map
    private GoogleMap mMap;
    // Profile Dialog UI
    private AlertDialog profileDialog;
    private CircularImageView profile_profileImageIV;
    private TextView profile_nameTV, profile_emailTV, profile_numberTV, profile_addressTV, profile_bloodTypeTV, profile_dateOfBirthTV, profile_lastDonationDateTV;
    private ImageButton profile_closeIB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_request_detail, container, false);
        
        getValuesOnCreate();
        bindUI(view);
        return view;
    }
    
    private void getValuesOnCreate() {
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            requestModel = (RequestModel) bundle.getSerializable("requestModel");
            receiveBloodRequestModel = requestModel.getReceiveBloodRequestModel();
        }
    }

    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // Request Detail UI
        profileImageIV = view.findViewById(R.id.profileImageIV);
        nameTV = view.findViewById(R.id.nameTV);
        timeTV = view.findViewById(R.id.timeTV);
        timeTypeTV = view.findViewById(R.id.timeTypeTV);
        bloodTypeTV = view.findViewById(R.id.bloodTypeTV);
        quantityTV = view.findViewById(R.id.quantityTV);
        descriptionTV = view.findViewById(R.id.descriptionTV);
        addressTV = view.findViewById(R.id.addressTV);
        callFAB = view.findViewById(R.id.callFAB);
        viewProfileBN = view.findViewById(R.id.viewProfileBN);
        getDirectionBN = view.findViewById(R.id.getDirectionBN);
        secondVW = view.findViewById(R.id.secondVW);
        donateBN = view.findViewById(R.id.donateBN);

        bindListeners();
    }

    private void bindListeners() {
        callFAB.setOnClickListener(this);
        viewProfileBN.setOnClickListener(this);
        getDirectionBN.setOnClickListener(this);
        donateBN.setOnClickListener(this);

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

        userModel = utilityClass.getUser();
        if (!userModel.getId().equals(receiveBloodRequestModel.receiverUserModel.getId())) {
            callFAB.setVisibility(View.VISIBLE);
            viewProfileBN.setVisibility(View.VISIBLE);
            secondVW.setVisibility(View.VISIBLE);
            donateBN.setVisibility(View.VISIBLE);
        }

        setUpMap();
    }

    private void setUpMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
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
        } else if (v == donateBN) {
            validateDonor();
        } else if (v == viewProfileBN) {
            showProfileDialog();
        } else if (v == callFAB) {
            callBloodReceiver();
        }
    }

    private void openLocationInGoogleMap() {
        String[] arr = receiveBloodRequestModel.bloodBankLocationModel.getAddress().split(",");
        String uri = "http://maps.google.com/maps?q=loc:" + receiveBloodRequestModel.bloodBankLocationModel.getLatitude() + receiveBloodRequestModel.bloodBankLocationModel.getLongitude() + " (" + arr[0] + ")";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        startActivity(intent);
    }

    private void validateDonor() {
        if (!userModel.getBloodType().equals(receiveBloodRequestModel.bloodType)) {
            showAlertDialog("Sorry, seems like your blood type doesn't match the required blood type.");
        } else if (!isAbleToDonate(userModel.getLastDonationDate())) {
            showAlertDialog("Sorry, seems like your 90 days duration is still not completed yet, since the last time you donated.");
        }
        else {
            Map<String, Object> arguments = new HashMap<>();
            arguments.put("activityName", TAG);
            arguments.put("requestModel", requestModel);
            utilityClass.setUpFragment(new QuestionnaireFragment(), QuestionnaireFragment.TAG, R.anim.slide_in_left, R.anim.slide_out_left, R.anim.slide_in_right, R.anim.slide_out_right, arguments, (String) null);
        }
    }

    private void showAlertDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("DONATION");
        builder.setMessage(message);

        builder.setNeutralButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                activity.onBackPressed();
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private boolean isAbleToDonate(String date) {
        if (date.equals("")) {
            return true;
        }
        SimpleDateFormat formatter = new SimpleDateFormat("EEE, dd MMM, yyyy");
        Date requestDate = null;
        try {
            requestDate = formatter.parse(date);
        } catch (ParseException e) {
            Log.e(TAG, "isAbleToDonate: " + e);
            e.printStackTrace();
            return false;
        }
        long different = System.currentTimeMillis() - requestDate.getTime();
        long days = TimeUnit.DAYS.convert(different, TimeUnit.MILLISECONDS);

        if (days <= 90)
            return false;
        else return true;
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
}