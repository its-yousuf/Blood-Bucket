package com.example.bloodbucket.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbucket.R;

import java.util.List;

public class QuestionnaireRVAdapter extends RecyclerView.Adapter<QuestionnaireRVAdapter.ItemQuestionnaire> {

    private Activity activity;
    private List<String> questionnaireList;

    public QuestionnaireRVAdapter(Activity activity, List<String> questionnaireList) {
        this.activity = activity;
        this.questionnaireList = questionnaireList;
    }

    @NonNull
    @Override
    public ItemQuestionnaire onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ItemQuestionnaire(LayoutInflater.from(activity).inflate(R.layout.item_questionnaire, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ItemQuestionnaire holder, int position) {
        holder.bindView(questionnaireList.get(position));
    }

    @Override
    public int getItemCount() {
        return questionnaireList.size();
    }

    public class ItemQuestionnaire extends RecyclerView.ViewHolder {

        private TextView questionTV;
        private RadioGroup optionRG;

        public ItemQuestionnaire(@NonNull View itemView) {
            super(itemView);
            questionTV = itemView.findViewById(R.id.questionTV);
            optionRG = itemView.findViewById(R.id.optionRG);
        }

        private void bindView(String question) {
            questionTV.setText(question);
        }
    }
}
