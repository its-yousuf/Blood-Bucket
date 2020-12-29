package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.fragments.LoginFragment;
import com.example.bloodbucket.fragments.SignupFragment;
import com.example.bloodbucket.models.UserModel;
import com.example.bloodbucket.view_models.LoginFragmentVM;

public class LoginSignupActivity extends AppCompatActivity {

    private static final String TAG = "LoginSignupActivity";
    private static final String LOGIN_TAG = "LoginFragment";
    private static final String SIGNUP_TAG = "SignupFragment";
    private static final String PROFILE_TAG = "ProfileActivity";
    private Activity activity;
    // Toolbar UI
    private Toolbar toolbar;
    // Fragment variables
    private FragmentManager fragmentManager;
    private FragmentTransaction fragmentTransaction;
    private Fragment fragment;
    // Data variables
    private String activityName;
    private LoginFragmentVM loginFragmentVM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_signup);

        getValuesOnCreate();
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            activityName = bundle.getString("activityName", null);
//            if (activityName.equalsIgnoreCase(ProfileTAG)) {
//                oldNumber = bundle.getString("oldNumber", null);
//            }
        }

        bindViews();
    }

    private void bindViews() {
        activity = this;
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);

        setUpToolbar();
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        if (activityName != null && activityName.equals(PROFILE_TAG)) {
            setUpFragment(new SignupFragment(), PROFILE_TAG, 0, 0);
        } else {
            setUpFragment(new LoginFragment(), LOGIN_TAG, 0, 0);
//            loginFragmentVM = new ViewModelProvider(this).get(LoginFragmentVM.class);
        }
    }

    private void setUpFragment(Fragment frag, String tag, int startAnimation, int endAnimation) {
        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();
        fragment = frag;
        if (activityName != null && activityName.equals(PROFILE_TAG)) {
            Bundle bundle = new Bundle();
            bundle.putString("activityName", PROFILE_TAG);
            fragment.setArguments(bundle);
        }
        fragmentTransaction.setCustomAnimations(startAnimation, endAnimation);
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag);
//        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }

    @Override
    public void onBackPressed() {
        fragment = fragmentManager.findFragmentById(R.id.fragment_container);
        if (fragment.getTag().equals(SIGNUP_TAG)) {
            setUpFragment(new LoginFragment(), LOGIN_TAG, R.anim.slide_in_down, R.anim.slide_out_down);
        } else if (fragment.getTag().equals(PROFILE_TAG)) {
            super.onBackPressed();
        } else {
            showExitDialog();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }

    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("EXIT APPLICATION");
        builder.setMessage("Do you wish to exit the application?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finishAffinity();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == 1) {
//            if(resultCode == RESULT_OK) {
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        Toast.makeText(activity, "Please login to continue.", Toast.LENGTH_SHORT).show();
//                        onBackPressed();
//                    }
//                }, 1000);
//            }
//        }
//    }
}