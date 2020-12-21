package com.example.bloodbucket.fragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.BitmapFactory;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.activities.OTPActivity;
import com.example.bloodbucket.models.UserModel;
import com.example.bloodbucket.classes.UtilityClass;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.ArrayList;
import java.util.List;

import pl.aprilapps.easyphotopicker.ChooserType;
import pl.aprilapps.easyphotopicker.DefaultCallback;
import pl.aprilapps.easyphotopicker.EasyImage;
import pl.aprilapps.easyphotopicker.MediaFile;
import pl.aprilapps.easyphotopicker.MediaSource;

public class SignupFragment extends Fragment implements View.OnClickListener, View.OnFocusChangeListener {

    private static final String TAG = "SignupFragment";
    private static final String LOGIN_TAG = "LoginFragment";
    private static final String PROFILE_TAG = "ProfileActivity";
    private Activity activity;
    private Fragment fragment;
    private UtilityClass utilityClass;
    // Toolbar UI
    private TextView toolbarTitleTV;
    private Toolbar toolbar;
    // Signup UI
    private FloatingActionButton signupFAB, loginFAB, addPhotoFAB;
    private CircularImageView profileImageIV;
    private TextInputLayout fullNameTIL, numberTIL, emailTIL, addressTIL, bloodTypeTIL, dobTIL;
    private TextInputEditText fullNameTIET, numberTIET, emailTIET, addressTIET;
    private AutoCompleteTextView bloodTypeACTV;
    private MaterialButton dobBN;
    private RelativeLayout topRL;
    // Data variables
    private List<String> bloodTypeList;
    private int bloodTypePosition = -1;
    private String imagePath = null, activityName;
    private boolean isOkay = true;
    private UserModel userModel;
    // Image variable
    private EasyImage easyImage;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        getValuesOnCreate();
        bindViews(view);
        return view;
    }

    private void getValuesOnCreate() {
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            activityName = bundle.getString("activityName", null);
        }
    }

    private void bindViews(View view) {
        activity = getActivity();
        fragment = this;
        utilityClass = new UtilityClass(activity);
        // Toolbar UI
        toolbar = activity.findViewById(R.id.toolbar);
        toolbarTitleTV = activity.findViewById(R.id.toolbarTitleTV);
        // Signup UI
        topRL = view.findViewById(R.id.topRL);
        profileImageIV = view.findViewById(R.id.profileImageIV);
        profileImageIV.setImageResource(R.drawable.ic_person_add);
        profileImageIV.setTag(R.drawable.ic_person_add);
        fullNameTIL = view.findViewById(R.id.fullNameTIL);
        numberTIL = view.findViewById(R.id.numberTIL);
        emailTIL = view.findViewById(R.id.emailTIL);
        addressTIL = view.findViewById(R.id.addressTIL);
        bloodTypeTIL = view.findViewById(R.id.bloodTypeTIL);
        dobTIL = view.findViewById(R.id.dobTIL);
        dobBN = view.findViewById(R.id.dobBN);
        fullNameTIET = view.findViewById(R.id.fullNameTIET);
        numberTIET = view.findViewById(R.id.numberTIET);
        emailTIET = view.findViewById(R.id.emailTIET);
        addressTIET = view.findViewById(R.id.addressTIET);
        bloodTypeACTV = view.findViewById(R.id.bloodTypeACTV);
        bloodTypeACTV.setInputType(InputType.TYPE_NULL);
        signupFAB = view.findViewById(R.id.signupFAB);
        loginFAB = view.findViewById(R.id.loginFAB);
        addPhotoFAB = view.findViewById(R.id.profileFAB);
        // Image variable
        easyImage = new EasyImage.Builder(activity).allowMultiple(false).setChooserTitle("Pick media").setChooserType(ChooserType.CAMERA_AND_GALLERY).build();
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();

        if (activityName != null && activityName.equals(PROFILE_TAG)) {
            toolbarTitleTV.setText("edit profile");
            ((AppCompatActivity)getActivity()).setSupportActionBar(toolbar);
            ((AppCompatActivity)getActivity()).getSupportActionBar().setDisplayShowTitleEnabled(false);
            ((AppCompatActivity)getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            ((AppCompatActivity)getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
            topRL.setVisibility(View.GONE);
            addPhotoFAB.setImageResource(R.drawable.ic_edit);

            fullNameTIL.setHint("");
            emailTIL.setHint("");
            numberTIL.setHint("");
            addressTIL.setHint("");
            bloodTypeTIL.setHint("");

            String userJson = utilityClass.getValueFromSharedPreference("userJson");
            Gson gson = new Gson();
            userModel = gson.fromJson(userJson, UserModel.class);

            Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);
            fullNameTIET.setHint(userModel.getFullName());
            emailTIET.setHint(userModel.getEmail());
            numberTIET.setHint(userModel.getNumber());
            addressTIET.setHint(userModel.getAddress());
            bloodTypeACTV.setHint(userModel.getBloodType());
            dobBN.setText(userModel.getDateOfBirth());

        } else {
            toolbarTitleTV.setText("signup");
        }

        bindListeners();
    }

    private void bindListeners() {
        signupFAB.setOnClickListener(this);
        loginFAB.setOnClickListener(this);
        addPhotoFAB.setOnClickListener(this );
        dobBN.setOnClickListener(this);
        bloodTypeACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                bloodTypePosition = position;
                utilityClass.disableTILError(bloodTypeTIL);
            }
        });
        if (activityName == null) {
            fullNameTIET.setOnFocusChangeListener(this);
            numberTIET.setOnFocusChangeListener(this);
            emailTIET.setOnFocusChangeListener(this);
            addressTIET.setOnFocusChangeListener(this);
            bloodTypeACTV.setOnFocusChangeListener(this);
            signupFAB.setOnFocusChangeListener(this);
        }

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

        setUpTIETTextWatcher();
    }

    private void setUpTIETTextWatcher() {
        fullNameTIET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                String fullName = fullNameTIET.getText().toString().trim();
//                if (!utilityClass.checkIsNullOrEmpty(fullName)) {
//                    utilityClass.disableTILError(fullNameTIL);
//                }
                utilityClass.validateField(fullNameTIET, fullNameTIL, null);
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
//                String number = numberTIET.getText().toString().trim();
//                if (!utilityClass.checkIsNullOrEmpty(number)) {
//                    utilityClass.disableTILError(numberTIL);
//                }
                utilityClass.validateField(numberTIET, numberTIL, null);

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
//                String email = emailTIET.getText().toString().trim();
//                if (!utilityClass.checkIsNullOrEmpty(email)) {
//                    utilityClass.disableTILError(emailTIL);
//                }
                utilityClass.validateField(emailTIET, emailTIL, null);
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
//                String address = addressTIET.getText().toString().trim();
//                if (!utilityClass.checkIsNullOrEmpty(address)) {
//                    utilityClass.disableTILError(addressTIL);
//                }
                utilityClass.validateField(addressTIET, addressTIL, null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }

    @Override
    public void onClick(View v) {
        if (v == signupFAB) {
            if (activityName != null && activityName.equals(PROFILE_TAG)) {
                validateEditProfileFields();
            } else {
                validateSignupFields();
            }

        } else if (v == loginFAB) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_down, R.anim.slide_out_down)
                    .replace(R.id.fragment_container, new LoginFragment(), LOGIN_TAG)
//                    .addToBackStack(null)
                    .commit();
        } else if (v == addPhotoFAB) {
            easyImage.openChooser(fragment);
        } else if (v == dobBN) {
            showDatePickerDialog();
        }
        utilityClass.hideSoftKeyboard();
    }

    private void validateEditProfileFields() {
        String fullName = fullNameTIET.getText().toString().trim();
        String number = numberTIET.getText().toString().trim();
        String email = emailTIET.getText().toString().trim();
        String address = addressTIET.getText().toString().trim();
        String dateOfBirth = dobBN.getText().toString().trim();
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
                fullName = userModel.getFullName();
            } if (utilityClass.checkIsNullOrEmpty(number)) {
                number = userModel.getNumber();
            } if (utilityClass.checkIsNullOrEmpty(email)) {
                email = userModel.getEmail();
            }  if (utilityClass.checkIsNullOrEmpty(address)) {
                address = userModel.getAddress();
            }  if (utilityClass.checkIsNullOrEmpty(bloodType)) {
                bloodType = userModel.getBloodType();
            }
        } if (fullName.length() < 3) {
            utilityClass.enableTILError(fullNameTIL, "Name should contain at least 3 characters");
        } if (number.length() < 11) {
            utilityClass.enableTILError(numberTIL, "Your number should contain '11' digits");
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableTILError(numberTIL, "Your number should start from '03'");
        } else if (!utilityClass.isEmailAddressValid(email)) {
            utilityClass.enableTILError(emailTIL, "Invalid email address");
        } else if (!fullNameTIL.isErrorEnabled() && !numberTIL.isErrorEnabled() && !emailTIL.isErrorEnabled() && !addressTIL.isErrorEnabled() && !bloodTypeTIL.isErrorEnabled()) {
            if (imagePath == null) {
                imagePath = userModel.getProfileImageURL();
            }

            if (userModel.getProfileImageURL().equals(imagePath) && userModel.getFullName().equals(fullName)
                && userModel.getEmail().equals(email) && userModel.getNumber().equals(number)
                && userModel.getAddress().equals(address) && userModel.getBloodType().equals(bloodType)
                && userModel.getDateOfBirth().equals(dateOfBirth) ) {
                Toast.makeText(activity, "No new data to update.", Toast.LENGTH_SHORT).show();
            } else {
                UserModel updatedUserModel = new UserModel(
                        imagePath,
                        fullName,
                        email,
                        number,
                        address,
                        bloodType,
                        dateOfBirth,
                        userModel.getBloodDonated(),
                        userModel.getBloodReceived()
                );
                checkForDuplication(updatedUserModel);
            }

        }
    }

    private void checkForDuplication(UserModel updatedUserModel) {
        firebaseDB.collection("Users").whereEqualTo("number", updatedUserModel.getNumber()).get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if(task.isSuccessful()){
                            for(DocumentSnapshot documentSnapshot : task.getResult()){
                                String fbNumber = documentSnapshot.getString("number");
                                if(!fbNumber.equals(userModel.getNumber())) {
                                    isOkay = false;
                                    utilityClass.enableTILError(numberTIL, "Number already in use.");
                                }
                            }
                        }
                        firebaseDB.collection("Users").whereEqualTo("email", updatedUserModel.getEmail()).get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if(task.isSuccessful()){
                                            for(DocumentSnapshot documentSnapshot : task.getResult()){
                                                String fbEmail = documentSnapshot.getString("email");
                                                if(!fbEmail.equals(userModel.getEmail())) {
                                                    isOkay = false;
                                                    utilityClass.enableTILError(emailTIL, "Email already in use.");
                                                }
                                            }
                                        }
                                        if (isOkay) {
                                            Intent intent = new Intent(activity, OTPActivity.class);
                                            intent.putExtra("userModel", updatedUserModel);
                                            intent.putExtra("activityName", PROFILE_TAG);
                                            intent.putExtra("oldNumber", userModel.getNumber());
                                            startActivityForResult(intent, 2);
                                            getActivity().overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                                        }
                                    }
                                });
                    }
                });

    }

    @SuppressLint("ResourceAsColor")
    private void validateSignupFields() {
        Boolean isProfilePicChanged = true;
        if (profileImageIV.getTag().toString().equals(String.valueOf(R.drawable.ic_person_add))) {
            utilityClass.animateView(profileImageIV);
            addPhotoFAB.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(activity, android.R.color.holo_red_light)));
            isProfilePicChanged = false;
            Toast.makeText(activity, "Please choose/take a picture", Toast.LENGTH_SHORT).show();
        }
        utilityClass.validateField(fullNameTIET, fullNameTIL, "Please enter your Full name");
        utilityClass.validateField(numberTIET, numberTIL, "Please enter your Number");
        utilityClass.validateField(emailTIET, emailTIL, "Please enter your Email");
        utilityClass.validateField(addressTIET, addressTIL, "Please enter your Address");
        String bloodType;
        try {
            bloodType = bloodTypeList.get(bloodTypePosition);
        } catch (Exception e) {
            bloodType = null;
        }
        if (utilityClass.checkIsNullOrEmpty(bloodType)) {
            utilityClass.enableTILError(bloodTypeTIL, "Please select your Blood type");
        } if (dobBN.getText().toString().equals(getString(R.string.date_of_birth_text))) {
            utilityClass.enableTILError(dobTIL, "Please choose date of birth");
        }


        if (isProfilePicChanged && !fullNameTIL.isErrorEnabled() && !numberTIL.isErrorEnabled() && !emailTIL.isErrorEnabled() && !addressTIL.isErrorEnabled() && !bloodTypeTIL.isErrorEnabled() && !dobTIL.isErrorEnabled()) {
            checkForDuplication();
        }

    }

    private void checkForDuplication() {
        final String fullName = fullNameTIET.getText().toString().trim();
        final String number = numberTIET.getText().toString().trim();
        final String email = emailTIET.getText().toString().trim();
        final String address = addressTIET.getText().toString().trim();
        final String bloodType = bloodTypeList.get(bloodTypePosition);
        final String dateOfBirth = dobBN.getText().toString().trim();
        firebaseDB.collection("Users").whereEqualTo("number", number).get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if(task.isSuccessful()){
                            for(DocumentSnapshot documentSnapshot : task.getResult()){
                                String fbNumber = documentSnapshot.getString("number");
                                if(fbNumber.equals(number)) {
                                    isOkay = false;
                                    utilityClass.enableTILError(numberTIL, "Number already in use.");
                                }
                            }
                        }
                        if (task.getResult().size() == 0) {
                            isOkay = true;
                        }
                        firebaseDB.collection("Users").whereEqualTo("email", email).get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if(task.isSuccessful()){
                                            for(DocumentSnapshot documentSnapshot : task.getResult()){
                                                String fbEmail = documentSnapshot.getString("email");
                                                if(fbEmail.equals(email)) {
                                                    isOkay = false;
                                                    utilityClass.enableTILError(emailTIL, "Email already in use.");
                                                }
                                            }
                                        }
                                        if (task.getResult().size() == 0) {
                                            isOkay = true;
                                        }

                                        if (isOkay) {
                                            UserModel userModel = new UserModel(
                                                    imagePath,
                                                    fullName,
                                                    email,
                                                    number,
                                                    address,
                                                    bloodType,
                                                    dateOfBirth,
                                                    (long) 0,
                                                    (long) 0
                                            );
                                            Intent intent = new Intent(activity, OTPActivity.class);
                                            intent.putExtra("userModel", userModel);
                                            intent.putExtra("activityName", TAG);
                                            startActivityForResult(intent, 1);
                                            getActivity().overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                                        }
                                    }
                                });
                    }
                });

    }

    private void showDatePickerDialog() {
        MaterialDatePicker.Builder builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText(R.string.date_text);
        CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder();
        DateValidatorPointBackward tillCurrentDate = DateValidatorPointBackward.now();
        constraintsBuilder.setValidator(tillCurrentDate);
        builder.setCalendarConstraints(constraintsBuilder.build());
        MaterialDatePicker datePicker = builder.build();
        datePicker.show(getActivity().getSupportFragmentManager(), getString(R.string.tag_date_picker));
        datePicker.addOnPositiveButtonClickListener(new MaterialPickerOnPositiveButtonClickListener() {
            @Override
            public void onPositiveButtonClick(Object selection) {
                dobBN.setText(datePicker.getHeaderText());
                utilityClass.disableTILError(dobTIL);
            }
        });
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (v == fullNameTIET && !hasFocus) {
            if (!utilityClass.validateField(fullNameTIET, fullNameTIL, "Please enter your Full name")) {
                String fullName = fullNameTIET.getText().toString().trim();
                if (fullName.length() < 3) {
                    utilityClass.enableTILError(fullNameTIL, "Name should contain at least 3 characters");
                }
            }
        } else if (v == numberTIET && !hasFocus) {
            if (!utilityClass.validateField(numberTIET, numberTIL, "Please enter your Number")) {
                String number = numberTIET.getText().toString().trim();
                if (number.length() < 11) {
                    utilityClass.enableTILError(numberTIL, "Your number should contain '11' digits");
                } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
                    utilityClass.enableTILError(numberTIL, "Your number should start from '03'");
                }
            }
        } else if (v == emailTIET && !hasFocus) {
            if (!utilityClass.validateField(emailTIET, emailTIL, "Please enter your Email")) {
                String email = emailTIET.getText().toString().trim();
                if (!utilityClass.isEmailAddressValid(email)) {
                    utilityClass.enableTILError(emailTIL, "Invalid email address");
                }
            }
        } else if (v == addressTIET && !hasFocus) {
            utilityClass.validateField(addressTIET, addressTIL, "Please enter your Address");
        } else if (v == bloodTypeACTV && hasFocus) {
            utilityClass.hideSoftKeyboard();
        } else if (v == bloodTypeACTV && !hasFocus) {
            String bloodType;
            if (bloodTypePosition == -1) {
                bloodType = null;
            } else {
                bloodType = bloodTypeList.get(bloodTypePosition);
            }
            if (utilityClass.checkIsNullOrEmpty(bloodType)) {
                utilityClass.enableTILError(bloodTypeTIL, "Please select your Blood type");
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == getActivity().RESULT_OK) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(activity, "Please login to continue.", Toast.LENGTH_SHORT).show();
                        getActivity().getSupportFragmentManager().beginTransaction()
                                .setCustomAnimations(R.anim.slide_in_down, R.anim.slide_out_down)
                                .replace(R.id.fragment_container, new LoginFragment(), LOGIN_TAG)
                                .commit();
                    }
                }, 1000);
            }
        } else if (requestCode == 2) {
            if(resultCode == getActivity().RESULT_OK) {
                getActivity().setResult(getActivity().RESULT_OK);
                getActivity().finish();
            }
        } else {
            easyImage.handleActivityResult(requestCode, resultCode, data, activity, new DefaultCallback() {
                @Override
                public void onMediaFilesPicked(MediaFile[] mediaFiles, MediaSource mediaSource) {
                    for (MediaFile image: mediaFiles) {
                        profileImageIV.setImageBitmap(BitmapFactory.decodeFile(image.getFile().getAbsolutePath(), new BitmapFactory.Options()));
                        profileImageIV.setTag("changed");
                        imagePath = image.getFile().getAbsolutePath();
                        addPhotoFAB.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(activity, R.color.colorAccent)));
                    }
                }
                @Override
                public void onImagePickerError(@NonNull Throwable error, @NonNull MediaSource source) {
                    //Some error handling
                    error.printStackTrace();
                }
            });
        }
    }
}