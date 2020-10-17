package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.models.UtilityClass;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = "LoginFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Toolbar UI
    private TextView toolbarTitleTV;
    // Login UI
    private TextInputLayout numberTIL;
    private TextInputEditText numberTIET;
    private FloatingActionButton signupFAB, loginFAB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        bindViews(view);
        return view;
    }

    private void bindViews(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        // Toolbar UI
        toolbarTitleTV = activity.findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("login");
        // Login UI
        numberTIL = view.findViewById(R.id.numberTIL);
        numberTIET = view.findViewById(R.id.numberTIET);
        signupFAB = view.findViewById(R.id.signupFAB);
        loginFAB = view.findViewById(R.id.loginFAB);

        bindListeners();
    }

    private void bindListeners() {
        signupFAB.setOnClickListener(this);
        loginFAB.setOnClickListener(this);

        setUpTIETTextWatcher();
    }

    private void setUpTIETTextWatcher() {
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
    }

    @Override
    public void onClick(View v) {
        if (v == loginFAB) {
            validateFields();
        } else if (v == signupFAB) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_up, R.anim.slide_out_up)
                    .replace(R.id.fragment_container, new SignupFragment(), "SignupFragment")
//                    .addToBackStack(null)
                    .commit();
        }
    }

    private void validateFields() {
        String number = numberTIET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(number)) {
            utilityClass.enableEditTextError(numberTIL, "Please enter your Number");
            utilityClass.animateView(numberTIL);
        } else if (number.length() < 11) {
            utilityClass.enableEditTextError(numberTIL, "Your number should contain '11' digits");
            utilityClass.animateView(numberTIL);
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(numberTIL, "Your number should start from '03'");
            utilityClass.animateView(numberTIL);
        } else if (!numberTIL.isErrorEnabled()) {
            Toast.makeText(activity, "Working.", Toast.LENGTH_SHORT).show();
        }
    }
}