package co.mesquitalabs.accel_donut.services

import android.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.RemoteException
import androidx.core.app.NotificationCompat
import co.mesquitalabs.accel_donut.IAccel
import java.util.Locale

class AccelService : Service() {
    companion object {
        const val ACTION_READ_ACCEL = "co.mesquitalabs.accel_donut.ACCEL_UPDATE"
    }
    private var mAccelService: IAccel? = null
    private var isRunning = false
    private val CHANNEL_ID = "AccelServiceChannel"
    private val NOTIFICATION_ID = 1
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification("Iniciando leitura...")
        startForeground(NOTIFICATION_ID, notification)
        if (!isRunning) {
            isRunning = true
            conectarAoDaemon()
        }
        return START_STICKY
    }
    private fun conectarAoDaemon() {
        Thread {
            try {
                val serviceManagerClass = Class.forName("android.os.ServiceManager")
                val getServiceMethod = serviceManagerClass.getMethod("getService", String::class.java)
                val binder = getServiceMethod.invoke(null, "accel_donut") as IBinder?
                if (binder != null) {
                    mAccelService = IAccel.Stub.asInterface(binder)
                    lerAccelContinuamente()
                }
                else {
                    updateNotification("Erro ao conectar ao Daemon NDK: Serviço 'acell_donut' não encontrado")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                updateNotification("Erro ao conectar ao Daemon NDK: ${e.message}")
            }
        }.start()
    }
    private fun lerAccelContinuamente() {
        while (isRunning && mAccelService != null) {
            try {
                val accelX = mAccelService?.getAccelX() ?: 0f
                val accelY = mAccelService?.getAccelY() ?: 0f
                val accelZ = mAccelService?.getAccelZ() ?: 0f
                updateNotification(String.format(Locale.getDefault(), "X: %.2f, Y: %.2f, Z: %.2f", accelX, accelY, accelZ))
                val intent = Intent(ACTION_READ_ACCEL)
                intent.setPackage(packageName)
                intent.putExtra("accelX", accelX)
                intent.putExtra("accelY", accelY)
                intent.putExtra("accelZ", accelZ)
                sendBroadcast(intent)
                Thread.sleep(1000)
            } catch (e: RemoteException) {
                e.printStackTrace()
                break
            } catch (e: InterruptedException) {
                e.printStackTrace()
                break
            }
        }
    }
    private fun createNotification(content: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Accel Service")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
    private fun updateNotification(content: String) {
        val notification = createNotification(content)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager?.notify(NOTIFICATION_ID, notification)
    }
    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            CHANNEL_ID,
            "Accel Service Channel",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(serviceChannel)
    }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        isRunning = false
        super.onDestroy()
    }
}
