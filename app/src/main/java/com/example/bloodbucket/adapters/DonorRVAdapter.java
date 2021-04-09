package com.example.bloodbucket.adapters;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bloodbucket.R;
import com.example.bloodbucket.models.DonorStatusModel;
import com.example.bloodbucket.models.UserModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.List;

public class DonorRVAdapter extends RecyclerView.Adapter<DonorRVAdapter.Item_Donor> {

    private Activity activity;
    private List<DonorStatusModel> donorStatusModelList;

    public DonorRVAdapter(Activity activity, List<DonorStatusModel> donorStatusModelList) {
        this.activity = activity;
        this.donorStatusModelList = donorStatusModelList;
    }

    @NonNull
    @Override
    public Item_Donor onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Item_Donor(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donor, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Item_Donor holder, int position) {
        if (donorStatusModelList.get(position) != null) {
            holder.bind(donorStatusModelList.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return donorStatusModelList.size();
    }

    public class Item_Donor extends RecyclerView.ViewHolder {

        private TextView statusTV, nameTV;
        private ImageView statusIconIV;
        private CircularImageView profileImageIV;
        private FloatingActionButton callFAB, profileFAB;
        // Profile Dialog UI
        private AlertDialog profileDialog;
        private CircularImageView profile_profileImageIV;
        private TextView profile_nameTV, profile_emailTV, profile_numberTV, profile_addressTV, profile_bloodTypeTV, profile_dateOfBirthTV, profile_lastDonationDateTV;
        private ImageButton profile_closeIB;

        public Item_Donor(@NonNull View itemView) {
            super(itemView);
            statusTV = itemView.findViewById(R.id.statusTV);
            nameTV = itemView.findViewById(R.id.nameTV);
            statusIconIV = itemView.findViewById(R.id.statusIconIV);
            profileImageIV = itemView.findViewById(R.id.profileImageIV);
            callFAB = itemView.findViewById(R.id.callFAB);
            profileFAB = itemView.findViewById(R.id.viewProfileFAB);
        }

        public void bind(DonorStatusModel model) {
            String donorStatus = model.getDonationStatus();
            if (donorStatus.equalsIgnoreCase("pending")) {
                Glide.with(itemView.getContext()).load(R.drawable.ic_pending).into(statusIconIV);
            } else if (donorStatus.equalsIgnoreCase("cancelled") || donorStatus.equalsIgnoreCase("rejected")) {
                Glide.with(itemView.getContext()).load(R.drawable.ic_rejected).into(statusIconIV);
            } else if (donorStatus.equalsIgnoreCase("donated")) {
                Glide.with(itemView.getContext()).load(R.drawable.ic_donated).into(statusIconIV);
            }
            statusTV.setText(donorStatus);
            nameTV.setText(model.getDonorUserModel().getFullName());
            Glide.with(itemView.getContext()).load(model.getDonorUserModel().getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profileImageIV);

            callFAB.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (ActivityCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            activity.requestPermissions(new String []{Manifest.permission.CALL_PHONE}, 1);
                        }
                        return;
                    }
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:" + model.getDonorUserModel().getNumber()));
                    activity.startActivity(callIntent);
                }
            });

            profileFAB.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showProfileDialog(model.getDonorUserModel());
                }
            });
        }

        private void showProfileDialog(UserModel model) {
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            LayoutInflater inflater = activity.getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.dialog_profile, null);
            builder.setView(dialogView);

            bindDialogControls(dialogView);
            bindDialogListeners();
            showDialogData(model);


            profileDialog = builder.create();
            profileDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            profileDialog.setCanceledOnTouchOutside(true);
            profileDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            profileDialog.show();
        }

        private void bindDialogControls(View dialogView) {
            profile_profileImageIV = dialogView.findViewById(R.id.profileImageIV);
            dialogView.findViewById(R.id.profileFAB).setVisibility(View.GONE);
            profile_nameTV = dialogView.findViewById(R.id.nameTV);
            profile_emailTV = dialogView.findViewById(R.id.emailTV);
            profile_numberTV = dialogView.findViewById(R.id.numberTV);
            profile_addressTV = dialogView.findViewById(R.id.addressTV);
            profile_bloodTypeTV = dialogView.findViewById(R.id.bloodTypeTV);
            profile_dateOfBirthTV = dialogView.findViewById(R.id.dateOfBirthTV);
            profile_lastDonationDateTV = dialogView.findViewById(R.id.lastDonationDateTV);
            profile_closeIB = dialogView.findViewById(R.id.dialog_closeIB);
        }

        private void bindDialogListeners() {
            profile_closeIB.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    profileDialog.dismiss();
                }
            });
        }

        private void showDialogData(UserModel model) {
            profile_nameTV.setText(model.getFullName());
            profile_emailTV.setText(model.getEmail());
            profile_numberTV.setText(model.getNumber());
            profile_addressTV.setText(model.getAddress());
            profile_bloodTypeTV.setText(model.getBloodType());
            profile_dateOfBirthTV.setText(model.getDateOfBirth());
            profile_lastDonationDateTV.setText(model.getLastDonationDate().equals("") ? "-" : model.getLastDonationDate());
            Glide.with(activity).load(model.getProfileImageURL()).placeholder(R.drawable.ic_person_add).into(profile_profileImageIV);
        }
    }
}
