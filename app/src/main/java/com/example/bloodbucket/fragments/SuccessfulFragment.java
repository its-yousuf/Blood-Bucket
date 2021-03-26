package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class SuccessfulFragment extends Fragment implements View.OnClickListener {

    public static final String TAG = "SuccessfulFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Successful UI
    private FloatingActionButton doneFAB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_successful, container, false);

        bindUI(view);
        return view;
    }

    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // Successful UI
        doneFAB = view.findViewById(R.id.doneFAB);

        bindListeners();
    }

    private void bindListeners() {
        doneFAB.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == doneFAB) {
            activity.onBackPressed();
        }
    }
}