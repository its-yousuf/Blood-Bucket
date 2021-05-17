package com.example.bloodbucket.adapters;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.activities.HistoryDonorRequestDetailActivity;
import com.example.bloodbucket.models.DonateBloodRequestModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import static com.example.bloodbucket.classes.UtilityClass.calculateDateTime;

public class HistoryDonorRVAdapter extends RecyclerView.Adapter<HistoryDonorRVAdapter.Item_Donor_History> {

    private List<DonateBloodRequestModel> donateBloodRequestModelList;

    public HistoryDonorRVAdapter(List<DonateBloodRequestModel> donateBloodRequestModelList) {
        this.donateBloodRequestModelList = donateBloodRequestModelList;
    }

    @NonNull
    @Override
    public Item_Donor_History onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Item_Donor_History(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donor_history, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Item_Donor_History holder, int position) {
        if (donateBloodRequestModelList.get(position) != null) {
            holder.bind(donateBloodRequestModelList.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return donateBloodRequestModelList.size();
    }

    public class Item_Donor_History extends RecyclerView.ViewHolder {

        private TextView nameTV, bloodTypeTV, timeTV, timeTypeTV, addressTV;
        private LinearLayout addressLL;
        private RelativeLayout timeTypeRL;
        private FloatingActionButton detailsFAB;

        public Item_Donor_History(@NonNull View itemView) {
            super(itemView);
            nameTV = itemView.findViewById(R.id.nameTV);
            bloodTypeTV = itemView.findViewById(R.id.bloodTypeTV);
            timeTV = itemView.findViewById(R.id.timeTV);
            timeTypeTV = itemView.findViewById(R.id.timeTypeTV);
            addressTV = itemView.findViewById(R.id.addressTV);
            detailsFAB = itemView.findViewById(R.id.detailsFAB);
            timeTypeRL = itemView.findViewById(R.id.timeTypeRL);
            addressLL = itemView.findViewById(R.id.addressLL);
        }

        public void bind(DonateBloodRequestModel model) {
            nameTV.setText(model.name);
            bloodTypeTV.setText(model.bloodType);
            timeTV.setText(calculateDateTime(model.requestDateTime));

            if (model.bloodBankLocationModel == null) {
                addressLL.setVisibility(View.GONE);
            } else if (model.bloodBankLocationModel != null) {
                addressTV.setText(model.bloodBankLocationModel.getAddress());
            }

            if (model.time == null) {
                timeTypeRL.setVisibility(View.GONE);
            } else if (model.time != null) {
                timeTypeTV.setText(model.time);
            }

            detailsFAB.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(itemView.getContext(), HistoryDonorRequestDetailActivity.class);
                    intent.putExtra("donateBloodRequestModel", model);
                    itemView.getContext().startActivity(intent);
                    ((Activity)itemView.getContext()).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                }
            });
        }
    }
}
