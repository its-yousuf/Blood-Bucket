package com.example.bloodbucket.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.activities.RequestDetailActivity;
import com.example.bloodbucket.models.RequestModel;
import com.example.bloodbucket.models.ReceiveBloodRequestModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@SuppressLint("LongLogTag")
public class ReceiverHistoryRVAdapter extends RecyclerView.Adapter<ReceiverHistoryRVAdapter.Item_Receiver_History> {

    public static final String TAG = "ReceiverHistoryRVAdapter";
    private List<RequestModel> requestModelList;

    public ReceiverHistoryRVAdapter(List<RequestModel> requestModelList) {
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
            holder.bind(requestModelList.get(position).getReceiveBloodRequestModel());
        }
    }

    @Override
    public int getItemCount() {
        return requestModelList.size();
    }

    public class Item_Receiver_History extends RecyclerView.ViewHolder {

        private TextView nameTV, bloodTypeTV, timeTV, timeTypeTV, quantityTV, addressTV, descriptionTV;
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

        public void bind(ReceiveBloodRequestModel model) {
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
                    Intent intent = new Intent(itemView.getContext(), RequestDetailActivity.class);
                    intent.putExtra("receiveBloodRequestModel", model);
                    itemView.getContext().startActivity(intent);
                    ((Activity)itemView.getContext()).overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_left);
                }
            });
        }

        private String calculateDateTime(String date) {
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
}

