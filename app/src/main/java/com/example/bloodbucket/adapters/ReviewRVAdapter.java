package com.example.bloodbucket.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbucket.R;
import com.example.bloodbucket.models.ReviewModel;

import java.util.List;

public class ReviewRVAdapter extends RecyclerView.Adapter<ReviewRVAdapter.ItemReview> {

    List<ReviewModel> reviewModelList;

    public ReviewRVAdapter(List<ReviewModel> reviewModelList) {
        this.reviewModelList = reviewModelList;
    }

    @NonNull
    @Override
    public ItemReview onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ItemReview(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ItemReview holder, int position) {
        if (reviewModelList.get(position) != null) {
            holder.bind(reviewModelList.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return reviewModelList.size();
    }

    public class ItemReview extends RecyclerView.ViewHolder {

        private TextView questionTV, answerTV;

        public ItemReview(@NonNull View itemView) {
            super(itemView);
            questionTV = itemView.findViewById(R.id.questionTV);
            answerTV = itemView.findViewById(R.id.answerTV);
        }

        private void bind(ReviewModel model) {
            questionTV.setText(model.getQuestion());
            answerTV.setText("‣ " + model.getAnswer());
        }
    }
}
