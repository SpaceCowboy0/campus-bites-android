package com.campusbites.app.notify;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.campusbites.app.data.DatabaseHelper;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Data data = getInputData();
        long orderId = data.getLong(NotificationHelper.KEY_ORDER_ID, -1);
        if (orderId > 0) {
            DatabaseHelper.getInstance(getApplicationContext()).updateOrderStatus(orderId, "Ready");
        }
        NotificationHelper.show(getApplicationContext(),
                data.getString(NotificationHelper.KEY_CHANNEL),
                data.getInt(NotificationHelper.KEY_ID, 0),
                data.getString(NotificationHelper.KEY_TITLE),
                data.getString(NotificationHelper.KEY_TEXT));
        return Result.success();
    }
}
