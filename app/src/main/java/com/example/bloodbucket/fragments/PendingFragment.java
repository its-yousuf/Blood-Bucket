package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.HistoryReceiverRVAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.RequestModel;

import java.util.List;

public class PendingFragment extends Fragment {

    public static final String TAG = "PendingFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Pending UI
    private RecyclerView requestRV;
    private TextView noRequestTV;
    // Data variables
    private List<RequestModel> requestModelList;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pending, container, false);

        getValuesOnCreate();
        bindUI(view);
        return view;
    }

    private void getValuesOnCreate() {
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            requestModelList = (List<RequestModel>) bundle.getSerializable("requestModelList");
        }
    }

    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // Pending UI
        noRequestTV = view.findViewById(R.id.noRequestTV);
        requestRV = view.findViewById(R.id.requestRV);
        requestRV.setHasFixedSize(true);
        requestRV.setLayoutManager(new LinearLayoutManager(activity));

        setUpRV();
    }

    private void setUpRV() {
        if (requestModelList != null && requestModelList.size() > 0) {
            HistoryReceiverRVAdapter adapter = new HistoryReceiverRVAdapter(requestModelList);
            requestRV.setAdapter(adapter);
        } else {
            requestRV.setVisibility(View.GONE);
            noRequestTV.setVisibility(View.VISIBLE);
        }
    }
}