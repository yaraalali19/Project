package com.example.project;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class EditTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private EditText etTitle;
    private EditText etCourseCode;
    private EditText etDueDate;
    private Spinner  spinnerPriority;
    private EditText etNotes;
    private Button   btnPickDate;
    private Button   btnUpdate;

    private DatabaseHelper dbHelper;
    private long taskId = -1;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.edit_task_title);
        }

        dbHelper        = new DatabaseHelper(this);
        taskId          = getIntent().getLongExtra(EXTRA_TASK_ID, -1);

        etTitle         = findViewById(R.id.et_edit_title);
        etCourseCode    = findViewById(R.id.et_edit_course_code);
        etDueDate       = findViewById(R.id.et_edit_due_date);
        spinnerPriority = findViewById(R.id.spinner_edit_priority);
        etNotes         = findViewById(R.id.et_edit_notes);
        btnPickDate     = findViewById(R.id.btn_edit_pick_date);
        btnUpdate       = findViewById(R.id.btn_update_task);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(
                this, R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        btnPickDate.setOnClickListener(v -> showDatePicker());
        etDueDate.setOnClickListener(v -> showDatePicker());

        btnUpdate.setOnClickListener(v -> updateTask());

        loadTaskData();
    }

    private void loadTaskData() {
        if (taskId <= 0) {
            Toast.makeText(this, "Invalid task ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Task task = dbHelper.getTaskById(taskId);
        if (task == null) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etTitle.setText(task.getTitle());
        etCourseCode.setText(task.getCourseCode());
        etDueDate.setText(task.getDueDate());
        selectedDate = task.getDueDate() != null ? task.getDueDate() : "";
        etNotes.setText(task.getNotes());

        String priority = task.getPriority();
        if (priority != null) {
            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerPriority.getAdapter();
            int pos = adapter.getPosition(priority);
            if (pos >= 0) {
                spinnerPriority.setSelection(pos);
            }
        }
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        int year  = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day   = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (DatePicker view, int y, int m, int d) -> {
                    selectedDate = String.format("%04d-%02d-%02d", y, m + 1, d);
                    etDueDate.setText(selectedDate);
                },
                year, month, day);
        dialog.show();
    }

    private void updateTask() {
        String title      = etTitle.getText().toString().trim();
        String courseCode = etCourseCode.getText().toString().trim();
        String dueDate    = etDueDate.getText().toString().trim();
        String priority   = spinnerPriority.getSelectedItem() != null ? spinnerPriority.getSelectedItem().toString() : "Medium";
        String notes      = etNotes.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Task title is required");
            etTitle.requestFocus();
            Toast.makeText(this, "⚠ Please enter a task title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(courseCode)) {
            etCourseCode.setError("Course code is required");
            etCourseCode.requestFocus();
            Toast.makeText(this, "⚠ Please enter a course code", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(dueDate)) {
            Toast.makeText(this, "⚠ Please select a due date", Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = new Task(taskId, title, courseCode, dueDate, priority, notes);
        int rows = dbHelper.updateTask(task);

        if (rows > 0) {
            Toast.makeText(this, "✓ Task updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "✗ Failed to update task.", Toast.LENGTH_SHORT).show();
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
