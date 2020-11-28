package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.vectordrawable.graphics.drawable.Animatable2Compat;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ConfirmationFragment extends Fragment implements View.OnClickListener {

    private static final String TAG = "ConfirmationFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // Confirmation UI
    private TextView titleTV, textTV;
    private ImageView gifIV;
    private FloatingActionButton doneFAB;
    // Firebase variables
    private DatabaseReference firebaseRTDB;
    private String donateBloodRequestId, bloodBankName;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_confirmation, container, false);

        bindViews(view);
        return view;
    }

    private void bindViews(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(activity);
        // Blood Bank
        titleTV = view.findViewById(R.id.titleTV);
        textTV = view.findViewById(R.id.textTV);
        gifIV = view.findViewById(R.id.gifIV);
        doneFAB = view.findViewById(R.id.doneFAB);
        // Firebase variables
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();

        bindListeners();
    }

    private void bindListeners() {
        doneFAB.setOnClickListener(this);

        getDonateBloodRequestIdFromSharedPreference();
    }

    private void getDonateBloodRequestIdFromSharedPreference() {
        donateBloodRequestId = utilityClass.getValueFromSharedPreference("donateBloodRequestId");
        bloodBankName = utilityClass.getValueFromSharedPreference("bloodBankName");
        firebaseRTDB.child("Donate-Blood-Request").child(donateBloodRequestId).addValueEventListener(requestListener);
    }

    ValueEventListener requestListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            String status = snapshot.child("requestStatus").getValue(String.class);
            if (status.equals("pending")) {
                textTV.setText("Please wait while the " + bloodBankName + " accepts your request");
                Glide.with(activity).asGif().load(R.drawable.waiting).into(gifIV);
            } else if (status.equals("accepted")) {
                titleTV.setText(R.string.request_accepted_text);
                textTV.setText("Thank you for donating blood, this will help save more lives");
                Glide.with(activity).asGif().load(R.drawable.completed).into(gifIV);
                doneFAB.setVisibility(View.VISIBLE);
//                Glide.with(activity).asGif().load(R.drawable.completed).listener(new RequestListener<GifDrawable>() {
//                    @Override
//                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<GifDrawable> target, boolean isFirstResource) {
//                        return false;
//                    }
//
//                    @Override
//                    public boolean onResourceReady(GifDrawable resource, Object model, Target<GifDrawable> target, DataSource dataSource, boolean isFirstResource) {
//                        resource.setLoopCount(1);
//                        resource.registerAnimationCallback(new Animatable2Compat.AnimationCallback() {
//                            @Override
//                            public void onAnimationEnd(Drawable drawable) {
//                                doneFAB.setVisibility(View.VISIBLE);
//                            }
//                        });
//                        return false;
//                    }
//                }).into(gifIV);
            }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            Log.e(TAG, "onCancelled: " + error);
        }
    };

    @Override
    public void onClick(View v) {
        if (v == doneFAB) {
            clearSharedPreference();
        }
    }

    private void clearSharedPreference() {
        utilityClass.putValueInSharedPreference("donateBloodRequestId", null);
        utilityClass.putValueInSharedPreference("bloodBankName", null);
        activity.finish();
    }

    @Override
    public void onStop() {
        super.onStop();
        try {
            if (requestListener != null) {
                firebaseRTDB.child("Donate-Blood-Request").child(donateBloodRequestId).removeEventListener(requestListener);
            }
        } catch (Exception e) {
            Log.e(TAG, "onStop: " + e);
        }
    }
}