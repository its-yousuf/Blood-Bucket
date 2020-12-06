package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.fragments.ConfirmationFragment;
import com.example.bloodbucket.fragments.QuestionnaireFragment;

public class DonateBloodActivity extends AppCompatActivity {

    private static final String TAG = "DonateBloodActivity";
    private static final String QUESTIONNAIRE_TAG = "QuestionnaireFragment";
    private static final String CONFIRMATION_TAG = "ConfirmationFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Data variables
    private String donateBloodRequestId;
    // Fragment variables
    private FragmentManager fragmentManager;
    private FragmentTransaction fragmentTransaction;
    private Fragment fragment;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donate_blood);

        bindViews();
    }



    private void bindViews() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);
        // Donate Blood UI


        setUpToolbar();
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbarTitleTV.setText("Donate Blood");

        getDonateBloodRequestIdFromSharedPreference();
    }

    private void getDonateBloodRequestIdFromSharedPreference() {
        donateBloodRequestId = utilityClass.getValueFromSharedPreference("donateBloodRequestId");

        if (donateBloodRequestId != null) {
            setUpFragment(new ConfirmationFragment(), CONFIRMATION_TAG, 0, 0);
        } else {
            setUpFragment(new QuestionnaireFragment(), QUESTIONNAIRE_TAG, 0, 0);
        }
    }

    private void setUpFragment(Fragment frag, String tag, int startAnimation, int endAnimation) {
        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();
        fragment = frag;
        fragmentTransaction.setCustomAnimations(startAnimation, endAnimation);
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag);
        fragmentTransaction.commit();
    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        fragment = fragmentManager.findFragmentById(R.id.fragment_container);
        if (fragment.getTag().equals(CONFIRMATION_TAG)) {
            showExitDialog();
        } else {
            super.onBackPressed();
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
        }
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