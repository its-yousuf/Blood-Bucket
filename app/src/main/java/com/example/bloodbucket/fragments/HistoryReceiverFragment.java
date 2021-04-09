package com.example.bloodbucket.fragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.ViewPager;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.RequestRVAdapter;
import com.example.bloodbucket.adapters.ViewPagerAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.FragmentModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.RequestModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static com.example.bloodbucket.classes.UtilityClass.firebaseRTDB;

public class HistoryReceiverFragment extends Fragment implements View.OnClickListener {

    public static final String TAG = "HistoryReceiverFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // History UI
    private ViewPager statusVP;
    private TabLayout statusTL;
    private SwipeRefreshLayout swipeRL;
    private NestedScrollView homeNSV;
    private MaterialButton refreshBN;
    // Data variables
    private UserModel userModel;
    private List<FragmentModel> fragmentModelList;
    private List<RequestModel> requestModelList;
    private boolean executedOnce = false;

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


    @SuppressLint("NewApi")
    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // History UI
        statusVP = view.findViewById(R.id.statusVP);
        statusTL = view.findViewById(R.id.statusTL);
        homeNSV = view.findViewById(R.id.homeNSV);
        swipeRL = view.findViewById(R.id.swipeRL);
        swipeRL.setColorSchemeColors(activity.getColor(R.color.colorPrimaryDark), activity.getColor(R.color.colorPrimary), activity.getColor(R.color.colorPrimaryLight));
        refreshBN = view.findViewById(R.id.refreshBN);

        bindListeners();
    }

    private void bindListeners() {
        refreshBN.setOnClickListener(this);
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

        getData();
    }

    private SwipeRefreshLayout.OnRefreshListener refreshListener = new SwipeRefreshLayout.OnRefreshListener() {
        @Override
        public void onRefresh() {
            swipeRL.setRefreshing(false);
            refreshMethod();
        }
    };

    private void refreshMethod() {
        executedOnce = false;
        refreshBN.setVisibility(View.GONE);
        firebaseRTDB.child("Receive-Blood-Request").child(userModel.getId()).removeEventListener(allPendingRequestsListener);
        firebaseRTDB.child("Receive-Blood-Request").child(userModel.getId()).addValueEventListener(allPendingRequestsListener);
    }

    private void getData() {
        userModel = utilityClass.getUser();

        firebaseRTDB.child("Receive-Blood-Request").child(userModel.getId()).addValueEventListener(allPendingRequestsListener);
    }

    private ValueEventListener allPendingRequestsListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            List<RequestModel> previousRequestModelList = requestModelList;
            requestModelList = new ArrayList<>();
            for (DataSnapshot singleRequest: dataSnapshot.getChildren()) {
                String requestStatus = singleRequest.child("requestStatus").getValue(String.class);
                if (requestStatus.equalsIgnoreCase("Pending") || requestStatus.equalsIgnoreCase("Accepted")) {
                    requestModelList.add(new RequestModel(
                            userModel.getId(),
                            singleRequest.getKey(),
                            singleRequest.getValue(ReceiveBloodRequestModel.class)
                    ));
                }
            }
            if (!executedOnce) {
                setUpFragmentList();
                executedOnce = true;
            } else if (previousRequestModelList.size() > 0 || requestModelList.size() > 0){
                refreshBN.setVisibility(View.VISIBLE);
                Animation animation = AnimationUtils.loadAnimation(activity, R.anim.top_to_bottom);
                refreshBN.startAnimation(animation);
            }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e(TAG, "allPendingRequestsListener: onCancelled: " + databaseError);
        }
    };

    private void setUpFragmentList() {
        fragmentModelList = new ArrayList<>();
        fragmentModelList.add(new FragmentModel("Pending", setUpFragmentWithArguments(new PendingFragment(), requestModelList)));
        fragmentModelList.add(new FragmentModel("Completed", new CompleteFragment()));

        setUpTabs();
    }

    private Fragment setUpFragmentWithArguments(Fragment fragment, List<RequestModel> list) {
        Bundle bundle = new Bundle();
        bundle.putSerializable("requestModelList", (Serializable) list);
        fragment.setArguments(bundle);
        return fragment;
    }

    private void setUpTabs() {
        ViewPagerAdapter adapter = new ViewPagerAdapter(getChildFragmentManager(), fragmentModelList);
        statusVP.setAdapter(adapter);
        statusTL.setupWithViewPager(statusVP);
    }

    @Override
    public void onClick(View v) {
        if (v == refreshBN) {
            homeNSV.fullScroll(ScrollView.FOCUS_UP);
            refreshMethod();
        }
    }
}