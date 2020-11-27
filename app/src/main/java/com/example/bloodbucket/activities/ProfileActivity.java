package com.example.bloodbucket.activities;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.fragments.LoginFragment;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;
import com.mikhaellopez.circularimageview.CircularImageView;

public class ProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "ProfileActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // Profile UI
    private CircularImageView profileImageIV;
    private TextView nameTV, emailTV, numberTV, addressTV, bloodTypeTV, dateOfBirthTV;
    private FloatingActionButton editProfileFAB, backFAB;
    private MaterialCardView profileCV;
    // Data variables
    private Animator currentAnimator;
    private int shortAnimationDuration;
    private UserModel userModel;
    // Firebase variable
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseDB;
    private StorageReference firebaseST;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        bindUI();
    }

    private void bindUI() {
        activity = this;
        utilityClass = new UtilityClass(activity);
        // Profile UI
        profileImageIV = findViewById(R.id.profileImageIV);
        findViewById(R.id.profileFAB).setVisibility(View.GONE);
        nameTV = findViewById(R.id.nameTV);
        emailTV = findViewById(R.id.emailTV);
        numberTV = findViewById(R.id.numberTV);
        addressTV = findViewById(R.id.addressTV);
        bloodTypeTV = findViewById(R.id.bloodTypeTV);
        dateOfBirthTV = findViewById(R.id.dateOfBirthTV);
        editProfileFAB = findViewById(R.id.editProfileFAB);
        backFAB = findViewById(R.id.backFAB);

        bindListeners();
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
        editProfileFAB.setOnClickListener(this);
        profileImageIV.setOnClickListener(this);

        getUserFromSharedPreference();
    }

    private void getUserFromSharedPreference() {
        String userJson = utilityClass.getValueFromSharedPreference("userJson");
        Gson gson = new Gson();
        userModel = gson.fromJson(userJson, UserModel.class);

        showData();
    }

    private void showData() {
        nameTV.setText(userModel.getFullName());
        emailTV.setText(userModel.getEmail());
        numberTV.setText(userModel.getNumber());
        addressTV.setText(userModel.getAddress());
        bloodTypeTV.setText(userModel.getBloodType());
        dateOfBirthTV.setText(userModel.getDateOfBirth());
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            setResult(RESULT_OK);
            finish();
        } else if (v == profileImageIV) {
//            final ImageView expandedImageView = (ImageView) findViewById(
//                    R.id.expanded_image);
//            Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(expandedImageView);
//            expandedImageView.setVisibility(View.VISIBLE);
//            expandedImageView.bringToFront();
//            backFAB.bringToFront();

//            zoomImageFromThumb();
        } else if (v == editProfileFAB) {
            Intent intent = new Intent(activity, LoginSignupActivity.class);
            intent.putExtra("activityName", TAG);
            startActivityForResult(intent, 1);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
               getUserFromSharedPreference();
            }
        }
    }

    private void zoomImageFromThumb() {
        // If there's an animation in progress, cancel it
        // immediately and proceed with this one.
        if (currentAnimator != null) {
            currentAnimator.cancel();
        }

        // Load the high-resolution "zoomed-in" image.
        final ImageView expandedImageView = (ImageView) findViewById(
                R.id.expanded_image);
        expandedImageView.setImageResource(R.drawable.app_logo);
        Glide.with(activity).load(userModel.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(expandedImageView);

        // Calculate the starting and ending bounds for the zoomed-in image.
        // This step involves lots of math. Yay, math.
        final Rect startBounds = new Rect();
        final Rect finalBounds = new Rect();
        final Point globalOffset = new Point();

        // The start bounds are the global visible rectangle of the thumbnail,
        // and the final bounds are the global visible rectangle of the container
        // view. Also set the container view's offset as the origin for the
        // bounds, since that's the origin for the positioning animation
        // properties (X, Y).
        profileImageIV.getGlobalVisibleRect(startBounds);
        findViewById(R.id.container)
                .getGlobalVisibleRect(finalBounds, globalOffset);
        startBounds.offset(-globalOffset.x, -globalOffset.y);
        finalBounds.offset(-globalOffset.x, -globalOffset.y);

        // Adjust the start bounds to be the same aspect ratio as the final
        // bounds using the "center crop" technique. This prevents undesirable
        // stretching during the animation. Also calculate the start scaling
        // factor (the end scaling factor is always 1.0).
        float startScale;
        if ((float) finalBounds.width() / finalBounds.height()
                > (float) startBounds.width() / startBounds.height()) {
            // Extend start bounds horizontally
            startScale = (float) startBounds.height() / finalBounds.height();
            float startWidth = startScale * finalBounds.width();
            float deltaWidth = (startWidth - startBounds.width()) / 2;
            startBounds.left -= deltaWidth;
            startBounds.right += deltaWidth;
        } else {
            // Extend start bounds vertically
            startScale = (float) startBounds.width() / finalBounds.width();
            float startHeight = startScale * finalBounds.height();
            float deltaHeight = (startHeight - startBounds.height()) / 2;
            startBounds.top -= deltaHeight;
            startBounds.bottom += deltaHeight;
        }

        // Hide the thumbnail and show the zoomed-in view. When the animation
        // begins, it will position the zoomed-in view in the place of the
        // thumbnail.
        profileImageIV.setAlpha(0f);
        expandedImageView.setVisibility(View.VISIBLE);

        // Set the pivot point for SCALE_X and SCALE_Y transformations
        // to the top-left corner of the zoomed-in view (the default
        // is the center of the view).
        expandedImageView.setPivotX(0f);
        expandedImageView.setPivotY(0f);

        // Construct and run the parallel animation of the four translation and
        // scale properties (X, Y, SCALE_X, and SCALE_Y).
        AnimatorSet set = new AnimatorSet();
        set
                .play(ObjectAnimator.ofFloat(expandedImageView, View.X,
                        startBounds.left, finalBounds.left))
                .with(ObjectAnimator.ofFloat(expandedImageView, View.Y,
                        startBounds.top, finalBounds.top))
                .with(ObjectAnimator.ofFloat(expandedImageView, View.SCALE_X,
                        startScale, 1f))
                .with(ObjectAnimator.ofFloat(expandedImageView,
                        View.SCALE_Y, startScale, 1f));
        set.setDuration(shortAnimationDuration);
        set.setInterpolator(new DecelerateInterpolator());
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                currentAnimator = null;
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                currentAnimator = null;
            }
        });
        set.start();
        currentAnimator = set;

        // Upon clicking the zoomed-in image, it should zoom back down
        // to the original bounds and show the thumbnail instead of
        // the expanded image.
        final float startScaleFinal = startScale;
        expandedImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (currentAnimator != null) {
                    currentAnimator.cancel();
                }

                // Animate the four positioning/sizing properties in parallel,
                // back to their original values.
                AnimatorSet set = new AnimatorSet();
                set.play(ObjectAnimator
                        .ofFloat(expandedImageView, View.X, startBounds.left))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.Y,startBounds.top))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.SCALE_X, startScaleFinal))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.SCALE_Y, startScaleFinal));
                set.setDuration(shortAnimationDuration);
                set.setInterpolator(new DecelerateInterpolator());
                set.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        profileImageIV.setAlpha(1f);
                        expandedImageView.setVisibility(View.GONE);
                        currentAnimator = null;
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        profileImageIV.setAlpha(1f);
                        expandedImageView.setVisibility(View.GONE);
                        currentAnimator = null;
                    }
                });
                set.start();
                currentAnimator = set;
            }
        });
    }
}