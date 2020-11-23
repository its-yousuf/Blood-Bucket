package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.QuestionnaireRVAdapter;

import java.util.ArrayList;
import java.util.List;

public class DonateBloodActivity extends AppCompatActivity {

    private static final String TAG = "DonateBloodActivity";
    private Activity activity;
    // Toolbar UI
    private Toolbar toolbar;
    private TextView toolbarTitleTV;
    // Donate Blood UI
    private AutoCompleteTextView genderACTV;
    private RecyclerView questionnaireRV;
    private NestedScrollView mainSV;
    // Data variables
    private List<String> genderList;
    private List<String> questionList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donate_blood);

        bindViews();
    }

    private void bindViews() {
        activity = this;
        // Toolbar UI
        toolbar = findViewById(R.id.toolbar);
        toolbarTitleTV = findViewById(R.id.toolbarTitleTV);
        // Donate Blood UI
        mainSV = findViewById(R.id.mainSV);
//        mainSV.fullScroll(View.FOCUS_DOWN);
//        mainSV.setSmoothScrollingEnabled(false);
        genderACTV = findViewById(R.id.genderACTV);
        questionnaireRV = findViewById(R.id.questionnaireRV);
        questionnaireRV.setHasFixedSize(true);
        questionnaireRV.setLayoutManager(new LinearLayoutManager(activity));

        setUpToolbar();
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbarTitleTV.setText("Donate Blood");

        setUpGenderMenu();
    }

    private void setUpGenderMenu() {
        genderList = new ArrayList<>();
        genderList.add(getString(R.string.gneder_male));
        genderList.add(getString(R.string.gender_female));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_dropdown_item_1line, genderList);
        genderACTV.setAdapter(adapter);

        setUpQuestionnaireList();
    }

    private void setUpQuestionnaireList() {
        questionList = new ArrayList<>();
        questionList.add(getString(R.string.question_1));
        questionList.add(getString(R.string.question_2));
        questionList.add(getString(R.string.question_3));
        questionList.add(getString(R.string.question_4));
        questionList.add(getString(R.string.question_5));
        questionList.add(getString(R.string.question_6));
        questionList.add(getString(R.string.question_7));
        questionList.add(getString(R.string.question_8));
        questionList.add(getString(R.string.question_9));
        questionList.add(getString(R.string.question_10));
        questionList.add(getString(R.string.question_11));
        questionList.add(getString(R.string.question_12));
        questionList.add(getString(R.string.question_13));
        questionList.add(getString(R.string.question_14));
        questionList.add(getString(R.string.question_15));
        questionList.add(getString(R.string.question_16));
        questionList.add(getString(R.string.question_17));
        questionList.add(getString(R.string.question_18));

        QuestionnaireRVAdapter adapter = new QuestionnaireRVAdapter(activity, questionList);
        questionnaireRV.setAdapter(adapter);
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