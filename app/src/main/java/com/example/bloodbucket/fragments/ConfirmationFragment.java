package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonateBloodRequestModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static com.example.bloodbucket.classes.UtilityClass.firebaseDB;
import static com.example.bloodbucket.classes.UtilityClass.firebaseRTDB;

public class ConfirmationFragment extends Fragment implements View.OnClickListener {

    public static final String TAG = "ConfirmationFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Confirmation UI
    private TextView titleTV, textTV;
    private ImageView gifIV;
    private FloatingActionButton doneFAB;
    // data variables
    private String donateBloodRequestId, bloodBankName;
    private DonateBloodRequestModel model;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_confirmation, container, false);

        bindUI(view);
        return view;
    }

    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // Blood Bank
        titleTV = view.findViewById(R.id.titleTV);
        textTV = view.findViewById(R.id.textTV);
        gifIV = view.findViewById(R.id.gifIV);
        doneFAB = view.findViewById(R.id.doneFAB);

        bindListeners();
    }

    private void bindListeners() {
        doneFAB.setOnClickListener(this);

        getDonateBloodRequestIdFromSharedPreference();
    }

    private void getDonateBloodRequestIdFromSharedPreference() {
        donateBloodRequestId = utilityClass.getValueFromSharedPreference("donateBloodRequestId");
        bloodBankName = utilityClass.getValueFromSharedPreference("bloodBankName");
        firebaseRTDB.child("Donate-Blood-Request").child(donateBloodRequestId).addValueEventListener(requestListener);
    }

    ValueEventListener requestListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            String status = snapshot.child("requestStatus").getValue(String.class);
            if (status.equalsIgnoreCase("Pending")) {
                textTV.setText("Please wait while the " + bloodBankName + " accepts your request");
                Glide.with(activity).asGif().load(R.drawable.waiting).into(gifIV);
            } else if (status.equalsIgnoreCase("Donated")) {
                model = snapshot.getValue(DonateBloodRequestModel.class);
                titleTV.setText(R.string.request_accepted_text);
                textTV.setText("Thank you for donating blood, this will help save more lives");
                Glide.with(activity).asGif().load(R.drawable.completed).into(gifIV);
                doneFAB.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            Toast.makeText(activity, error.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "onCancelled: " + error);
        }
    };

    @Override
    public void onClick(View v) {
        if (v == doneFAB) {
            clearSharedPreference();
        }
    }

    private void clearSharedPreference() {
        utilityClass.showProgressbar();
        UserModel userModel = utilityClass.getUser();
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
                        firebaseDB.collection("Users").document(userModel.getDocumentId()).collection("Donor-History")
                                .document(donateBloodRequestId).set(model)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        utilityClass.putValueInSharedPreference("donateBloodRequestId", null);
                                        utilityClass.putValueInSharedPreference("bloodBankName", null);
                                        activity.finish();
                                        activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
                                        utilityClass.hideProgressbar();
                                    }
                                });
                    }
                });
    }

    @Override
    public void onStop() {
        super.onStop();
        try {
            if (requestListener != null) {
                firebaseRTDB.child("Donate-Blood-Request").child(donateBloodRequestId).removeEventListener(requestListener);
            }
        } catch (Exception e) {
            Log.e(TAG, "onStop: " + e);
        }
    }
}