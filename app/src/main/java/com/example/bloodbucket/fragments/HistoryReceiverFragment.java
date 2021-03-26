package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.ViewPagerAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.FragmentModel;
import com.example.bloodbucket.models.RequestModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HistoryReceiverFragment extends Fragment {

    public static final String TAG = "HistoryReceiverFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // History UI
    private ViewPager statusVP;
    private TabLayout statusTL;
    // Data variables
    private UserModel userModel;
    private List<FragmentModel> fragmentModelList;
    private List<RequestModel> requestModelList, completedRequestModelList;
    // Firebase variables
    private DatabaseReference firebaseRTDB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history_receiver, container, false);

        bindUI(view);
        return view;
    }


    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // History UI
        statusVP = view.findViewById(R.id.statusVP);
        statusTL = view.findViewById(R.id.statusTL);
        // Firebase variables
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();

        getData();
    }

    private void getData() {
        userModel = utilityClass.getUser();
//        firebaseRTDB.child("Receive-Blood-Request").addValueEventListener(allPendingRequestsListener);
        setUpFragmentList();
    }

    private void setUpFragmentList() {
        fragmentModelList = new ArrayList<>();
        fragmentModelList.add(new FragmentModel("Pending", setUpFragmentWithArguments(new PendingFragment(), new ArrayList<RequestModel>())));
        fragmentModelList.add(new FragmentModel("Completed", setUpFragmentWithArguments(new CompleteFragment(), new ArrayList<RequestModel>())));

        setUpTabs();
    }

    private Fragment setUpFragmentWithArguments(Fragment fragment, List<RequestModel> list) {
        Bundle bundle = new Bundle();
        bundle.putSerializable("requestModelList", (Serializable) list);
        fragment.setArguments(bundle);
        return fragment;
    }

    private ValueEventListener allPendingRequestsListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            requestModelList = new ArrayList<>();
            completedRequestModelList = new ArrayList<>();
//            for (DataSnapshot singleRequest: dataSnapshot.getChildren()) {
//                UserModel receiverUserModel = singleRequest.child("receiverUserModel").getValue(UserModel.class);
//                if (userModel.getId().equals(receiverUserModel.getId())) {
//                    String requestStatus = singleRequest.child("requestStatus").getValue(String.class);
//                    if (requestStatus.equalsIgnoreCase("pending")) {
//                        requestModelList.add(new RequestModel(
//                                singleRequest.getKey(),
//                                singleRequest.getValue(ReceiveBloodRequestModel.class)
//                        ));
//                    } else if (requestStatus.equalsIgnoreCase("completed")) {
//                        requestModelList.add(new RequestModel(
//                                singleRequest.getKey(),
//                                singleRequest.getValue(ReceiveBloodRequestModel.class)
//                        ));
//                    }
//                }
//            }
            setUpFragmentList();
//            RequestRVAdapter adapter = new RequestRVAdapter(pendingRequestModelList);
//            requestRV.setAdapter(adapter);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "allPendingRequestsListener: onCancelled: " + databaseError);
        }
    };

    private void setUpTabs() {
        ViewPagerAdapter adapter = new ViewPagerAdapter(getChildFragmentManager(), fragmentModelList);
        statusVP.setAdapter(adapter);
        statusTL.setupWithViewPager(statusVP);
    }
}