package com.example.bloodbucket.activities;

import android.app.Activity;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.fragments.ReviewFragment;
import com.example.bloodbucket.models.ReviewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class BloodBankFragment extends Fragment implements View.OnClickListener, View.OnFocusChangeListener {

    private static final String TAG = "BloodBankFragment";
    private static final String REVIEW_TAG = "ReviewFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Blood Bank UI
    private FloatingActionButton backFAB, doneFAB;
    private TextInputLayout bloodBankTIL;
    private AutoCompleteTextView bloodBankACTV;
    // Data variables
    private List<String> bloodBankList;
    private int bloodBankPosition = -1;
    private List<ReviewModel> reviewModelList;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_blood_bank, container, false);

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
        // Blood Bank
        backFAB = view.findViewById(R.id.backFAB);
        doneFAB = view.findViewById(R.id.doneFAB);
        bloodBankACTV = view.findViewById(R.id.bloodBankACTV);
        bloodBankACTV.setInputType(InputType.TYPE_NULL);
        bloodBankTIL = view.findViewById(R.id.bloodBankTIL);

        bindListeners();
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
        doneFAB.setOnClickListener(this);
        bloodBankACTV.setOnFocusChangeListener(this);
        bloodBankACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                bloodBankPosition = position;
                utilityClass.disableTILError(bloodBankTIL);
            }
        });

        setUpBloodBankList();
    }

    private void setUpBloodBankList() {
        bloodBankList = new ArrayList<>();
        bloodBankList.add("Blood Bank 1");
        bloodBankList.add("Blood Bank 2");
        bloodBankList.add("Blood Bank 3");
        bloodBankList.add("Blood Bank 4");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_dropdown_item_1line, bloodBankList);
        bloodBankACTV.setAdapter(adapter);
    }


    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            getActivity().onBackPressed();
        } else if (v == doneFAB) {
            validateFields();
        }
    }

    private void validateFields() {
        String bloodBank;
        try {
            bloodBank = bloodBankList.get(bloodBankPosition);
        } catch (Exception e) {
            bloodBank = null;
        }
        if (utilityClass.checkIsNullOrEmpty(bloodBank)) {
            utilityClass.enableTILError(bloodBankTIL, "Please select a Blood bank");
        } else if (!bloodBankTIL.isErrorEnabled()) {
            reviewModelList.add(new ReviewModel("Is your selected Blood Bank correct?", bloodBankList.get(bloodBankPosition)));
            Fragment fragment = new ReviewFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable("reviewModelList", (Serializable) reviewModelList);
            fragment.setArguments(bundle);
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_left)
                    .replace(R.id.fragment_container, fragment, REVIEW_TAG)
                    .addToBackStack(null)
                    .commit();
        }
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (v == bloodBankACTV && hasFocus) {
            utilityClass.hideSoftKeyboard();
        }
    }
}