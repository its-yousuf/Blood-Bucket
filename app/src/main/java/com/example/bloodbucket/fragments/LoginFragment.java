package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelProviders;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.activities.OTPActivity;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.UserModel;
import com.example.bloodbucket.view_models.LoginFragmentVM;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class LoginFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = "LoginFragment";
    private static final String SIGNUP_TAG = "SignupFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Toolbar UI
    private TextView toolbarTitleTV;
    // Login UI
    private TextInputLayout numberTIL;
    private TextInputEditText numberTIET;
    private FloatingActionButton signupFAB, loginFAB;
    // Firebase variable
    private FirebaseFirestore firebaseDB;
    private LoginFragmentVM loginFragmentVM;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        bindUI(view);
        return view;
    }

    private void bindUI(View view) {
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
        // Firebase variable// establish connection
        firebaseDB = FirebaseFirestore.getInstance();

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
                utilityClass.validateField(numberTIET, numberTIL, null);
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
            utilityClass.hideSoftKeyboard();
        } else if (v == signupFAB) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_up, R.anim.slide_out_up)
                    .replace(R.id.fragment_container, new SignupFragment(), SIGNUP_TAG)
//                    .addToBackStack(null)
                    .commit();
        }
    }

    private void validateFields() {
        String number = numberTIET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(number)) {
            utilityClass.enableTILError(numberTIL, "Please enter your Number");
        } else if (number.length() < 11) {
            utilityClass.enableTILError(numberTIL, "Your number should contain '11' digits");
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableTILError(numberTIL, "Your number should start from '03'");
        } else if (!numberTIL.isErrorEnabled()) {
//            loginFragmentVM = new ViewModelProvider(requireActivity()).get(LoginFragmentVM.class);
//            loginFragmentVM.checkIfUserExists(number).observe(this, new Observer<UserModel>() {
//                @Override
//                public void onChanged(UserModel userModel) {
//                    if (userModel != null) {
//                        Toast.makeText(activity, "Exist", Toast.LENGTH_SHORT).show();
//                    } else {
//                        utilityClass.enableTILError(numberTIL, "Number does not exist. Signup");
//                    }
//                }
//            });
            checkIfUserExist(number);
        }
    }

    private void checkIfUserExist(final String number) {
        firebaseDB.collection("Users").whereEqualTo("number", number).get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (DocumentSnapshot documentSnapshot : task.getResult()) {
                                String fbNumber = documentSnapshot.getString("number");
                                if (fbNumber.equals(number)) {
                                    UserModel userModel = documentSnapshot.toObject(UserModel.class);
                                    Intent intent = new Intent(activity, OTPActivity.class);
                                    intent.putExtra("activityName", TAG);
                                    intent.putExtra("userModel", userModel);
                                    startActivity(intent);
                                    getActivity().overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                                }
                            }
                        }
                        if (task.getResult().size() == 0) {
                            utilityClass.enableTILError(numberTIL, "Number does not exist. Signup");
                        }
                    }
                });
    }

}