package com.example.bloodbucket.fragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.activities.MapsActivity;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.interfaces.API;
import com.example.bloodbucket.models.BloodBankLocationModel;
import com.example.bloodbucket.models.NotificationModel;
import com.example.bloodbucket.models.PushNotificationModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static android.app.Activity.RESULT_OK;

@SuppressLint("LongLogTag")
public class ReceivingRequirementFragment extends Fragment implements View.OnClickListener, View.OnFocusChangeListener {

    public static final String TAG = "ReceivingRequirementFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Receiving Requirement UI
    private TextInputLayout timeTIL, quantityTIL, bloodTypeTIL, bloodBankTIL, descriptionTIL;
    private TextInputEditText quantityTIET, bloodBankTIET, descriptionTIET;
    private AutoCompleteTextView bloodTypeACTV, timeACTV;
    private FloatingActionButton doneFAB;
    // Data variables
    private List<String> bloodTypeList, timeList;
    private int bloodTypePosition = -1, timePosition = -1;
    private BloodBankLocationModel bloodBankLocationModel;
    // Firebase variables
    private DatabaseReference firebaseRTDB;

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
        utilityClass = new UtilityClass(this);
        // Receiving Requirement UI
        bloodTypeTIL = view.findViewById(R.id.bloodTypeTIL);
        quantityTIL = view.findViewById(R.id.quantityTIL);
        timeTIL = view.findViewById(R.id.timeTIL);
        bloodBankTIL = view.findViewById(R.id.bloodBankTIL);
        descriptionTIL = view.findViewById(R.id.descriptionTIL);
        quantityTIET = view.findViewById(R.id.quantityTIET);
        bloodBankTIET = view.findViewById(R.id.bloodBankTIET);
        descriptionTIET = view.findViewById(R.id.descriptionTIET);
        bloodTypeACTV = view.findViewById(R.id.bloodTypeACTV);
        bloodTypeACTV.setInputType(InputType.TYPE_NULL);
        timeACTV = view.findViewById(R.id.timeACTV);
        timeACTV.setInputType(InputType.TYPE_NULL);
        doneFAB = view.findViewById(R.id.doneFAB);
        // Firebase variables
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();

        bindListeners();
    }

    private void bindListeners() {
        doneFAB.setOnClickListener(this);
        bloodBankTIET.setOnClickListener(this);
        bloodTypeACTV.setOnFocusChangeListener(this);
        quantityTIET.setOnFocusChangeListener(this);
        descriptionTIET.setOnFocusChangeListener(this);
        timeACTV.setOnFocusChangeListener(this);
        bloodBankTIET.setOnFocusChangeListener(this);
        bloodTypeACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                bloodTypePosition = position;
                utilityClass.disableTILError(bloodTypeTIL);
            }
        });
        timeACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                timePosition = position;
                utilityClass.disableTILError(timeTIL);
            }
        });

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

        setUpTimeList();
    }

    private void setUpTimeList() {
        timeList = new ArrayList<>();
        timeList.add("Urgent");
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
        descriptionTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                utilityClass.validateField(descriptionTIET, descriptionTIL, null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == doneFAB) {
            validateFields();
        } else if (v == bloodBankTIET) {
            startActivityForResult(new Intent(activity, MapsActivity.class), 1);
            activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
        }
    }

    private void validateFields() {
        String bloodType, time;
        try {
            bloodType = bloodTypeList.get(bloodTypePosition);
        } catch (Exception e) {
            bloodType = null;
        }
        try {
            time = timeList.get(timePosition);
        } catch (Exception e) {
            time = null;
        }
        String quantity = quantityTIET.getText().toString().trim();
        String bloodBank = bloodBankTIET.getText().toString().trim();
        String description = descriptionTIET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(bloodType)
            || utilityClass.checkIsNullOrEmpty(time)
            || utilityClass.checkIsNullOrEmpty(quantity)
            || utilityClass.checkIsNullOrEmpty(description)
            || utilityClass.checkIsNullOrEmpty(bloodBank)) {
            if (utilityClass.checkIsNullOrEmpty(bloodType)) {
                utilityClass.enableTILError(bloodTypeTIL, "Please enter your Blood Type");
            } if (utilityClass.checkIsNullOrEmpty(time)) {
                utilityClass.enableTILError(timeTIL, "Please enter Time");
            } if (utilityClass.checkIsNullOrEmpty(quantity)) {
                utilityClass.enableTILError(quantityTIL, "Please enter the number of bottles required");
            } if (utilityClass.checkIsNullOrEmpty(description)) {
                utilityClass.enableTILError(descriptionTIL, "Please enter Description");
            } if (utilityClass.checkIsNullOrEmpty(bloodBank)) {
                utilityClass.enableTILError(bloodBankTIL, "Please select a Blood Bank");
            }
        } else if (Integer.valueOf(quantity) <= 0 || Integer.valueOf(quantity) > 11) {
            utilityClass.enableTILError(quantityTIL, "Number of Bottles limit is from 1 - 10");
        } else if (!bloodTypeTIL.isErrorEnabled() && !timeTIL.isErrorEnabled() && !quantityTIL.isErrorEnabled() && !bloodBankTIL.isErrorEnabled() && !descriptionTIL.isErrorEnabled()) {
            generateRequest(bloodType, time, Integer.valueOf(quantity), bloodBankLocationModel, description);
        }
    }

    private void generateRequest(String bloodType, String time, int quantity, BloodBankLocationModel bloodBankLocationModel, String description) {
        utilityClass.showProgressbar();
        // Un-subscribing from Firebase Notification to prevent the current user from getting the notification
        FirebaseMessaging.getInstance().unsubscribeFromTopic("/topics/Receive");
        String requestID = firebaseRTDB.push().getKey();
        UserModel userModel = utilityClass.getUser();
        firebaseRTDB.child("Receive-Blood-Request").child(userModel.getId()).child(requestID)
                .setValue(new ReceiveBloodRequestModel(
                        userModel,
                        bloodType,
                        time,
                        quantity,
                        bloodBankLocationModel,
                        description
                ))
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        generateNotification(userModel.getFullName(), bloodType, quantity, bloodBankLocationModel.getAddress());
                    }
                });
    }

    private void generateNotification(String fullName, String bloodType, int quantity, String address) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://fcm.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        API api = retrofit.create(API.class);
        PushNotificationModel pushNotificationModel = new PushNotificationModel(
                "/topics/Receive",
                new NotificationModel(
                        "Blood Required",
                        fullName + " is looking for\n" + bloodType + " blood  •  " + quantity + (quantity == 1 ? " bottle" : " bottles") + " required" + address
                )
        );
        Call<PushNotificationModel> call = api.sendNotification(pushNotificationModel);
        call.enqueue(new Callback<PushNotificationModel>() {
            @Override
            public void onResponse(Call<PushNotificationModel> call, Response<PushNotificationModel> response) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_left)
                        .replace(R.id.fragment_container, new SuccessfulFragment(), SuccessfulFragment.TAG)
                        .commit();
                utilityClass.hideProgressbar();
            }

            @Override
            public void onFailure(Call<PushNotificationModel> call, Throwable t) {
                Log.e(TAG, "onFailure: " + t.getMessage());
                utilityClass.hideProgressbar();
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (resultCode == RESULT_OK) {
                Bundle bundle = data.getExtras();
                if (bundle != null) {
                    bloodBankLocationModel = (BloodBankLocationModel) bundle.getSerializable("hospitalLocationModel");
                    bloodBankTIET.setText(bloodBankLocationModel.getAddress());
                }
            }
        }
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (v == quantityTIET && !hasFocus) {
            if (!utilityClass.validateField(quantityTIET, quantityTIL, "Please enter the number of bottles required")) {
                int qty = Integer.valueOf(quantityTIET.getText().toString().trim());
                if (qty <= 0 || qty > 11) {
                    utilityClass.enableTILError(quantityTIL, "Number of Bottles limit is from 1 - 10");
                }
            }

        } else if (v == descriptionTIET && !hasFocus) {
            if (!utilityClass.validateField(descriptionTIET, descriptionTIL, "Please enter Description")) {
                String description = descriptionTIET.getText().toString().trim();
                if (description.length() < 10) {
                    utilityClass.enableTILError(descriptionTIL, "Description is too short");
                }
            }

        } else if (v == bloodBankTIET && hasFocus) {
            utilityClass.hideSoftKeyboard();
        } else if (v == timeACTV && hasFocus) {
            utilityClass.hideSoftKeyboard();
        } else if (v == timeACTV && !hasFocus) {
            if (timePosition == -1) {
                utilityClass.enableTILError(timeTIL, "Please select Time");
            }
        } else if (v == bloodTypeACTV && hasFocus) {
            utilityClass.hideSoftKeyboard();
        } else if (v == bloodTypeACTV && !hasFocus) {
            if (bloodTypePosition == -1) {
                utilityClass.enableTILError(bloodTypeTIL, "Please select your Blood type");
            }
        }
    }
}