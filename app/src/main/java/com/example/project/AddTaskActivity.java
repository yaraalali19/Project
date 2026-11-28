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

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitle;
    private EditText etCourseCode;
    private EditText etDueDate;
    private Spinner  spinnerPriority;
    private EditText etNotes;
    private Button btnPickDate;
    private Button btnSave;

    private DatabaseHelper dbHelper;
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add New Task");
        }

        dbHelper = new DatabaseHelper(this);

        etTitle = findViewById(R.id.et_title);
        etCourseCode = findViewById(R.id.et_course_code);
        etDueDate = findViewById(R.id.et_due_date);
        spinnerPriority = findViewById(R.id.spinner_priority);
        etNotes = findViewById(R.id.et_notes);
        btnPickDate = findViewById(R.id.btn_pick_date);
        btnSave = findViewById(R.id.btn_save_task);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(
                this, R.array.priority_options, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        btnPickDate.setOnClickListener(v -> showDatePicker());
        etDueDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveTask());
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
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void saveTask() {
        String title      = etTitle.getText().toString().trim();
        String courseCode = etCourseCode.getText().toString().trim();
        String dueDate    = etDueDate.getText().toString().trim();
        String priority   = spinnerPriority.getSelectedItem().toString();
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

        // Build task and insert
        Task task = new Task();
        task.setTitle(title);
        task.setCourseCode(courseCode);
        task.setDueDate(dueDate);
        task.setPriority(priority);
        task.setNotes(notes);

        long rowId = dbHelper.insertTask(task);

        if (rowId > 0) {
            Toast.makeText(this,
                    "Task \"" + title + "\" saved successfully!", Toast.LENGTH_SHORT).show();
            finish();   // return to previous screen
        } else {
            Toast.makeText(this,
                    "Failed to save task. Please try again.", Toast.LENGTH_SHORT).show();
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
