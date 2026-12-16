package com.aurafit.bmicalculator.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aurafit.bmicalculator.R;
import com.aurafit.bmicalculator.model.WorkoutLog;

import java.util.List;
import java.util.Locale;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.Holder> {

    public interface OnDeleteListener {
        void onDelete(WorkoutLog log);
    }

    private List<WorkoutLog> logs;
    private final OnDeleteListener listener;

    public WorkoutAdapter(List<WorkoutLog> logs, OnDeleteListener listener) {
        this.logs = logs;
        this.listener = listener;
    }

    public void update(List<WorkoutLog> logs) {
        this.logs = logs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        WorkoutLog log = logs.get(position);
        holder.title.setText(log.getTitle());
        String notes = log.getNotes() == null || log.getNotes().isEmpty() ? "" : " · " + log.getNotes();
        holder.meta.setText(String.format(Locale.US, "%s · %d min · %s · %d kcal%s",
                log.getDate(), log.getMinutes(), log.getIntensity(), log.getCalories(), notes));
        holder.delete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(log);
        });
    }

    @Override
    public int getItemCount() {
        return logs == null ? 0 : logs.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView title, meta, delete;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvWorkoutTitle);
            meta = itemView.findViewById(R.id.tvWorkoutMeta);
            delete = itemView.findViewById(R.id.btnDeleteWorkout);
        }
    }
}
