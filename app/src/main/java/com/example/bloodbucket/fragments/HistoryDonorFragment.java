package com.example.bloodbucket.fragments;

import android.app.Activity;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bloodbucket.R;
import com.example.bloodbucket.adapters.HistoryDonorRVAdapter;
import com.example.bloodbucket.classes.UtilityClass;
import com.example.bloodbucket.models.DonateBloodRequestModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import static com.example.bloodbucket.classes.UtilityClass.firebaseDB;

public class HistoryDonorFragment extends Fragment {

    private static final String TAG = "HistoryDonorFragment";
    private Activity activity;
    private UtilityClass utilityClass;
    // History Donor UI
    private TextView noRequestTV;
    private RecyclerView requestRV;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history_donor, container, false);

        bindUI(view);
        return view;
    }

    private void bindUI(View view) {
        activity = getActivity();
        utilityClass = new UtilityClass(this);
        // History Donor UI
        noRequestTV = view.findViewById(R.id.noRequestTV);
        requestRV = view.findViewById(R.id.requestRV);
        requestRV.setHasFixedSize(true);
        requestRV.setLayoutManager(new LinearLayoutManager(activity));

        setUpRV();
    }

    private void setUpRV() {
        UserModel userModel = utilityClass.getUser();
        firebaseDB.collection("Users").document(userModel.getDocumentId()).collection("Donor-History").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            if (task.getResult().size() != 0) {
                                List<DonateBloodRequestModel> donateBloodRequestModelList = new ArrayList<>();
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    donateBloodRequestModelList.add(document.toObject(DonateBloodRequestModel.class));
                                }
                                HistoryDonorRVAdapter adapter = new HistoryDonorRVAdapter(donateBloodRequestModelList);
                                requestRV.setAdapter(adapter);
                            } else {
                                requestRV.setVisibility(View.GONE);
                                noRequestTV.setVisibility(View.VISIBLE);
                            }
                        } else {
                            Toast.makeText(activity, task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Error getting documents: setUpRV: ", task.getException());
                        }
                    }
                });
    }
}