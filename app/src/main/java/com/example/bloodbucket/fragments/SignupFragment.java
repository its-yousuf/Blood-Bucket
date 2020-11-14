package com.example.bloodbucket.fragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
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
import com.example.bloodbucket.activities.OTPActivity;
import com.example.bloodbucket.models.UserModel;
import com.example.bloodbucket.classes.UtilityClass;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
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
    private Activity activity;
    private Fragment fragment;
    private UtilityClass utilityClass;
    // Toolbar UI
    private TextView toolbarTitleTV;
    // Signup UI
    private FloatingActionButton signupFAB, loginFAB, addPhotoFAB;
    private ImageView profileImageIV;
    private TextInputLayout fullNameTIL, numberTIL, emailTIL, addressTIL, bloodTypeTIL;
    private TextInputEditText fullNameTIET, numberTIET, emailTIET, addressTIET;
    private AutoCompleteTextView bloodACTV;
    // Data variables
    private List<String> bloodTypeList;
    private int bloodTypePosition = -1;
    private String imagePath;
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

        bindViews(view);
        return view;
    }

    private void bindViews(View view) {
        activity = getActivity();
        fragment = this;
        utilityClass = new UtilityClass(activity);
        // Toolbar UI
        toolbarTitleTV = activity.findViewById(R.id.toolbarTitleTV);
        toolbarTitleTV.setText("signup");
        // Signup UI
        profileImageIV = view.findViewById(R.id.profileImageIV);
        profileImageIV.setClipToOutline(true);
        profileImageIV.setImageResource(R.drawable.ic_person_add);
        profileImageIV.setTag(R.drawable.ic_person_add);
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
        addPhotoFAB = view.findViewById(R.id.addPhotoFAB);
        // Image variable
        easyImage = new EasyImage.Builder(activity).allowMultiple(false).setChooserTitle("Pick media").setChooserType(ChooserType.CAMERA_AND_GALLERY).build();
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();

        bindListeners();
    }

    private void bindListeners() {
        signupFAB.setOnClickListener(this);
        loginFAB.setOnClickListener(this);
        addPhotoFAB.setOnClickListener(this);
        bloodACTV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                bloodTypePosition = position;
                utilityClass.disableTILError(bloodTypeTIL);
            }
        });
        fullNameTIET.setOnFocusChangeListener(this);
        numberTIET.setOnFocusChangeListener(this);
        emailTIET.setOnFocusChangeListener(this);
        addressTIET.setOnFocusChangeListener(this);
        bloodACTV.setOnFocusChangeListener(this);
        signupFAB.setOnFocusChangeListener(this);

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
            validateFields();
            utilityClass.hideSoftKeyboard();
        } else if (v == loginFAB) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_down, R.anim.slide_out_down)
                    .replace(R.id.fragment_container, new LoginFragment(), LOGIN_TAG)
//                    .addToBackStack(null)
                    .commit();
        } else if (v == addPhotoFAB) {
            easyImage.openChooser(fragment);
        }
    }

    @SuppressLint("ResourceAsColor")
    private void validateFields() {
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
        }

        if (!fullNameTIL.isErrorEnabled() && !numberTIL.isErrorEnabled() && !emailTIL.isErrorEnabled() && !addressTIL.isErrorEnabled() && !bloodTypeTIL.isErrorEnabled() && isProfilePicChanged) {
            checkForDuplication();
        }
//        String fullName = fullNameTIET.getText().toString().trim();
//        String number = numberTIET.getText().toString().trim();
//        String email = emailTIET.getText().toString().trim();
//        String address = addressTIET.getText().toString().trim();
//        String bloodType;
//        try {
//            bloodType = bloodTypeList.get(bloodTypePosition);
//        } catch (Exception e) {
//            bloodType = null;
//        }
//        if (utilityClass.checkIsNullOrEmpty(fullName)
//            || utilityClass.checkIsNullOrEmpty(number)
//            || utilityClass.checkIsNullOrEmpty(email)
//            || utilityClass.checkIsNullOrEmpty(address)
//            || utilityClass.checkIsNullOrEmpty(bloodType)) {
//            if (utilityClass.checkIsNullOrEmpty(fullName)) {
//                utilityClass.enableTILError(fullNameTIL, "Please enter your Full name");
//                utilityClass.animateView(fullNameTIL);
//            } if (utilityClass.checkIsNullOrEmpty(number)) {
//                utilityClass.enableTILError(numberTIL, "Please enter your Number");
//                utilityClass.animateView(numberTIL);
//            } if (utilityClass.checkIsNullOrEmpty(email)) {
//                utilityClass.enableTILError(emailTIL, "Please enter your Email");
//                utilityClass.animateView(emailTIL);
//            }  if (utilityClass.checkIsNullOrEmpty(address)) {
//                utilityClass.enableTILError(addressTIL, "Please enter your Address");
//                utilityClass.animateView(addressTIL);
//            }  if (utilityClass.checkIsNullOrEmpty(bloodType)) {
//                utilityClass.enableTILError(bloodTypeTIL, "Please select your Blood type");
//                utilityClass.animateView(bloodTypeTIL);
//            }
//        } else if (number.length() < 11) {
//            utilityClass.enableTILError(numberTIL, "Your number should contain '11' digits");
//            utilityClass.animateView(numberTIL);
//        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
//            utilityClass.enableTILError(numberTIL, "Your number should start from '03'");
//            utilityClass.animateView(numberTIL);
//        } else if (!utilityClass.isEmailAddressValid(email)) {
//            utilityClass.enableTILError(emailTIL, "Invalid email address");
//            utilityClass.animateView(emailTIL);
//        } else if (!fullNameTIL.isErrorEnabled() && !numberTIL.isErrorEnabled() && !emailTIL.isErrorEnabled() && !addressTIL.isErrorEnabled() && !bloodTypeTIL.isErrorEnabled()) {
//            Toast.makeText(activity, "Working.", Toast.LENGTH_SHORT).show();
//        }
    }

    private boolean isOkay = true;
    private void checkForDuplication() {
        final String fullName = fullNameTIET.getText().toString().trim();
        final String number = numberTIET.getText().toString().trim();
        final String email = emailTIET.getText().toString().trim();
        final String address = addressTIET.getText().toString().trim();
        final String bloodType = bloodTypeList.get(bloodTypePosition);;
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
        } else if (v == bloodACTV && !hasFocus) {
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
            });
        }
    }
}