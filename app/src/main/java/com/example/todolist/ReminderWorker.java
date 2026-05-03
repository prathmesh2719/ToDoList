package com.example.todolist;



import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Input डेटा मधून टास्कचं टायटल मिळवा
        String title = getInputData().getString("task_title");

        if (title == null) {
            title = "To-Do Reminder";
        }

        // नोटिफिकेशन पाठवण्यासाठी तुझ्या NotificationHelper चा वापर करा
        NotificationHelper notificationHelper = new NotificationHelper(getApplicationContext());
        notificationHelper.sendNotification(title);

        // काम यशस्वी झालं असं सिस्टिमला कळवा
        return Result.success();
    }
}