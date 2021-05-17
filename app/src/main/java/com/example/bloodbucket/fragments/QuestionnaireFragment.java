package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Handler;
import android.text.Editable;
import android.text.InputType;
import android.text.Selection;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.QuestionnaireRVAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.RequestModel;
import com.example.bloodbucket.models.ReviewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionnaireFragment extends Fragment implements View.OnClickListener, View.OnFocusChangeListener {

    public static final String TAG = "QuestionnaireFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Questionnaire UI
    private RecyclerView questionnaireRV;
    private FloatingActionButton doneFAB;
    private TextInputLayout cnicTIL, ageTIL, genderTIL, weightTIL, temperatureTIL, hemoglobinTIL, hctTIL, countPLTTIL, wbcTIL;
    private TextInputEditText cnicTIET, ageTIET, weightTIET, temperatureTIET, hemoglobinTIET, hctTIET, countPLTTIET, wbcTIET;
    private AutoCompleteTextView genderACTV;
    private NestedScrollView mainNSV;
    // Data variables
    private String activityName;
    private List<String> genderList, questionList, reasonList;
    private List<ReviewModel> reviewModelList;
    private int genderPosition = -1;
    private RequestModel requestModel;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_questionnaire, container, false);

        getValuesOnCreate();
        bindUI(view);
        return view;
    }

    private void getValuesOnCreate() {
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            activityName = (String) bundle.getSerializable("activityName");
            requestModel = (RequestModel) bundle.getSerializable("requestModel");
        }
    }

    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // Questionnaire UI
        mainNSV = view.findViewById(R.id.mainNSV);
        questionnaireRV = view.findViewById(R.id.questionnaireRV);
        questionnaireRV.setHasFixedSize(true);
        questionnaireRV.setLayoutManager(new LinearLayoutManager(activity));
        doneFAB = view.findViewById(R.id.doneFAB);
        cnicTIL = view.findViewById(R.id.cnicTIL);
        ageTIL = view.findViewById(R.id.ageTIL);
        genderTIL = view.findViewById(R.id.genderTIL);
        weightTIL = view.findViewById(R.id.weightTIL);
        temperatureTIL = view.findViewById(R.id.temperatureTIL);
        hemoglobinTIL = view.findViewById(R.id.hemoglobinTIL);
        hctTIL = view.findViewById(R.id.hctTIL);
        countPLTTIL = view.findViewById(R.id.countPLTTIL);
        wbcTIL = view.findViewById(R.id.wbcTIL);
        cnicTIET = view.findViewById(R.id.cnicTIET);
        ageTIET = view.findViewById(R.id.ageTIET);
        genderACTV = view.findViewById(R.id.genderACTV);
        genderACTV.setInputType(InputType.TYPE_NULL);
        weightTIET = view.findViewById(R.id.weightTIET);
        temperatureTIET = view.findViewById(R.id.temperatureTIET);
        hemoglobinTIET = view.findViewById(R.id.hemoglobinTIET);
        hctTIET = view.findViewById(R.id.hctTIET);
        countPLTTIET = view.findViewById(R.id.countPLTTIET);
        wbcTIET = view.findViewById(R.id.wbcTIET);

        bindListeners();
    }

    private void bindListeners() {
        doneFAB.setOnClickListener(this);
        cnicTIET.setOnFocusChangeListener(this);
        ageTIET.setOnFocusChangeListener(this);
        genderACTV.setOnFocusChangeListener(this);
        weightTIET.setOnFocusChangeListener(this);
        temperatureTIET.setOnFocusChangeListener(this);
        genderACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                genderPosition = position;
                utilityClass.disableTILError(genderTIL);
            }
        });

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

        QuestionnaireRVAdapter adapter = new QuestionnaireRVAdapter(questionList);
        questionnaireRV.setAdapter(adapter);

        setUpReasonList();
    }

    private void setUpReasonList() {
        reasonList = new ArrayList<>();
        reasonList.add(getString(R.string.reason_1));
        reasonList.add(getString(R.string.reason_2));
        reasonList.add(getString(R.string.reason_3));
        reasonList.add(getString(R.string.reason_4));
        reasonList.add(getString(R.string.reason_5));
        reasonList.add(getString(R.string.reason_6));
        reasonList.add(getString(R.string.reason_7));
        reasonList.add(getString(R.string.reason_8));
        reasonList.add(getString(R.string.reason_9));
        reasonList.add(getString(R.string.reason_10));
        reasonList.add(getString(R.string.reason_11));
        reasonList.add(getString(R.string.reason_12));
        reasonList.add(getString(R.string.reason_13));
        reasonList.add(getString(R.string.reason_14));
        reasonList.add(getString(R.string.reason_15));
        reasonList.add(getString(R.string.reason_16));
        reasonList.add(getString(R.string.reason_17));
        reasonList.add(getString(R.string.reason_18));

        setUpTIETTextWatcher();
    }

    private void setUpTIETTextWatcher() {
        cnicTIET.addTextChangedListener(new TextWatcher() {
            private boolean isFormatting;
            private boolean deletingHyphen;
            private int hyphenStart;
            private boolean deletingBackward;

            @Override
            public void afterTextChanged(Editable text) {
                if (isFormatting)
                    return;

                isFormatting = true;

                // If deleting hyphen, also delete character before or after it
                if (deletingHyphen && hyphenStart > 0) {
                    if (deletingBackward) {
                        if (hyphenStart - 1 < text.length()) {
                            text.delete(hyphenStart - 1, hyphenStart);
                        }
                    } else if (hyphenStart < text.length()) {
                        text.delete(hyphenStart, hyphenStart + 1);
                    }
                }
                if (text.length() == 5 || text.length() == 13) {
                    text.append('-');
                }

                isFormatting = false;
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if (isFormatting)
                    return;

                // Make sure user is deleting one char, without a selection
                final int selStart = Selection.getSelectionStart(s);
                final int selEnd = Selection.getSelectionEnd(s);
                if (s.length() > 1 // Can delete another character
                        && count == 1 // Deleting only one character
                        && after == 0 // Deleting
                        && s.charAt(start) == '-' // a hyphen
                        && selStart == selEnd) { // no selection
                    deletingHyphen = true;
                    hyphenStart = start;
                    // Check if the user is deleting forward or backward
                    if (selStart == start + 1) {
                        deletingBackward = true;
                    } else {
                        deletingBackward = false;
                    }
                } else {
                    deletingHyphen = false;
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
        });

        ageTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                utilityClass.validateField(ageTIET, ageTIL, null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        weightTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                utilityClass.validateField(weightTIET, weightTIL, null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        temperatureTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                utilityClass.validateField(temperatureTIET, temperatureTIL, null);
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
        }
    }

    private void showUnableToDonateBloodDialog(String msg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(R.string.cannot_donate_blood_title);
        builder.setMessage(msg);
        builder.setNeutralButton(R.string.ok_text, new DialogInterface.OnClickListener() {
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

    private void validateFields() {
        String cnic = cnicTIET.getText().toString().trim();
        String age = ageTIET.getText().toString().trim();
        String weight = weightTIET.getText().toString().trim();
        String temperature = temperatureTIET.getText().toString().trim();
        String gender;
        try {
            gender = genderList.get(genderPosition);
        } catch (Exception e) {
            gender = null;
        }
        if (utilityClass.checkIsNullOrEmpty(cnic)
                || utilityClass.checkIsNullOrEmpty(age)
                || utilityClass.checkIsNullOrEmpty(weight)
                || utilityClass.checkIsNullOrEmpty(temperature)
                || utilityClass.checkIsNullOrEmpty(gender)) {
            if (utilityClass.checkIsNullOrEmpty(cnic)) {
                utilityClass.enableTILError(cnicTIL, "Please enter your CNIC");
            } if (utilityClass.checkIsNullOrEmpty(age)) {
                utilityClass.enableTILError(ageTIL, "Please enter your Age");
            } if (utilityClass.checkIsNullOrEmpty(weight)) {
                utilityClass.enableTILError(weightTIL, "Please enter your Weight");
            }  if (utilityClass.checkIsNullOrEmpty(temperature)) {
                utilityClass.enableTILError(temperatureTIL, "Please enter your Temperature");
            }  if (utilityClass.checkIsNullOrEmpty(gender)) {
                utilityClass.enableTILError(genderTIL, "Please enter Gender");
            }
        } else if (!cnicTIL.isErrorEnabled() && !ageTIL.isErrorEnabled() && !genderTIL.isErrorEnabled() && !weightTIL.isErrorEnabled() && !temperatureTIL.isErrorEnabled()) {
            reviewModelList = new ArrayList<>();
            reviewModelList.add(new ReviewModel("Is your CNIC correct?", cnicTIET.getText().toString().trim()));
            reviewModelList.add(new ReviewModel("Is your Age correct?", ageTIET.getText().toString().trim()));
            reviewModelList.add(new ReviewModel("Is your Gender correct?", genderList.get(genderPosition)));
            reviewModelList.add(new ReviewModel("Is your Weight correct?", weightTIET.getText().toString().trim()));
            reviewModelList.add(new ReviewModel("Is your Temperature correct?", temperatureTIET.getText().toString().trim()));
            reviewModelList.add(new ReviewModel("Is your Hemoglobin correct?", hemoglobinTIET.getText().toString().trim().equals("") ? "-" : hemoglobinTIET.getText().toString().trim()));
            reviewModelList.add(new ReviewModel("Is your HCT correct?",  hctTIET.getText().toString().trim().equals("") ? "-" : hctTIET.getText().toString().trim()));
            reviewModelList.add(new ReviewModel("Is your Count PLT correct?", countPLTTIET.getText().toString().trim().equals("") ? "-" : countPLTTIET.getText().toString().trim()));
            reviewModelList.add(new ReviewModel("Is your WBC correct?",  wbcTIET.getText().toString().trim().equals("") ? "-" : wbcTIET.getText().toString().trim()));
            for (int i = 0; i < questionList.size(); i++) {
                View viewHolder = questionnaireRV.findViewHolderForAdapterPosition(i).itemView;
                RadioGroup optionRG = viewHolder.findViewById(R.id.optionRG);
                int selectOptionID = optionRG.getCheckedRadioButtonId();
                if (selectOptionID == -1) {
                    mainNSV.smoothScrollTo(
                            0, // x - for horizontal
                            (int) viewHolder.getY()
                    );
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            utilityClass.animateView(viewHolder);
                            Toast.makeText(activity, "Please choose an option", Toast.LENGTH_SHORT).show();
                        }
                    }, 300);
                    return;
                } else {
                    String optionText = ((RadioButton) viewHolder.findViewById(selectOptionID)).getText().toString();
                    if (i == 0 || i == 4 || i == 17) {
                        if (!optionText.equals(getString(R.string.yes_text))) {
                            mainNSV.smoothScrollTo(
                                    0, // x - for horizontal
                                    (int) viewHolder.getY()
                            );
                            showUnableToDonateBloodDialog(reasonList.get(i));
                            return;
                        }
                    } else {
                        if (!optionText.equals(getString(R.string.no_text))) {
                            mainNSV.smoothScrollTo(
                                    0, // x - for horizontal
                                    (int) viewHolder.getY()
                            );
                            showUnableToDonateBloodDialog(reasonList.get(i));
                            return;
                        }
                    }
                    reviewModelList.add(new ReviewModel(questionList.get(i), optionText));
                }
            }
            Map<String, Object> arguments = new HashMap<>();
            arguments.put("reviewModelList", (Serializable) reviewModelList);
            if (activityName != null && activityName.equals(RequestDetailFragment.TAG)) {
                arguments.put("activityName", activityName);
                arguments.put("requestModel", requestModel);
                utilityClass.setUpFragment(new ReviewFragment(), ReviewFragment.TAG, R.anim.slide_in_left, R.anim.slide_out_left, R.anim.slide_in_right, R.anim.slide_out_right, arguments, (String) null);
            } else {
                utilityClass.setUpFragment(new BloodBankFragment(), BloodBankFragment.TAG, R.anim.slide_in_left, R.anim.slide_out_left, R.anim.slide_in_right, R.anim.slide_out_right, arguments, (String) null);
            }

        }
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (v == cnicTIET && !hasFocus) {
            if (!utilityClass.validateField(cnicTIET, cnicTIL, "Please enter your CNIC")) {
                String fullName = cnicTIET.getText().toString().trim();
                if (fullName.length() < 15) {
                    utilityClass.enableTILError(cnicTIL, "CNIC should contain at least 16 digits");
                }
            }
        } else if (v == ageTIET && !hasFocus) {
            if (!utilityClass.validateField(ageTIET, ageTIL, "Please enter your Age")) {
                String number = ageTIET.getText().toString().trim();
                if (Integer.valueOf(number) < 18 || Integer.valueOf(number) > 65) {
                    utilityClass.enableTILError(ageTIL, "Age should be between 18 - 65");
                }
            }
        } else if (v == genderACTV && hasFocus) {
            utilityClass.hideSoftKeyboard();
        } else if (v == genderACTV && !hasFocus) {
            String gender;
            if (genderPosition == -1) {
                gender = null;
            } else {
                gender = genderList.get(genderPosition);
            }
            if (utilityClass.checkIsNullOrEmpty(gender)) {
                utilityClass.enableTILError(genderTIL, "Please select Gender");
            }
        } else if (v == weightTIET && !hasFocus) {
            if (!utilityClass.validateField(weightTIET, weightTIL, "Please enter your Weight")) {
                String weight = weightTIET.getText().toString().trim();
                if (Integer.valueOf(weight) < 50 || Integer.valueOf(weight) > 130) {
                    utilityClass.enableTILError(weightTIL, "Weight should be between 50 - 130 KG");
                }
            }
        } else if (v == temperatureTIET && !hasFocus) {
            if (!utilityClass.validateField(temperatureTIET, temperatureTIL, "Please enter your Temperature")) {
                String temperature = temperatureTIET.getText().toString().trim();
                if (Integer.valueOf(temperature) < 97 || Integer.valueOf(temperature) > 100) {
                    utilityClass.enableTILError(temperatureTIL, "Temperature should be between 97 - 100 °C");
                }
            }
        }
    }
}