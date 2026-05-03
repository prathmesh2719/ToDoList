package com.example.todolist;


import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private final OnTaskDeleteListener onDeleteClicked;

    // Delete साठी इंटरफेस (Kotlin च्या lambda ऐवजी)
    public interface OnTaskDeleteListener {
        void onTaskDelete(Task task);
    }

    public TaskAdapter(List<Task> taskList, OnTaskDeleteListener onDeleteClicked) {
        this.taskList = taskList;
        this.onDeleteClicked = onDeleteClicked;
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView title, time, categoryTag;
        MaterialCardView card;

        public TaskViewHolder(@NonNull View view) {
            super(view);
            title = view.findViewById(R.id.tvTaskTitle);
            time = view.findViewById(R.id.tvTaskTime);
            card = view.findViewById(R.id.taskCard);
            categoryTag = view.findViewById(R.id.tvCategoryTag);
        }
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.title.setText(task.getTitle());

        // Default: Text white
        holder.title.setTextColor(Color.WHITE);
        holder.time.setTextColor(Color.parseColor("#A0A0A0"));

        SimpleDateFormat formatter = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
        holder.time.setText(formatter.format(new Date(task.getTimestamp())));

        // --- COLOR & STATUS LOGIC ---

        if (task.getIsCompleted() == 1) {
            // 1. DONE TASK: Navy Blue + Green Border + Fade
            holder.card.setCardBackgroundColor(Color.parseColor("#1C2442"));
            holder.card.setStrokeColor(Color.GREEN);
            holder.card.setStrokeWidth(5);
            holder.title.setPaintFlags(holder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(0.5f);
        }
        else if (task.getIsRecurring() == 1) {
            // 2. RECURRING TASK: Red Background
            holder.card.setCardBackgroundColor(Color.parseColor("#F63636"));
            holder.card.setStrokeColor(Color.TRANSPARENT);
            holder.card.setStrokeWidth(0);
            holder.title.setPaintFlags(holder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.itemView.setAlpha(1.0f);
        }
        else {
            // 3. NORMAL TASK: Priority Border
            holder.card.setCardBackgroundColor(Color.parseColor("#1C2442"));
            holder.title.setPaintFlags(holder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.itemView.setAlpha(1.0f);
            holder.card.setStrokeWidth(5);

            int colorRes;
            switch (task.getPriority()) {
                case 1: colorRes = R.color.neon_red; break;
                case 2: colorRes = R.color.neon_yellow; break;
                default: colorRes = R.color.neon_cyan; break;
            }
            holder.card.setStrokeColor(ContextCompat.getColor(holder.itemView.getContext(), colorRes));
        }

        // --- CATEGORY TAG LOGIC ---
        holder.categoryTag.setText(task.getCategory());
        holder.categoryTag.setTextColor(Color.WHITE);

        String tagColorStr;
        String category = task.getCategory();
        if (category.contains("Work")) tagColorStr = "#3B82F6";
        else if (category.contains("Personal")) tagColorStr = "#10B981";
        else if (category.contains("Shopping")) tagColorStr = "#F59E0B";
        else if (category.contains("Health")) tagColorStr = "#EF4444";
        else if (category.contains("Study")) tagColorStr = "#8B5CF6";
        else tagColorStr = "#64748B";

        holder.categoryTag.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(tagColorStr)));

        holder.itemView.setOnLongClickListener(v -> {
            onDeleteClicked.onTaskDelete(task);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void removeTask(int position) {
        List<Task> mutableList = new ArrayList<>(taskList);
        mutableList.remove(position);
        taskList = mutableList;
        notifyItemRemoved(position);
    }

    public Task getTaskAt(int position) {
        return taskList.get(position);
    }

    public void updateData(List<Task> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }
}
