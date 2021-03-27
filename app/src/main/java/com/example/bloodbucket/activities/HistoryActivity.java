package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.app.Activity;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.ViewPagerAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.fragments.HistoryDonorFragment;
import com.example.bloodbucket.fragments.HistoryReceiverFragment;
import com.example.bloodbucket.fragments.ReceivingRequirementFragment;
import com.example.bloodbucket.models.FragmentModel;
import com.example.bloodbucket.models.RequestModel;
import com.google.android.material.tabs.TabLayout;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    public static final String TAG = "HistoryActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // History UI
    private ViewPager historyVP;
    private TabLayout historyTL;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Data variables
    private List<FragmentModel> fragmentModelList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // History UI
        historyVP = findViewById(R.id.historyVP);
        historyTL = findViewById(R.id.historyTL);
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);

        setUpToolbar();
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbarTitleTV.setText("History");

        setUpFragmentList();
    }

    private void setUpFragmentList() {
        fragmentModelList = new ArrayList<>();
        fragmentModelList.add(new FragmentModel("Donor", setUpFragmentWithArguments(new HistoryDonorFragment(), new ArrayList<RequestModel>())));
        fragmentModelList.add(new FragmentModel("Receiver", new HistoryReceiverFragment()));

        setUpTabs();
    }

    private Fragment setUpFragmentWithArguments(Fragment fragment, List<RequestModel> list) {
        Bundle bundle = new Bundle();
        bundle.putSerializable("requestModelList", (Serializable) list);
        fragment.setArguments(bundle);
        return fragment;
    }

    private void setUpTabs() {
        ViewPagerAdapter adapter = new ViewPagerAdapter(getSupportFragmentManager(), fragmentModelList);
        historyVP.setAdapter(adapter);
        historyTL.setupWithViewPager(historyVP);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }
}