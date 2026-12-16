package com.aurafit.bmicalculator.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aurafit.bmicalculator.R;
import com.aurafit.bmicalculator.model.BmiRecord;

import java.util.List;
import java.util.Locale;

public class BmiAdapter extends RecyclerView.Adapter<BmiAdapter.BmiViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(BmiRecord record);
    }

    private List<BmiRecord> recordList;
    private final OnItemClickListener listener;

    public BmiAdapter(List<BmiRecord> recordList, OnItemClickListener listener) {
        this.recordList = recordList;
        this.listener = listener;
    }

    public void updateList(List<BmiRecord> newList) {
        this.recordList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BmiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bmi_record, parent, false);
        return new BmiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BmiViewHolder holder, int position) {
        BmiRecord record = recordList.get(position);
        holder.bind(record, listener);
    }

    @Override
    public int getItemCount() {
        return recordList != null ? recordList.size() : 0;
    }

    static class BmiViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvDetails, tvBmiScore, tvCategory;

        public BmiViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
            tvBmiScore = itemView.findViewById(R.id.tvItemBmiScore);
            tvCategory = itemView.findViewById(R.id.tvItemCategory);
        }

        public void bind(BmiRecord record, OnItemClickListener listener) {
            tvName.setText(record.getName() != null && !record.getName().isEmpty() ? record.getName() : "BMI Check");
            tvDate.setText(record.getDate());
            tvDetails.setText(String.format(Locale.US, "H: %.0f cm | W: %.1f kg | %s (%d yrs)",
                    record.getHeight(), record.getWeight(), record.getGender(), record.getAge()));
            tvBmiScore.setText(String.format(Locale.US, "%.1f", record.getBmi()));
            tvCategory.setText(record.getCategory());

            int colorRes = R.color.bmi_normal;
            if ("Underweight".equalsIgnoreCase(record.getCategory())) {
                colorRes = R.color.bmi_underweight;
            } else if ("Overweight".equalsIgnoreCase(record.getCategory())) {
                colorRes = R.color.bmi_overweight;
            } else if ("Obese".equalsIgnoreCase(record.getCategory())) {
                colorRes = R.color.bmi_obese;
            }
            tvCategory.setTextColor(ContextCompat.getColor(itemView.getContext(), colorRes));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(record);
                }
            });
        }
    }
}
