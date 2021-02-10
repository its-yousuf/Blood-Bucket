package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class ReceivingRequirementFragment extends Fragment implements View.OnClickListener {

    public static final String TAG = "ReceivingRequirementFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Receiving Requirement UI
    private TextInputLayout timeTIL, quantityTIL, bloodTypeTIL, bloodBankTIL;
    private TextInputEditText quantityTIET;
    private AutoCompleteTextView bloodTypeACTV, timeACTV, bloodBankACTV;
    private FloatingActionButton doneFAB;
    // Data variables
    private List<String> bloodTypeList, bloodBankList, timeList;
    private int bloodTypePosition = -1, timePosition = -1, bloodBankPosition = -1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_receiving_requirement, container, false);

        bindUI(view);
        return view;
    }

    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        // Receiving Requirement UI
        bloodTypeTIL = view.findViewById(R.id.bloodTypeTIL);
        quantityTIL = view.findViewById(R.id.quantityTIL);
        bloodBankTIL = view.findViewById(R.id.bloodBankTIL);
        timeTIL = view.findViewById(R.id.timeTIL);
        quantityTIET = view.findViewById(R.id.quantityTIET);
        bloodTypeACTV = view.findViewById(R.id.bloodTypeACTV);
        bloodTypeACTV.setInputType(InputType.TYPE_NULL);
        bloodBankACTV = view.findViewById(R.id.bloodBankACTV);
        bloodBankACTV.setInputType(InputType.TYPE_NULL);
        timeACTV = view.findViewById(R.id.timeACTV);
        timeACTV.setInputType(InputType.TYPE_NULL);
        doneFAB = view.findViewById(R.id.doneFAB);

        bindListeners();
    }

    private void bindListeners() {
        doneFAB.setOnClickListener(this);

        setUpBloodDropdownMenu();
    }

    private void setUpBloodDropdownMenu() {
        bloodTypeList = new ArrayList<>();
        bloodTypeList.add("A+");
        bloodTypeList.add("A-");
        bloodTypeList.add("B+");
        bloodTypeList.add("B-");
        bloodTypeList.add("O+");
        bloodTypeList.add("O-");
        bloodTypeList.add("AB+");
        bloodTypeList.add("AB-");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_dropdown_item_1line, bloodTypeList);
        bloodTypeACTV.setAdapter(adapter);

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

        setUpTimeList();
    }

    private void setUpTimeList() {
        timeList = new ArrayList<>();
        timeList.add("Urgently Required");
        timeList.add("2-5 Hours");
        timeList.add("5-10 Hours");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_dropdown_item_1line, timeList);
        timeACTV.setAdapter(adapter);

        setUpTIET_TextWatcher();
    }

    private void setUpTIET_TextWatcher() {
        quantityTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                utilityClass.validateField(quantityTIET, quantityTIL, null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == doneFAB) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_left)
                    .replace(R.id.fragment_container, new MapFragment(), MapFragment.TAG)
                    .addToBackStack(null)
                    .commit();
        }
    }
}