package com.nihongohomebase.engine_android.monetization_engine_android;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.nihongohomebase.engine_android.R;

import java.util.Optional;

public class NotificationWorkerAndroid extends Worker {
    // TODO FIXME!! pass along params
    static final String CHANNEL_ID_DEFAULT = "JavipackJoseride_Default";
    private static final String CHANNEL_NAME_DEFAULT = "General Notifications";
    private static final int NOTIFICATION_ID_DEFAULT = 1001; // Fixed ID; 'tag' differentiates them

    public NotificationWorkerAndroid(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    public static Optional<Class<?>> getMainActivityClass(Context context) {
        Intent launchIntent = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());

        if (launchIntent == null || launchIntent.getComponent() == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(Class.forName(launchIntent.getComponent().getClassName()));
        } catch (ClassNotFoundException e) {
            return Optional.empty();
        }
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d("WORKER", "doing Work");
        String title = getInputData().getString("title");
        String message = getInputData().getString("message");
        String tag = getInputData().getString("tag");
        Context context = getApplicationContext();

        // TODO: move to monetization Engine (constructor)
        // 1. Create the NotificationChannel (required for Android 8.0 / API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID_DEFAULT,
                    CHANNEL_NAME_DEFAULT,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        var mainActivity = NotificationWorkerAndroid.getMainActivityClass(context);
        if (mainActivity.isEmpty()) {
            return Result.failure();
        }
        // 2. Define the tap action (opens MainActivity when tapped)
        Intent intent = new Intent(context, mainActivity.get());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        // 3. Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_DEFAULT)
                .setSmallIcon(R.drawable.ic_notification) // Ensure this icon exists in res/drawable
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true); // Dismisses notification when tapped

        // TODO: launch notification check at app initialisation in monetization constructor (other method similar to `ActivityCompat.checkSelfPermission`)
        // 4. Check Android 13+ (API 33) runtime permission before displaying
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                // Permission is not granted; handle permission request in your Activity
                return Result.failure();
            }
        }

        // 5. Display the notification using the tag
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(tag, NOTIFICATION_ID_DEFAULT, builder.build());

        return Result.success();
    }
}
