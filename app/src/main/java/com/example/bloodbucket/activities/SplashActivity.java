package com.example.bloodbucket.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.interfaces.API;
import com.example.bloodbucket.models.NotificationModel;
import com.example.bloodbucket.models.PushNotificationModel;
import com.example.bloodbucket.models.UserModel;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SplashActivity extends AppCompatActivity {

    public static final String TAG = "SplashActivity";
    private Activity activity;
    private UtilityClass utilityClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        utilityClass.initializeFirebaseVariables();

        // Subscribing to Firebase Notification
        FirebaseMessaging.getInstance().subscribeToTopic("/topics/Receive");

        if (utilityClass.checkAllPermissions()) {
            checkIfAlreadyLoggedIn();
        }
    }

    private void checkIfAlreadyLoggedIn() {
        UserModel userModel = utilityClass.getUser();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (userModel != null) {
                    startActivity(new Intent(activity, HomeActivity.class));
//                    startActivity(new Intent(activity, HistoryActivity.class));
                } else {
                    startActivity(new Intent(activity, LoginSignupActivity.class));
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                }
                finish();
            }
        },2000 );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            boolean areAllPermissionGranted = true;
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    areAllPermissionGranted = false;
                }
            }
            if (!areAllPermissionGranted) {
                Toast.makeText(activity, "Permissions were not granted, some features will be disabled.", Toast.LENGTH_LONG).show();
            }
            checkIfAlreadyLoggedIn();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}