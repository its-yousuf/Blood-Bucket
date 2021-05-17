package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.RequestRVAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonateBloodRequestModel;
import com.example.bloodbucket.models.DonorStatusModel;
import com.example.bloodbucket.models.RequestModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.infideap.drawerbehavior.Advance3DDrawerLayout;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.example.bloodbucket.classes.UtilityClass.firebaseDB;
import static com.example.bloodbucket.classes.UtilityClass.firebaseRTDB;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, View.OnClickListener {

    public static final String TAG = "HomeActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Home UI
    private Advance3DDrawerLayout drawerLayout;
    private NavigationView navigationView;
    private CircularImageView profileImageIV;
    private TextView nameTV, bloodTypeTV, noRequestTV;
    private MaterialCardView donateBloodCV, receiveBloodCV;
    private MaterialButton refreshBN;
    private LinearLayout mainLL;
    private SwipeRefreshLayout swipeRL;
    private NestedScrollView homeNSV;
    private RecyclerView requestRV;
    // Data variables
    private UserModel userModel;
    private String donateBloodRequestId, receiveBloodRequestId, receiveBloodUserId;
    private List<RequestModel> requestModelList;
    private boolean executedOnce = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bindUI();
    }

    @SuppressLint("NewApi")
    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = activity.findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("home");
        // Home UI
        mainLL = findViewById(R.id.mainLL);
        homeNSV = findViewById(R.id.homeNSV);
        swipeRL = findViewById(R.id.swipeRL);
        swipeRL.setColorSchemeColors(getColor(R.color.colorPrimaryDark), getColor(R.color.colorPrimary), getColor(R.color.colorPrimaryLight));
        profileImageIV = findViewById(R.id.profileImageIV);
        findViewById(R.id.profileFAB).setVisibility(View.GONE);
        noRequestTV = findViewById(R.id.noRequestTV);
        nameTV = findViewById(R.id.nameTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        donateBloodCV = findViewById(R.id.donateBloodCV);
        receiveBloodCV = findViewById(R.id.receiveBloodCV);
        refreshBN = findViewById(R.id.refreshBN);
        drawerLayout = findViewById(R.id.drawerLayout);
        drawerLayout.setViewRotation(GravityCompat.START, 15); // set degree of Y-rotation ( value : 0 -> 45)
        drawerLayout.setViewScale(GravityCompat.START, 0.9f); //set height scale for main view (0f to 1f)
        drawerLayout.setViewElevation(GravityCompat.START, 20); //set main view elevation when drawer open (dimension)
        drawerLayout.setViewScrimColor(GravityCompat.START, Color.TRANSPARENT); //set drawer overlay coloe (color)
        drawerLayout.setDrawerElevation(20); //set drawer elevation (dimension)
        drawerLayout.setContrastThreshold(3); //set maximum of contrast ratio between white text and background color.
        drawerLayout.setRadius(GravityCompat.START, 25); //set end container's corner radius (dimension)
        navigationView = findViewById(R.id.navigationView);
        requestRV = findViewById(R.id.requestRV);
        requestRV.setNestedScrollingEnabled(false);
        requestRV.setHasFixedSize(true);
        requestRV.setLayoutManager(new LinearLayoutManager(this));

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
        refreshBN.setOnClickListener(this);
        mainLL.setOnClickListener(this);
        swipeRL.setOnRefreshListener(refreshListener);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            homeNSV.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    if (scrollY == 0)
                        swipeRL.setEnabled(true);
                    else
                        swipeRL.setEnabled(false);

                }
            });
        }


        getUserFromSharedPreference();
    }

    private SwipeRefreshLayout.OnRefreshListener refreshListener = new SwipeRefreshLayout.OnRefreshListener() {
        @Override
        public void onRefresh() {
            swipeRL.setRefreshing(false);
            refreshMethod();
        }
    };

    private void refreshMethod() {
        utilityClass.showProgressbar();
        executedOnce = false;
        refreshBN.setVisibility(View.GONE);
        firebaseRTDB.child("Receive-Blood-Request").removeEventListener(allPendingRequestsListener);
        firebaseRTDB.child("Receive-Blood-Request").addValueEventListener(allPendingRequestsListener);
    }

    private void getUserFromSharedPreference() {
        userModel = utilityClass.getUser();
        donateBloodRequestId = utilityClass.getValueFromSharedPreference("donateBloodRequestId");
        receiveBloodUserId = utilityClass.getValueFromSharedPreference("receiveBloodUserId");
        receiveBloodRequestId = utilityClass.getValueFromSharedPreference("receiveBloodRequestId");
        showData();
    }

    private void showData() {
        nameTV.setText(userModel.getFullName());
        bloodTypeTV.setText(userModel.getBloodType());
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);

        utilityClass.showProgressbar();
        firebaseRTDB.child("Receive-Blood-Request").addValueEventListener(allPendingRequestsListener);

        if (receiveBloodUserId != null && receiveBloodRequestId != null) {
            openDonorDonationActivity();
        } else if (donateBloodRequestId != null) {
            openActivityWithAnimation(DonateBloodActivity.class);
        }
    }

    private void openDonorDonationActivity() {
        utilityClass.showProgressbar();
        firebaseRTDB.child("Receive-Blood-Request").child(receiveBloodUserId).child(receiveBloodRequestId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String requestStatus = snapshot.child("requestStatus").getValue(String.class);
                        ReceiveBloodRequestModel c_receiveBloodRequestModel = snapshot.getValue(ReceiveBloodRequestModel.class);
                        if (requestStatus.equalsIgnoreCase("Pending")) {
                            Intent intent = new Intent(activity, DonorDonationActivity.class);
                            intent.putExtra("requestModel", new RequestModel(receiveBloodUserId, receiveBloodRequestId, c_receiveBloodRequestModel));
                            activity.startActivity(intent);
                            activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                            utilityClass.hideProgressbar();
                        } else if (requestStatus.equalsIgnoreCase("Completed")) {
                            DonateBloodRequestModel model = new DonateBloodRequestModel(
                                    c_receiveBloodRequestModel.receiverUserModel.getFullName(),
                                    c_receiveBloodRequestModel.receiverUserModel.getNumber(),
                                    c_receiveBloodRequestModel.bloodType,
                                    c_receiveBloodRequestModel.time,
                                    "Rejected",
                                    c_receiveBloodRequestModel.bloodBankLocationModel
                            );
                            firebaseDB.collection("Users").document(userModel.getDocumentId())
                                    .collection("Donor-History").document(receiveBloodRequestId).set(model)
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            utilityClass.putValueInSharedPreference("receiveBloodUserId", null);
                                            utilityClass.putValueInSharedPreference("receiveBloodRequestId", null);
                                            showAlertDialog("Unfortunately you did not donate on time, the request has been completed.");
                                            utilityClass.hideProgressbar();
                                        }
                                    });
                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(activity, "" + error.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "showData: onCancelled: " + error);
                        utilityClass.hideProgressbar();
                    }
                });
    }

    private void showAlertDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("DONATION");
        builder.setMessage(message);

        builder.setNeutralButton("OK", new DialogInterface.OnClickListener() {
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

    private ValueEventListener allPendingRequestsListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            List<RequestModel> previousRequestModelList = requestModelList;
            requestModelList = new ArrayList<>();
            for (DataSnapshot singleUser: dataSnapshot.getChildren()) {
                for (DataSnapshot singleRequest: singleUser.getChildren()) {
                    String requestStatus = singleRequest.child("requestStatus").getValue(String.class);
                    int quantity = singleRequest.child("number_of_Bottles").getValue(Integer.class);
                    List<DonorStatusModel> donorStatusModelList;
                    try {
                        donorStatusModelList = (List<DonorStatusModel>) singleRequest.child("donorStatusModelList").getValue();
                    } catch (Exception e) {
                        Log.e(TAG, "Donor list not found");
                        donorStatusModelList = null;
                    }
                    if (requestStatus.equalsIgnoreCase("pending") && (donorStatusModelList == null ||donorStatusModelList.size() != quantity)) {
                        requestModelList.add(new RequestModel(
                                singleUser.getKey(),
                                singleRequest.getKey(),
                                singleRequest.getValue(ReceiveBloodRequestModel.class)
                        ));
                    }
                }
            }
            if ((previousRequestModelList != null && previousRequestModelList.size() > 0) || requestModelList.size() > 0) {
                Collections.sort(requestModelList, new Comparator<RequestModel>() {
                    public int compare(RequestModel o1, RequestModel o2) {
                        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy, hh:mm a");
                        Date o1_date = null;
                        Date o2_date = null;
                        try {
                            o1_date = formatter.parse(o1.getReceiveBloodRequestModel().requestDateTime);
                            o2_date = formatter.parse(o2.getReceiveBloodRequestModel().requestDateTime);
                        } catch (ParseException e) {
                            Log.e(TAG, "allPendingRequestsListener: Sorting Exception: " + e);
                            e.printStackTrace();
                            return 0;
                        }
                        return o2_date.compareTo(o1_date);
                    }
                });
                if (!executedOnce) {
                    RequestRVAdapter adapter = new RequestRVAdapter(requestModelList);
                    requestRV.setAdapter(adapter);
                    executedOnce = true;
                    noRequestTV.setVisibility(View.GONE);
                    requestRV.setVisibility(View.VISIBLE);
                    utilityClass.hideProgressbar();
                } else {
                    refreshBN.setVisibility(View.VISIBLE);
                    Animation animation = AnimationUtils.loadAnimation(activity, R.anim.top_to_bottom);
                    refreshBN.startAnimation(animation);
                }

            } else {
                noRequestTV.setVisibility(View.VISIBLE);
                requestRV.setVisibility(View.GONE);
            }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "allPendingRequestsListener: onCancelled: " + databaseError);
        }
    };

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.nav_profile) {
            openActivityWithAnimation(ProfileActivity.class, 1);
        } else if (item.getItemId() == R.id.nav_donate_blood) {
            checkValidity();
        } else if (item.getItemId() == R.id.nav_request_blood) {
            openActivityWithAnimation(RequestBloodActivity.class, 1);
        } else if (item.getItemId() == R.id.nav_history) {
            openActivityWithAnimation(HistoryActivity.class);
        } else if (item.getItemId() == R.id.nav_logout) {
            showLogoutDialog();
        }

        drawerLayout.closeDrawers();
        return true;
    }

    private void checkValidity() {
        if (!isAbleToDonate(userModel.getLastDonationDate())) {
            showAlertDialog("Sorry, seems like your 90 days duration is still not completed yet, since the last time you donated.");
        } else {
            openActivityWithAnimation(DonateBloodActivity.class);
        }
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

    @Override
    public void onClick(View v) {
        if (v == donateBloodCV) {
            checkValidity();
        } else if (v == receiveBloodCV) {
            openActivityWithAnimation(RequestBloodActivity.class);
        } else if (v == mainLL) {
            openActivityWithAnimation(ProfileActivity.class, 1);
        } else if (v == refreshBN) {
            homeNSV.fullScroll(ScrollView.FOCUS_UP);
            refreshMethod();
        }
    }

    private void openActivityWithAnimation(Class activityClass) {
        startActivity(new Intent(activity, activityClass));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
    }

    private void openActivityWithAnimation(Class activityClass, int requestCode) {
        startActivityForResult(new Intent(activity, activityClass), requestCode);
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
                executedOnce = false;
                firebaseRTDB.child("Receive-Blood-Request").removeEventListener(allPendingRequestsListener);
                getUserFromSharedPreference();
            }
        }
    }

    @Override
    public void onBackPressed() {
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