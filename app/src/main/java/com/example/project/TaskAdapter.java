package com.example.project;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * TaskAdapter – binds Task data to RecyclerView item views using TaskViewHolder.
 * Fulfills the project requirement for RecyclerView, Adapter, and ViewHolder.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final Context context;
    private final List<Task> taskList;

    public TaskAdapter(Context context, List<Task> taskList) {
        this.context = context;
        this.taskList = (taskList != null) ? new ArrayList<>(taskList) : new ArrayList<>();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvCourse.setText(task.getCourseCode() != null ? task.getCourseCode() : "—");
        holder.tvDueDate.setText(task.getDueDate() != null ? "Due: " + task.getDueDate() : "No due date");

        String priority = task.getPriority() != null ? task.getPriority() : "Medium";
        holder.tvPriority.setText(priority);

        int color;
        if ("High".equalsIgnoreCase(priority)) {
            color = Color.parseColor("#EF5350");
        } else if ("Low".equalsIgnoreCase(priority)) {
            color = Color.parseColor("#66BB6A");
        } else {
            color = Color.parseColor("#FFA726");
        }
        holder.tvPriority.setTextColor(color);
        holder.viewPriorityBar.setBackgroundColor(color);

        // Click row to open TaskDetailActivity with task ID and title
        holder.cardItem.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && pos < taskList.size()) {
                Task currentTask = taskList.get(pos);
                Intent intent = new Intent(context, TaskDetailActivity.class);
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, currentTask.getId());
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_TITLE, currentTask.getTitle());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateList(List<Task> newTasks) {
        taskList.clear();
        if (newTasks != null) {
            taskList.addAll(newTasks);
        }
        notifyDataSetChanged();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CardView cardItem;
        View viewPriorityBar;
        TextView tvTitle;
        TextView tvCourse;
        TextView tvDueDate;
        TextView tvPriority;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardItem = itemView.findViewById(R.id.card_task_item);
            viewPriorityBar = itemView.findViewById(R.id.view_priority_bar);
            tvTitle = itemView.findViewById(R.id.tv_task_title);
            tvCourse = itemView.findViewById(R.id.tv_task_course);
            tvDueDate = itemView.findViewById(R.id.tv_task_due_date);
            tvPriority = itemView.findViewById(R.id.tv_task_priority);
        }
    }
}
