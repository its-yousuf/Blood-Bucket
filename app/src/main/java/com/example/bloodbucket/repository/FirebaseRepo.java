package com.example.bloodbucket.repository;

import android.content.Intent;

import androidx.annotation.NonNull;

import com.example.bloodbucket.R;
import com.example.bloodbucket.activities.OTPActivity;
import com.example.bloodbucket.interfaces.UserModelInterface;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class FirebaseRepo {

    private static FirebaseRepo instance;
    // Firebase variables
    private static FirebaseFirestore firebaseDB;
    // Interface variables
    private UserModelInterface userModelInterface;

    public static FirebaseRepo getInstance() {
        if (instance == null) {
            instance = new FirebaseRepo();
            firebaseDB = FirebaseFirestore.getInstance();
        }
        return instance;
    }

    public void checkIfUserExists(final String number) {
        firebaseDB.collection("Users").whereEqualTo("number", number).get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (DocumentSnapshot documentSnapshot : task.getResult()) {
                                String fbNumber = documentSnapshot.getString("number");
                                if (fbNumber.equals(number)) {
                                    userModelInterface.checkIfUserExistsCallback(documentSnapshot.toObject(UserModel.class));
//                                    Intent intent = new Intent(activity, OTPActivity.class);
//                                    intent.putExtra("activityName", TAG);
//                                    intent.putExtra("userModel", userModel);
//                                    startActivity(intent);
//                                    getActivity().overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                                }
                            }
                        }
                        if (task.getResult().size() == 0) {
                            userModelInterface.checkIfUserExistsCallback(null);
//                            utilityClass.enableTILError(numberTIL, "Number does not exist. Signup");
                        }
                    }
                });
    }
}
