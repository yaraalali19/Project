package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class DashboardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    private TextView tvTotalTasks;
    private TextView tvHighPriority;
    private TextView tvUpcoming;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);

        tvTotalTasks   = findViewById(R.id.tv_stat_total);
        tvHighPriority = findViewById(R.id.tv_stat_high);
        tvUpcoming     = findViewById(R.id.tv_stat_upcoming);

        MaterialButton btnViewTasks = findViewById(R.id.btn_view_tasks);
        MaterialButton btnAddTask   = findViewById(R.id.btn_add_task);

        btnViewTasks.setOnClickListener(v ->
                startActivity(new Intent(this, TaskListActivity.class)));

        btnAddTask.setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStats();
    }

    private void refreshStats() {
        int total    = dbHelper.getTaskCount();
        int high     = dbHelper.getHighPriorityCount();
        int upcoming = dbHelper.getUpcomingCount();

        tvTotalTasks.setText(String.valueOf(total));
        tvHighPriority.setText(String.valueOf(high));
        tvUpcoming.setText(String.valueOf(upcoming));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}
