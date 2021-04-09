package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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
import com.example.bloodbucket.models.DonorStatusModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.RequestModel;
import com.example.bloodbucket.models.ReviewModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.example.bloodbucket.classes.UtilityClass.firebaseDB;
import static com.example.bloodbucket.classes.UtilityClass.firebaseRTDB;

public class ReviewFragment extends Fragment implements View.OnClickListener {

    public static final String TAG = "ReviewFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Review UI
    private FloatingActionButton backFAB, doneFAB;
    private RecyclerView reviewRV;
    // Data variables
    private List<ReviewModel> reviewModelList;
    private String activityName;
    private UserModel userModel;
    private RequestModel requestModel;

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
            if (bundle.containsKey("activityName")) {
                activityName = (String) bundle.getSerializable("activityName");
                requestModel = (RequestModel) bundle.getSerializable("requestModel");
            }
        }
    }

    private void bindView(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // Review UI
        reviewRV = view.findViewById(R.id.reviewRV);
        reviewRV.setHasFixedSize(true);
        reviewRV.setLayoutManager(new LinearLayoutManager(getActivity()));
        backFAB = view.findViewById(R.id.backFAB);
        doneFAB = view.findViewById(R.id.doneFAB);

        userModel = utilityClass.getUser();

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
            if (activityName != null && activityName.equals(RequestDetailFragment.TAG)) {
                showAlertDialog("Do you really wish to donate blood?", false);
            } else {
                generateRequest();
            }
        }
    }

    private void showAlertDialog(String message, boolean showNeutralButton) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("DONATION");
        builder.setMessage(message);
        if (showNeutralButton) {
            builder.setNeutralButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    activity.setResult(Activity.RESULT_OK);
                    activity.finish();
                    activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
                    dialog.dismiss();
                }
            });
        } else {
            builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    addDonorToRequest();
                    dialog.dismiss();
                }
            });
            builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
        }

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void addDonorToRequest() {
        utilityClass.showProgressbar();
        firebaseRTDB.child("Receive-Blood-Request").child(requestModel.getUserID()).child(requestModel.getRequestID())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        ReceiveBloodRequestModel model = snapshot.getValue(ReceiveBloodRequestModel.class);
                        Map<String, Object> values = new HashMap<>();
                        List<DonorStatusModel> donorStatusModelList;
                        if (model.donorStatusModelList != null && model.donorStatusModelList.size() > 0) {
                            if (model.number_of_Bottles == model.donorStatusModelList.size()) {
                                showAlertDialog("Great News, all the Donors are found for this request, please refresh and check out other requests", true);
                                utilityClass.hideProgressbar();
                                return;
                            } else {
                                donorStatusModelList = model.donorStatusModelList;
                            }
                        } else {
                            donorStatusModelList = new ArrayList<>();
                        }
                        donorStatusModelList.add(new DonorStatusModel("Pending", userModel));
                        values.put("donorStatusModelList", donorStatusModelList);
                        if (donorStatusModelList.size() == model.number_of_Bottles) {
                            values.put("requestStatus", "accepted");
                        }
                        firebaseRTDB.child("Receive-Blood-Request").child(requestModel.getUserID()).child(requestModel.getRequestID())
                                .updateChildren(values);
                        utilityClass.putValueInSharedPreference("receiveBloodUserId", requestModel.getUserID());
                        utilityClass.putValueInSharedPreference("receiveBloodRequestId", requestModel.getRequestID());
                        showAlertDialog("Thank you, make sure you donate on time.", true);
                        utilityClass.hideProgressbar();

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "onCancelled: " + error);
                    }
                });

    }

    private void generateRequest() {
        utilityClass.showProgressbar();
        String requestID = firebaseRTDB.push().getKey();
        firebaseRTDB.child("Donate-Blood-Request").child(requestID)
//                .setValue(new DonateBloodRequestModel(
//                        userModel,
//                        reviewModelList.get(0).getAnswer(),
//                        reviewModelList.get(1).getAnswer(),
//                        reviewModelList.get(2).getAnswer(),
//                        reviewModelList.get(3).getAnswer(),
//                        reviewModelList.get(4).getAnswer(),
//                        reviewModelList.get(5).getAnswer(),
//                        reviewModelList.get(6).getAnswer(),
//                        reviewModelList.get(7).getAnswer(),
//                        reviewModelList.get(8).getAnswer(),
//                        reviewModelList.get(reviewModelList.size()-1).getAnswer(),
//                        "pending"
//                ))
                .setValue(new DonateBloodRequestModel(
                        reviewModelList.get(reviewModelList.size()-1).getAnswer(),
                        null,
                        userModel.getBloodType(),
                        null,
                        "Pending",
                        null
                ))
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        utilityClass.putValueInSharedPreference("donateBloodRequestId", requestID);
                        utilityClass.putValueInSharedPreference("bloodBankName", reviewModelList.get(reviewModelList.size()-1).getAnswer());
                        utilityClass.setUpFragment(new ConfirmationFragment(), ConfirmationFragment.TAG, R.anim.slide_in_left, R.anim.slide_out_left);
                        utilityClass.hideProgressbar();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "onFailure: " + e);
                        utilityClass.hideProgressbar();
                    }
                });
    }
}