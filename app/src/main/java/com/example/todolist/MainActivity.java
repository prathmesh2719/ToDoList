package com.example.todolist;

import android.Manifest;
import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.*;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long selectedTimestamp = 0;
    private TaskAdapter adapter;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String currentFilter = "All";
    private boolean isDarkMode = true;
    private Runnable clockRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_ToDoList);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        checkNotificationPermission();
        setupHeader();
        setupRecyclerView();

        // सुरुवातीला सर्व टास्क लोड करा
        filterTasks("All");

        ChipGroup chipGroup = findViewById(R.id.chipGroup);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip selectedChip = findViewById(checkedIds.get(0));
                currentFilter = selectedChip.getText().toString();
                filterTasks(currentFilter);
            }
        });

        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void scheduleRecurringTask(String title) {
        // १. डेटा बिल्डर नीट सेट करा
        Data data = new Data.Builder()
                .putString("task_title", title)
                .build();

        // २. PeriodicWorkRequest - इथे TimeUnit चा सिंटॅक्स असा हवा
        PeriodicWorkRequest dailyWorkRequest = new PeriodicWorkRequest.Builder(
                ReminderWorker.class,
                24,
                TimeUnit.HOURS
        )
                .setInputData(data)
                .setConstraints(new Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                        .build())
                .build();

        // ३. Enqueue करताना 'this' ऐवजी 'getApplicationContext()' वापरणे अधिक सुरक्षित असते
        WorkManager.getInstance(getApplicationContext()).enqueueUniquePeriodicWork(
                "daily_task_" + title,
                ExistingPeriodicWorkPolicy.KEEP,
                dailyWorkRequest
        );
    }
    private void setupHeader() {
        TextView tvTime = findViewById(R.id.tvCurrentTime);
        TextView tvDate = findViewById(R.id.tvCurrentDate);
        TextView tvHeaderLabel = findViewById(R.id.tvHeaderLabel);
        ConstraintLayout mainLayout = findViewById(R.id.mainLayout);
        ImageView ivThemeToggle = findViewById(R.id.ivThemeToggle);

        // --- LIVE CLOCK LOGIC ---
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                Date now = Calendar.getInstance().getTime();
                tvTime.setText(new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now));
                tvDate.setText(new SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault()).format(now));
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(clockRunnable);

        ivThemeToggle.setOnClickListener(v -> {
            if (isDarkMode) {
                mainLayout.setBackgroundColor(Color.parseColor("#FBF0DC"));
                tvTime.setTextColor(Color.parseColor("#1A1A1A"));
                tvHeaderLabel.setTextColor(Color.parseColor("#980063"));
                tvDate.setTextColor(Color.parseColor("#666666"));
                ivThemeToggle.setImageResource(R.drawable.ic_sun);
                ivThemeToggle.setColorFilter(Color.parseColor("#FF8C00"));
                isDarkMode = false;
            } else {
                mainLayout.setBackgroundColor(Color.parseColor("#0A0E21"));
                tvTime.setTextColor(Color.WHITE);
                tvHeaderLabel.setTextColor(Color.WHITE);
                tvDate.setTextColor(Color.parseColor("#A0A0A0"));
                ivThemeToggle.setImageResource(R.drawable.ic_moon);
                ivThemeToggle.setColorFilter(Color.parseColor("#FFD700"));
                isDarkMode = true;
            }
        });
    }

    private void setupRecyclerView() {
        RecyclerView rvTasks = findViewById(R.id.rvTasks);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(new ArrayList<>(), this::showDeleteConfirmDialog);
        rvTasks.setAdapter(adapter);
        setupSwipeToDelete(rvTasks);
    }

    private void filterTasks(String categoryWithEmoji) {
        List<Task> filteredList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllTasks();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                Task task = new Task(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getString(3),
                        cursor.getLong(4),
                        cursor.getInt(5),
                        cursor.getInt(6)
                );
                if (categoryWithEmoji.equals("All") || categoryWithEmoji.contains(task.getCategory())) {
                    filteredList.add(task);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter.updateData(filteredList);
    }

    private void setupSwipeToDelete(RecyclerView recyclerView) {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder t) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Task task = adapter.getTaskAt(position);

                if (direction == ItemTouchHelper.RIGHT) {
                    dbHelper.updateTaskStatus(task.getId(), 1);
                    task.setCompleted(1);
                    adapter.notifyItemChanged(position);
                    Toast.makeText(MainActivity.this, "Kaam Jhalay! 🎉", Toast.LENGTH_SHORT).show();
                } else {
                    dbHelper.deleteTask(task.getId());
                    adapter.removeTask(position);
                    cancelNotification(task);
                    Toast.makeText(MainActivity.this, "Task Delete Kela! 🗑️", Toast.LENGTH_SHORT).show();
                }
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    private void showAddTaskDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_add_task);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etTitle = dialog.findViewById(R.id.etTaskTitle);
        TextView tvDate = dialog.findViewById(R.id.tvSelectedDate);
        RadioGroup rgPriority = dialog.findViewById(R.id.rgPriority);
        Spinner spinnerCategory = dialog.findViewById(R.id.spinnerCategory);
        CheckBox cbRepeat = dialog.findViewById(R.id.cbRepeatDaily);

        String[] categories = {"Work", "Personal", "Shopping", "Health", "Study", "Others"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));

        final Calendar calendar = Calendar.getInstance();
        selectedTimestamp = 0;

        dialog.findViewById(R.id.layoutDate).setOnClickListener(v -> {
            new DatePickerDialog(this, (view, y, m, d) -> {
                calendar.set(y, m, d);
                new TimePickerDialog(this, (view1, h, min) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, h);
                    calendar.set(Calendar.MINUTE, min);
                    calendar.set(Calendar.SECOND, 0);
                    tvDate.setText(new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(calendar.getTime()));
                    selectedTimestamp = calendar.getTimeInMillis();
                }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        dialog.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String category = spinnerCategory.getSelectedItem().toString();
            int priority = (rgPriority.getCheckedRadioButtonId() == R.id.rbHigh) ? 1 :
                    (rgPriority.getCheckedRadioButtonId() == R.id.rbMedium) ? 2 : 3;
            int isRecurringValue = (cbRepeat != null && cbRepeat.isChecked()) ? 1 : 0;

            if (!title.isEmpty() && selectedTimestamp > System.currentTimeMillis()) {
                long id = dbHelper.addTask(title, priority, category, selectedTimestamp, isRecurringValue);
                if (id != -1L) {
                    scheduleNotification(title, selectedTimestamp, (int) id);
                    if (isRecurringValue == 1) scheduleRecurringTask(title);
                    filterTasks(currentFilter);
                    dialog.dismiss();
                }
            } else {
                Toast.makeText(this, "Select future time & title", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
        dialog.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.90), ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void scheduleNotification(String title, long time, int id) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra("task_title", title);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager != null && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
            } else {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
            }
        } else if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        }
    }

    private void cancelNotification(Task task) {
        Intent intent = new Intent(this, NotificationReceiver.class);


        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                task.getId(), // हा ID मॅच होणं गरजेचं आहे
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent); // इथे अलार्म सिस्टिममधून डिलीट होतो
        }
    }

    private void showDeleteConfirmDialog(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Sure?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    cancelNotification(task);
                    filterTasks(currentFilter);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}