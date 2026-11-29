package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class TaskListActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TaskAdapter    adapter;
    private List<Task>     allTasks;

    private EditText   etSearch;
    private TextView   tvResultCount;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("All Tasks");
        }

        dbHelper     = new DatabaseHelper(this);
        etSearch     = findViewById(R.id.et_search);
        tvResultCount= findViewById(R.id.tv_result_count);
        recyclerView = findViewById(R.id.recycler_tasks);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        allTasks = new java.util.ArrayList<>();
        adapter  = new TaskAdapter(this, allTasks);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fab_add_task);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim(), false);
            }
        });

        // Show summary Toast only when the user presses the keyboard Search action
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(etSearch.getText().toString().trim(), true);
                return true;
            }
            return false;
        });

        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        allTasks = dbHelper.getAllTasks();
        String q = etSearch.getText().toString().trim();
        if (q.isEmpty()) {
            loadTasks();
        } else {
            performSearch(q, false);
        }
    }

    private void loadTasks() {
        allTasks = dbHelper.getAllTasks();
        if (adapter != null) {
            adapter.updateList(allTasks);
        }
        updateResultCount(allTasks != null ? allTasks.size() : 0);
    }

    private void performSearch(String query, boolean showToast) {
        if (adapter == null) return;
        List<Task> results;
        if (query.isEmpty()) {
            results = (allTasks != null) ? allTasks : dbHelper.getAllTasks();
        } else {
            results = dbHelper.searchTasks(query);
            if (showToast) {
                Toast.makeText(this,
                        results.size() + " result(s) found for \"" + query + "\"",
                        Toast.LENGTH_SHORT).show();
            }
        }
        adapter.updateList(results);
        updateResultCount(results != null ? results.size() : 0);
    }

    private void updateResultCount(int count) {
        tvResultCount.setText(count + " task(s)");
        tvResultCount.setVisibility(View.VISIBLE);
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
