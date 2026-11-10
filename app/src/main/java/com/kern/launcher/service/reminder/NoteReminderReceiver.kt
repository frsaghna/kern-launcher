package com.kern.launcher.service.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.kern.launcher.MainActivity
import com.kern.launcher.R

class NoteReminderReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_NOTE_REMINDER = "com.kern.launcher.action.NOTE_REMINDER"
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_NOTE_CONTENT = "extra_note_content"
        const val CHANNEL_ID = "kern_note_reminders"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null || intent.action != ACTION_NOTE_REMINDER) return

        val noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1L)
        val noteContent = intent.getStringExtra(EXTRA_NOTE_CONTENT) ?: "Note reminder"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Note Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for notes taken in Kern Launcher"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Tap notification to open Kern Launcher Notes
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_notes", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            noteId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notifId = if (noteId > 0) noteId.toInt() else (System.currentTimeMillis() and 0x7FFFFFFF).toInt()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("Note Reminder")
            .setContentText(noteContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(noteContent))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            notificationManager.notify(notifId, notification)
        } catch (e: SecurityException) {
            // In case notification permission was revoked
        }
    }
}
