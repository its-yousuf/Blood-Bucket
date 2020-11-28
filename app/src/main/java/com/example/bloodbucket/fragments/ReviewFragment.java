package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.ReviewRVAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonateBloodRequestModel;
import com.example.bloodbucket.models.ReviewModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.gson.Gson;

import java.util.List;

public class ReviewFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = "ReviewFragment";
    private static final String CONFIRMATION_TAG = "ConfirmationFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Review UI
    private FloatingActionButton backFAB, doneFAB;
    private RecyclerView reviewRV;
    // Data variables
    private List<ReviewModel> reviewModelList;
    // Firebase variables
    private DatabaseReference firebaseRTDB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_review, container, false);

        getValuesOnCreate();
        bindView(view);
        return view;
    }

    private void getValuesOnCreate() {
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            reviewModelList = (List<ReviewModel>) bundle.getSerializable("reviewModelList");
        }
    }

    private void bindView(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        // Review UI
        reviewRV = view.findViewById(R.id.reviewRV);
        reviewRV.setHasFixedSize(true);
        reviewRV.setLayoutManager(new LinearLayoutManager(getActivity()));
        backFAB = view.findViewById(R.id.backFAB);
        doneFAB = view.findViewById(R.id.doneFAB);
        // Firebase variables
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();

        bindListeners();
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
        doneFAB.setOnClickListener(this);

        setUpReviewRV();
    }

    private void setUpReviewRV() {
        ReviewRVAdapter adapter = new ReviewRVAdapter(reviewModelList);
        reviewRV.setAdapter(adapter);
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            activity.onBackPressed();
        } else if (v == doneFAB) {
            generateRequest();
        }
    }

    private void generateRequest() {
        String requestID = firebaseRTDB.push().getKey();
        String userJson = utilityClass.getValueFromSharedPreference("userJson");
        Gson gson = new Gson();
        UserModel userModel = gson.fromJson(userJson, UserModel.class);
        firebaseRTDB.child("Donate-Blood-Request").child(requestID)
                .setValue(new DonateBloodRequestModel(
                        userModel,
                        reviewModelList.get(0).getAnswer(),
                        reviewModelList.get(1).getAnswer(),
                        reviewModelList.get(2).getAnswer(),
                        reviewModelList.get(3).getAnswer(),
                        reviewModelList.get(4).getAnswer(),
                        reviewModelList.get(5).getAnswer(),
                        reviewModelList.get(6).getAnswer(),
                        reviewModelList.get(7).getAnswer(),
                        reviewModelList.get(8).getAnswer(),
                        reviewModelList.get(reviewModelList.size()-1).getAnswer(),
                        "pending"
                ))
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        utilityClass.putValueInSharedPreference("donateBloodRequestId", requestID);
                        utilityClass.putValueInSharedPreference("bloodBankName", reviewModelList.get(reviewModelList.size()-1).getAnswer());
                        getActivity().getSupportFragmentManager().beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_left)
                                .replace(R.id.fragment_container, new ConfirmationFragment(), CONFIRMATION_TAG)
                                .addToBackStack(null)
                                .commit();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "onFailure: " + e);
                    }
                });
    }
}