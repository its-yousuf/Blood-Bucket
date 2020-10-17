package com.example.bloodbucket.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.TextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.fragments.LoginFragment;
import com.example.bloodbucket.fragments.SignupFragment;

public class LoginSignupActivity extends AppCompatActivity {

    private static final String TAG = "LoginSignupActivity";
    private Activity activity;
    // Toolbar UI
    private Toolbar toolbar;
    // Fragment variables
    private FragmentManager fragmentManager;
    private FragmentTransaction fragmentTransaction;
    private Fragment fragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_signup);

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

        setUpFragment(new LoginFragment(), "LoginFragment", 0, 0);
    }

    private void setUpFragment(Fragment frag, String tag, int startAnimation, int endAnimation) {
        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();
        fragment = frag;
        fragmentTransaction.setCustomAnimations(startAnimation, endAnimation);
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag);
//        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }

    @Override
    public void onBackPressed() {
        showExitDialog();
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
}