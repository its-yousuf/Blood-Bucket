package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.RequestModel;

import java.io.Serializable;
import java.util.List;

public class HistoryDonorFragment extends Fragment {

    private static final String TAG = "HistoryDonorFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // History Donor UI
    private TextView noRequestTV;
    // Data variables
    private List<RequestModel> requestModelList;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history_donor, container, false);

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
        // History Donor UI
        noRequestTV = view.findViewById(R.id.noRequestTV);

        setUpRV();
    }

    private void setUpRV() {
        if (requestModelList != null && requestModelList.size() > 0) {

        } else {
            noRequestTV.setVisibility(View.VISIBLE);
        }
    }
}