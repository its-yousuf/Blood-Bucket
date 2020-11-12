package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.models.UserModel;
import com.example.bloodbucket.models.UtilityClass;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SignupFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = "SignupFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Toolbar UI
    private TextView toolbarTitleTV;
    // Signup UI
    private FloatingActionButton signupFAB, loginFAB;
    private ImageView profileImageIV;
    private TextInputLayout fullNameTIL, numberTIL, emailTIL, addressTIL, bloodTypeTIL;
    private TextInputEditText fullNameTIET, numberTIET, emailTIET, addressTIET;
    private AutoCompleteTextView bloodACTV;
    // Data variables
    private List<String> bloodTypeList;
    private int bloodTypePosition;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        bindViews(view);
        return view;
    }

    private void bindViews(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        // Toolbar UI
        toolbarTitleTV = activity.findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("signup");
        // Signup UI
        profileImageIV = view.findViewById(R.id.profileImageIV);
        profileImageIV.setClipToOutline(true);
        fullNameTIL = view.findViewById(R.id.fullNameTIL);
        numberTIL = view.findViewById(R.id.numberTIL);
        emailTIL = view.findViewById(R.id.emailTIL);
        addressTIL = view.findViewById(R.id.addressTIL);
        bloodTypeTIL = view.findViewById(R.id.bloodTypeTIL);
        fullNameTIET = view.findViewById(R.id.fullNameTIET);
        numberTIET = view.findViewById(R.id.numberTIET);
        emailTIET = view.findViewById(R.id.emailTIET);
        addressTIET = view.findViewById(R.id.addressTIET);
        bloodACTV = view.findViewById(R.id.bloodTypeACTV);
        bloodACTV.setInputType(InputType.TYPE_NULL);
        signupFAB = view.findViewById(R.id.signupFAB);
        loginFAB = view.findViewById(R.id.loginFAB);

        bindListeners();
    }

    private void bindListeners() {
        signupFAB.setOnClickListener(this);
        loginFAB.setOnClickListener(this);
        bloodACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                bloodTypePosition = position;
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
        bloodACTV.setAdapter(adapter);

        setUpTIETTextWatcher();
    }

    private void setUpTIETTextWatcher() {
        fullNameTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String fullName = fullNameTIET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(fullName)) {
                    utilityClass.disableEditTextError(fullNameTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        numberTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String number = numberTIET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(number)) {
                    utilityClass.disableEditTextError(numberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        emailTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String email = emailTIET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(email)) {
                    utilityClass.disableEditTextError(emailTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        addressTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String address = addressTIET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(address)) {
                    utilityClass.disableEditTextError(addressTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }

    @Override
    public void onClick(View v) {
        if (v == signupFAB) {
            validateFields();
        } else if (v == loginFAB) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_down, R.anim.slide_out_down)
                    .replace(R.id.fragment_container, new LoginFragment(), "LoginFragment")
//                    .addToBackStack(null)
                    .commit();
        }
    }

    private void validateFields() {
        String fullName = fullNameTIET.getText().toString().trim();
        String number = numberTIET.getText().toString().trim();
        String email = emailTIET.getText().toString().trim();
        String address = addressTIET.getText().toString().trim();
        String bloodType;
        try {
            bloodType = bloodTypeList.get(bloodTypePosition);
        } catch (Exception e) {
            bloodType = null;
        }
        if (utilityClass.checkIsNullOrEmpty(fullName)
            || utilityClass.checkIsNullOrEmpty(number)
            || utilityClass.checkIsNullOrEmpty(email)
            || utilityClass.checkIsNullOrEmpty(address)
            || utilityClass.checkIsNullOrEmpty(bloodType)) {
            if (utilityClass.checkIsNullOrEmpty(fullName)) {
                utilityClass.enableEditTextError(fullNameTIL, "Please enter your Full name");
                utilityClass.animateView(fullNameTIL);
            } if (utilityClass.checkIsNullOrEmpty(number)) {
                utilityClass.enableEditTextError(numberTIL, "Please enter your Number");
                utilityClass.animateView(numberTIL);
            } if (utilityClass.checkIsNullOrEmpty(email)) {
                utilityClass.enableEditTextError(emailTIL, "Please enter your Email");
                utilityClass.animateView(emailTIL);
            }  if (utilityClass.checkIsNullOrEmpty(address)) {
                utilityClass.enableEditTextError(addressTIL, "Please enter your Address");
                utilityClass.animateView(addressTIL);
            }  if (utilityClass.checkIsNullOrEmpty(bloodType)) {
                utilityClass.enableEditTextError(bloodTypeTIL, "Please select your Blood type");
                utilityClass.animateView(bloodTypeTIL);
            }
        } else if (number.length() < 11) {
            utilityClass.enableEditTextError(numberTIL, "Your number should contain '11' digits");
            utilityClass.animateView(numberTIL);
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(numberTIL, "Your number should start from '03'");
            utilityClass.animateView(numberTIL);
        } else if (!utilityClass.isEmailAddressValid(email)) {
            utilityClass.enableEditTextError(emailTIL, "Invalid email address");
            utilityClass.animateView(emailTIL);
        } else if (!fullNameTIL.isErrorEnabled() && !numberTIL.isErrorEnabled() && !emailTIL.isErrorEnabled()
                && !addressTIL.isErrorEnabled() && !bloodTypeTIL.isErrorEnabled()) {
            Toast.makeText(activity, "Working.", Toast.LENGTH_SHORT).show();
        }
    }
}