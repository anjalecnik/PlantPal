package si.um.feri.plantpalapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import si.um.feri.plantpalapp.MainActivity
import si.um.feri.plantpalapp.R
import si.um.feri.plantpalapp.data.PlantDatabase
import java.util.concurrent.TimeUnit

class WateringWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val dao = PlantDatabase.getDatabase(context).plantDao()
        val plants = dao.getAllPlantsList()

        val plantsNeedingWater = plants.filter { plant ->
            val daysSince = TimeUnit.MILLISECONDS.toDays(
                System.currentTimeMillis() - plant.lastWateredDate
            ).toInt()
            daysSince >= plant.wateringFrequencyDays
        }

        if (plantsNeedingWater.isNotEmpty()) {
            sendNotification(plantsNeedingWater.size, plantsNeedingWater.map { it.name })
        }

        return Result.success()
    }

    private fun sendNotification(count: Int, plantNames: List<String>) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(si.um.feri.plantpalapp.R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(si.um.feri.plantpalapp.R.string.notification_channel_desc)
        }
        notificationManager.createNotificationChannel(channel)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (count == 1)
            context.getString(si.um.feri.plantpalapp.R.string.notification_single_title, plantNames.first())
        else
            context.getString(si.um.feri.plantpalapp.R.string.notification_multi_title, count)

        val body = plantNames.take(3).joinToString(", ") +
                if (plantNames.size > 3) " (+${plantNames.size - 3})" else ""

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "watering_reminders"
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "WateringReminderWork"
    }
}
