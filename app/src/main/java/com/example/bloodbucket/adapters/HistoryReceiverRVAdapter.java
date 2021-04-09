package com.example.bloodbucket.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.activities.HistoryReceiverRequestDetailActivity;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.example.bloodbucket.models.RequestModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import static com.example.bloodbucket.classes.UtilityClass.calculateDateTime;

@SuppressLint("LongLogTag")
public class HistoryReceiverRVAdapter extends RecyclerView.Adapter<HistoryReceiverRVAdapter.Item_Receiver_History> {

    public static final String TAG = "ReceiverHistoryRVAdapter";
    private List<RequestModel> requestModelList;

    public HistoryReceiverRVAdapter(List<RequestModel> requestModelList) {
        this.requestModelList = requestModelList;
    }

    @NonNull
    @Override
    public Item_Receiver_History onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Item_Receiver_History(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_receiver_history, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Item_Receiver_History holder, int position) {
        if (requestModelList.get(position) != null) {
            holder.bind(requestModelList.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return requestModelList.size();
    }

    public class Item_Receiver_History extends RecyclerView.ViewHolder {

        private TextView bloodTypeTV, timeTV, timeTypeTV, quantityTV, addressTV, descriptionTV;
        private FloatingActionButton detailsFAB;

        public Item_Receiver_History(@NonNull View itemView) {
            super(itemView);
            bloodTypeTV = itemView.findViewById(R.id.bloodTypeTV);
            timeTV = itemView.findViewById(R.id.timeTV);
            timeTypeTV = itemView.findViewById(R.id.timeTypeTV);
            quantityTV = itemView.findViewById(R.id.quantityTV);
            addressTV = itemView.findViewById(R.id.addressTV);
            descriptionTV = itemView.findViewById(R.id.descriptionTV);
            detailsFAB = itemView.findViewById(R.id.detailsFAB);
        }

        public void bind(RequestModel requestModel) {
            ReceiveBloodRequestModel model = requestModel.getReceiveBloodRequestModel();
            timeTypeTV.setText(model.time);
            bloodTypeTV.setText(model.bloodType);
            if (model.donorStatusModelList != null) {
                quantityTV.setText(model.donorStatusModelList.size() + "/" + model.number_of_Bottles + " bottles");
            } else {
                quantityTV.setText("0/" + model.number_of_Bottles + "  bottles");
            }
            descriptionTV.setText(model.description);
            addressTV.setText(model.bloodBankLocationModel.getAddress());
            timeTV.setText(calculateDateTime(model.requestDateTime));

            detailsFAB.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(itemView.getContext(), HistoryReceiverRequestDetailActivity.class);
                    intent.putExtra("requestModel", requestModel);
                    itemView.getContext().startActivity(intent);
                    ((Activity)itemView.getContext()).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                }
            });
        }
    }
}

