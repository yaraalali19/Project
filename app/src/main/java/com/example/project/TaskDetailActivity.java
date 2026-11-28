package com.example.project;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class TaskDetailActivity extends AppCompatActivity
        implements DeleteConfirmDialogFragment.OnDeleteConfirmedListener {

    public static final String EXTRA_TASK_ID    = "task_id";
    public static final String EXTRA_TASK_TITLE = "task_title";

    private static final String COLOR_HIGH   = "#EF5350";
    private static final String COLOR_MEDIUM = "#FFA726";
    private static final String COLOR_LOW    = "#66BB6A";

    private DatabaseHelper dbHelper;
    private long           taskId;

    // Detail TextViews (inside TableLayout rows)
    private TextView tvDetailTitle;
    private TextView tvDetailCourse;
    private TextView tvDetailDueDate;
    private TextView tvDetailPriority;
    private TextView tvDetailNotes;
    private MaterialButton btnEdit;
    private MaterialButton btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        // Retrieve extras from Intent
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            taskId = extras.getLong(EXTRA_TASK_ID, -1);
            String taskTitle = extras.getString(EXTRA_TASK_TITLE, "Task Detail");
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(taskTitle);
            }
        }

        // Bind views
        tvDetailTitle    = findViewById(R.id.tv_detail_title);
        tvDetailCourse   = findViewById(R.id.tv_detail_course);
        tvDetailDueDate  = findViewById(R.id.tv_detail_due_date);
        tvDetailPriority = findViewById(R.id.tv_detail_priority);
        tvDetailNotes    = findViewById(R.id.tv_detail_notes);
        btnEdit          = findViewById(R.id.btn_edit_task);
        btnDelete        = findViewById(R.id.btn_delete_task);

        // Load task from database
        loadTask();

        // Edit button opens EditTaskActivity
        btnEdit.setOnClickListener(v -> {
            if (taskId > 0) {
                Intent editIntent = new Intent(this, EditTaskActivity.class);
                editIntent.putExtra(EXTRA_TASK_ID, taskId);
                startActivity(editIntent);
            }
        });

        // Delete button opens confirmation dialog
        btnDelete.setOnClickListener(v -> {
            if (taskId > 0) {
                DeleteConfirmDialogFragment dialog =
                        DeleteConfirmDialogFragment.newInstance(taskId);
                dialog.show(getSupportFragmentManager(), "delete_confirm");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTask();
    }

    private void loadTask() {
        if (taskId < 0) return;

        Task task = dbHelper.getTaskById(taskId);
        if (task == null) {
            Toast.makeText(this, "Task not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailTitle.setText(task.getTitle());
        tvDetailCourse.setText(task.getCourseCode() != null ? task.getCourseCode() : "—");
        tvDetailDueDate.setText(task.getDueDate() != null ? task.getDueDate() : "—");

        String priority = task.getPriority() != null ? task.getPriority() : "Medium";
        tvDetailPriority.setText(priority);

        // Colour-code priority text
        int colour;
        switch (priority) {
            case "High":   colour = Color.parseColor(COLOR_HIGH);   break;
            case "Low":    colour = Color.parseColor(COLOR_LOW);    break;
            default:       colour = Color.parseColor(COLOR_MEDIUM); break;
        }
        tvDetailPriority.setTextColor(colour);

        String notes = task.getNotes();
        tvDetailNotes.setText((notes != null && !notes.isEmpty()) ? notes : "No additional notes.");
    }

    // ------------------------------------------------------------------ //
    //  DeleteConfirmDialogFragment.OnDeleteConfirmedListener
    // ------------------------------------------------------------------ //

    @Override
    public void onDeleteConfirmed(long id) {
        int deleted = dbHelper.deleteTask(id);
        if (deleted > 0) {
            Toast.makeText(this, "✓ Task deleted successfully.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "✗ Could not delete task.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}
