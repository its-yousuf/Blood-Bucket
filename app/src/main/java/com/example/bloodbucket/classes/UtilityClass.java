package com.example.bloodbucket.classes;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.animation.CycleInterpolator;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.bloodbucket.R;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static android.content.Context.MODE_PRIVATE;

public class UtilityClass {

    private static final String TAG = "UtilityClass";
    private Activity activity;
    private static AlertDialog progressbarDialog;
    // Fragment variables
    private FragmentManager fragmentManager;
    private FragmentTransaction fragmentTransaction;
    private Fragment fragment;
    // Firebase variable
    public static DatabaseReference firebaseRTDB;
    public static FirebaseAuth firebaseAuth;
    public static FirebaseFirestore firebaseDB;
    public static StorageReference firebaseST;

    public UtilityClass(Activity activity) {
        this.activity = activity;
        initializeProgressBar();
    }

    public UtilityClass(Fragment fragment) {
        this.activity = fragment.getActivity();
    }

    public static void initializeFirebaseVariables() {
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseDB = FirebaseFirestore.getInstance();
        firebaseST = FirebaseStorage.getInstance().getReference();
    }

    private List<String> getPermissionList() {
        List<String> permissionList = new ArrayList<>();
        permissionList.add(Manifest.permission.INTERNET);
        permissionList.add(Manifest.permission.CAMERA);
        permissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        permissionList.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permissionList.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        permissionList.add(Manifest.permission.CALL_PHONE);
        return permissionList;
    }

    @SuppressLint("NewApi")
    public boolean checkAllPermissions() {
        String[] permissionArray = new String[1];
        List<String> permissionList= getPermissionList();
        for (String permission: permissionList) {
            if (ActivityCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionArray[permissionArray.length - 1] = permission;
                permissionArray = Arrays.copyOf(permissionArray, permissionArray.length + 1);
            }
        }

        if (permissionArray.length == 1) {
            return true;
        } else {
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length - 1);
            activity.requestPermissions(permissionArray, 1);
            return false;
        }
    }

    public void putValueInSharedPreference(String key, String value) {
        SharedPreferences.Editor editor = activity.getSharedPreferences("userDetails", MODE_PRIVATE).edit();
        editor.putString(key, value);
        editor.apply();
        editor.commit();
    }

    public String getValueFromSharedPreference(String key) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("userDetails", MODE_PRIVATE);
        return sharedPreferences.getString(key, null);
    }

    public void clearSharedPreference() {
        SharedPreferences.Editor editor = activity.getSharedPreferences("userDetails", MODE_PRIVATE).edit();
        editor.clear().apply();
    }

    public UserModel getUser() {
        String userJson = getValueFromSharedPreference("userJson");
        return new Gson().fromJson(userJson, UserModel.class);
    }

    private void initializeProgressBar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = activity.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_progress_bar, null);
        builder.setView(dialogView);
        AlertDialog progressDialog = builder.create();
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        progressbarDialog = progressDialog;
    }

    public void showProgressbar() {
        try {
            progressbarDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "showProgressbar: Unable to show progressbar: " + e);
            initializeProgressBar();
            showProgressbar();
        }
    }

    public void hideProgressbar() {
        progressbarDialog.dismiss();
    }

    public void enableTILError(TextInputLayout view, String errorMsg){
        view.setErrorEnabled(true);
        view.setError(errorMsg);
        animateView(view);
    }

    public void disableTILError(TextInputLayout view){
        view.setErrorEnabled(false);
    }

    public void animateDialog(AlertDialog dialog) {
        dialog.getWindow()
                .getDecorView()
                .animate()
                .translationX(16f)
                .setInterpolator(new CycleInterpolator(7f));
    }

    public void animateView(View view) {
        view.animate()
                .translationX(16f)
                .setInterpolator(new CycleInterpolator(7f));
    }

    public boolean checkIsNullOrEmpty(String value) {
        if (value == null || value.isEmpty() || value.equals("")){
            return true;
        } else {
            return false;
        }
    }

    public boolean validateField(TextInputEditText textInputEditText, TextInputLayout textInputLayout, String msgTIL) {
        if (checkIsNullOrEmpty(textInputEditText.getText().toString().trim())) {
            if (msgTIL != null)
                enableTILError(textInputLayout, msgTIL);
            return true;
        } else {
            disableTILError(textInputLayout);
            return false;
        }
    }

    public boolean isEmailAddressValid(CharSequence email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public void hideSoftKeyboard() {
        if(activity.getCurrentFocus()!=null) {
            InputMethodManager inputMethodManager = (InputMethodManager) activity.getSystemService(INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        }
    }

    private void start(Fragment frag, Map<String, Object> arguments) {
        fragment = frag;
        if (arguments != null) {
            Bundle bundle = new Bundle();
            for (Map.Entry<String, Object> pair: arguments.entrySet()) {
                bundle.putSerializable(pair.getKey(), (Serializable) pair.getValue());
            }
            fragment.setArguments(bundle);
        }
        fragmentManager = ((AppCompatActivity) activity).getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();
    }

    private void end(String tag, boolean stack, @Nullable String addToBackStack) {
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag);
        if (stack) {
            fragmentTransaction.addToBackStack(addToBackStack);
        }
        fragmentTransaction.commit();
    }

    public void setUpFragment(Fragment frag, String tag) {
        start(frag, null);
        end(tag, false, null);
    }

    public void setUpFragment(Fragment frag, String tag, Map<String, Object> arguments) {
        start(frag, arguments);
        end(tag, false, null);
    }

    public void setUpFragment(Fragment frag, String tag, int nextStartAnimation, int nextEndAnimation) {
        start(frag, null);
        fragmentTransaction.setCustomAnimations(nextStartAnimation, nextEndAnimation);
        end(tag, false, null);
    }

    public void setUpFragment(Fragment frag, String tag, int nextStartAnimation, int nextEndAnimation, Map<String, Object> arguments) {
        start(frag, arguments);
        fragmentTransaction.setCustomAnimations(nextStartAnimation, nextEndAnimation);
        end(tag, false, null);
    }


    public void setUpFragment(Fragment frag, String tag, int nextStartAnimation, int nextEndAnimation, int previousStartAnimation, int previousEndAnimation, @Nullable String addToBackStack) {
        start(frag, null);
        fragmentTransaction.setCustomAnimations(nextStartAnimation, nextEndAnimation, previousStartAnimation, previousEndAnimation);
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag);
        end(tag, true, addToBackStack);
    }

    public void setUpFragment(Fragment frag, String tag, int nextStartAnimation, int nextEndAnimation, int previousStartAnimation, int previousEndAnimation, Map<String, Object> arguments, @Nullable String addToBackStack) {
        start(frag, arguments);
        fragmentTransaction.setCustomAnimations(nextStartAnimation, nextEndAnimation, previousStartAnimation, previousEndAnimation);
        fragmentTransaction.replace(R.id.fragment_container, fragment, tag);
        end(tag, true, addToBackStack);
    }

    public static String calculateDateTime(String date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy, hh:mm a");
        Date requestDate = null;
        try {
            requestDate = formatter.parse(date);
        } catch (ParseException e) {
            Log.e(TAG, "calculateDateTime: " + e);
            e.printStackTrace();
            return date;
        }
        long different = System.currentTimeMillis() - requestDate.getTime();

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;
        different = different % daysInMilli;

        long elapsedHours = different / hoursInMilli;
        different = different % hoursInMilli;

        long elapsedMinutes = different / minutesInMilli;
        different = different % minutesInMilli;

        long elapsedSeconds = different / secondsInMilli;

        String output = "";
        if (elapsedDays > 0) output += elapsedDays + (elapsedDays == 1 ? " day" : " days");
        else if (elapsedHours > 0) output += elapsedHours + (elapsedHours == 1 ? " hour" : " hours");
        else if (elapsedMinutes > 0) output += elapsedMinutes + (elapsedMinutes == 1 ? " minute" : " minutes");
        else if (elapsedSeconds > 0) output += elapsedSeconds + (elapsedSeconds == 1 ? " second" : " seconds");

        return output + " ago";
    }
}
