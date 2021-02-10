package com.example.bloodbucket.classes;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.animation.CycleInterpolator;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.example.bloodbucket.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static android.content.Context.INPUT_METHOD_SERVICE;
import static android.content.Context.MODE_PRIVATE;

public class UtilityClass {

    private Activity activity;

    public UtilityClass(Activity activity) {
        this.activity = activity;
    }

    private List<String> getPermissionList() {
        List<String> permissionList = new ArrayList<>();
        permissionList.add(Manifest.permission.INTERNET);
        permissionList.add(Manifest.permission.CAMERA);
        permissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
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

    public AlertDialog initializeProgressBar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = activity.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_progress_bar, null);
        builder.setView(dialogView);
        AlertDialog progressDialog = builder.create();
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        return progressDialog;
    }

    public String getToken(){
        SharedPreferences sharedPreferences = activity.getSharedPreferences("clientDetails", Context.MODE_PRIVATE);
        return sharedPreferences.getString("token", null);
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
}
