package ir.salehi.payam.sms

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import ir.salehi.payam.MainActivity
import ir.salehi.payam.R
import ir.salehi.payam.data.local.ClassifiedSmsEntity
import ir.salehi.payam.data.local.PayamYarDatabase
import ir.salehi.payam.data.model.SmsCategory
import ir.salehi.payam.data.prefs.PayamSecurityPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object SmsNotificationHelper {

    private const val LEGACY_CHANNEL_MESSAGES = "payamyar_messages"
    private const val CHANNEL_MESSAGES = "payamyar_messages_mellow_v2"
    private const val CHANNEL_SILENT = "payamyar_silent_categories"
    private const val GROUP_PREFIX = "payamyar_thread_"
    private const val SUMMARY_ID_BASE = 0x51000000
    const val EXTRA_OPEN_SENDER = "extra_open_sender"
    const val EXTRA_COPY_CODE = "extra_copy_code"
    const val EXTRA_MARK_READ_SENDER = "extra_mark_read_sender"
    const val ACTION_MARK_AS_READ = "ir.salehi.payam.sms.MARK_AS_READ"
    const val ACTION_DIRECT_REPLY = "ir.salehi.payam.sms.DIRECT_REPLY"
    const val EXTRA_REPLY_SENDER = "extra_reply_sender"
    const val KEY_REPLY_TEXT = "key_reply_text"

    private fun mellowSoundUri(context: Context): Uri {
        return Uri.parse("android.resource://${context.packageName}/${R.raw.mellow_chime}")
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        // Remove legacy default-sound channel so the mellow chime channel takes over cleanly
        runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_MESSAGES) }

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val mainChannel = NotificationChannel(
            CHANNEL_MESSAGES,
            "Messages (Mellow Chime)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Soft, calm chime for personal messages, OTPs, banking, and orders"
            setSound(mellowSoundUri(context), audioAttrs)
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 65L)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT,
            "Discounts & Promos (Silent)",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Silent delivery for coupons and promotional messages"
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
        }

        manager.createNotificationChannel(mainChannel)
        manager.createNotificationChannel(silentChannel)
    }

    fun playMellowPreview(context: Context) {
        runCatching {
            val player = MediaPlayer.create(context.applicationContext, R.raw.mellow_chime) ?: return
            player.setOnCompletionListener { it.release() }
            player.setOnErrorListener { mp, _, _ ->
                mp.release()
                true
            }
            player.start()
        }
    }

    fun cancelAllNotifications(context: Context) {
        runCatching { NotificationManagerCompat.from(context).cancelAll() }
    }

    fun cancelThreadNotifications(context: Context, senderAddress: String) {
        runCatching {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(summaryNotificationId(senderAddress))
            manager.cancel(threadNotificationId(senderAddress))
        }
    }

    fun showIncomingSmsNotification(context: Context, sms: ClassifiedSmsEntity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureChannels(context)

        val category = sms.categoryEnum
        // Never disturb the user with spam notifications
        if (category == SmsCategory.SPAM) return

        val channelId = if (category == SmsCategory.DISCOUNT) CHANNEL_SILENT else CHANNEL_MESSAGES
        val groupKey = groupKeyFor(sms.senderAddress)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_SENDER, sms.senderAddress)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            threadNotificationId(sms.senderAddress),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when (category) {
            SmsCategory.OTP -> "OTP • ${sms.serviceName ?: sms.senderName}"
            SmsCategory.BANKING -> sms.bankName ?: sms.senderName
            SmsCategory.DISCOUNT -> "Coupon • ${sms.brandName ?: sms.senderName}"
            SmsCategory.ORDER -> "Order • ${sms.courierName ?: sms.senderName}"
            else -> sms.senderName.ifBlank { sms.senderAddress }
        }

        val senderPerson = Person.Builder()
            .setName(sms.senderName.ifBlank { sms.senderAddress })
            .setKey(sms.senderAddress)
            .build()

        val hideBodyOnLockScreen = PayamSecurityPrefs(context).hideNotificationBodyOnLockScreen
        val senderOnlyTitle = sms.senderName.ifBlank { sms.senderAddress }
        val lockscreenPrivate = hideBodyOnLockScreen ||
            category == SmsCategory.OTP ||
            category == SmsCategory.BANKING ||
            category == SmsCategory.PERSONAL
        val publicPreview = if (hideBodyOnLockScreen) {
            senderOnlyTitle
        } else if (lockscreenPrivate) {
            when (category) {
                SmsCategory.OTP -> "New verification code"
                SmsCategory.BANKING -> "New bank alert"
                else -> "New message"
            }
        } else {
            sms.body
        }

        val notificationBody = if (hideBodyOnLockScreen) senderOnlyTitle else sms.body
        val messagingStyle = NotificationCompat.MessagingStyle(senderPerson)
            .setConversationTitle(senderOnlyTitle)
            .addMessage(notificationBody, sms.timestamp, senderPerson)

        val accentColor = ContextCompat.getColor(context, R.color.notification_accent)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setColor(accentColor)
            .setContentTitle(title)
            .setContentText(publicPreview)
            .setStyle(messagingStyle)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPendingIntent)
            .setGroup(groupKey)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(
                if (lockscreenPrivate) NotificationCompat.VISIBILITY_PRIVATE
                else NotificationCompat.VISIBILITY_PUBLIC
            )
            .setPriority(
                if (channelId == CHANNEL_MESSAGES) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_LOW
            )

        if (channelId == CHANNEL_MESSAGES) {
            builder.setSound(mellowSoundUri(context))
            builder.setVibrate(longArrayOf(0L, 65L))
        }

        val replyIntent = Intent(context, NotificationReplyReceiver::class.java).apply {
            action = ACTION_DIRECT_REPLY
            putExtra(EXTRA_REPLY_SENDER, sms.senderAddress)
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            threadNotificationId(sms.senderAddress) xor 0x41,
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val remoteInput = RemoteInput.Builder(KEY_REPLY_TEXT)
            .setLabel("Reply")
            .build()
        builder.addAction(
            NotificationCompat.Action.Builder(0, "Reply", replyPendingIntent)
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(true)
                .build()
        )

        val markReadIntent = Intent(context, MarkAsReadActionReceiver::class.java).apply {
            action = ACTION_MARK_AS_READ
            putExtra(EXTRA_MARK_READ_SENDER, sms.senderAddress)
        }
        val markReadPendingIntent = PendingIntent.getBroadcast(
            context,
            threadNotificationId(sms.senderAddress) xor 0x2a,
            markReadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(0, "Mark as Read", markReadPendingIntent)

        val copyableCode = sms.otpCode ?: sms.promoCode ?: sms.trackingCode
        if (!copyableCode.isNullOrBlank()) {
            val copyIntent = Intent(context, CopyCodeActionReceiver::class.java).apply {
                putExtra(EXTRA_COPY_CODE, copyableCode)
            }
            val copyPendingIntent = PendingIntent.getBroadcast(
                context,
                copyableCode.hashCode(),
                copyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val copyLabel = if (!sms.otpCode.isNullOrBlank()) "Copy OTP" else "Copy $copyableCode"
            builder.addAction(0, copyLabel, copyPendingIntent)
        }

        val summary = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setColor(accentColor)
            .setContentTitle(sms.senderName.ifBlank { sms.senderAddress })
            .setContentText(publicPreview)
            .setStyle(
                NotificationCompat.InboxStyle()
                    .setSummaryText(sms.senderName.ifBlank { sms.senderAddress })
                    .addLine(sms.body)
            )
            .setGroup(groupKey)
            .setGroupSummary(true)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(
                if (lockscreenPrivate) NotificationCompat.VISIBILITY_PRIVATE
                else NotificationCompat.VISIBILITY_PUBLIC
            )

        runCatching {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(threadNotificationId(sms.senderAddress), builder.build())
            manager.notify(summaryNotificationId(sms.senderAddress), summary.build())
        }
    }

    internal fun groupKeyFor(senderAddress: String): String {
        return GROUP_PREFIX + SmsAddressUtils.canonical(senderAddress).ifBlank { senderAddress }
    }

    internal fun threadNotificationId(senderAddress: String): Int {
        val hash = SmsAddressUtils.canonical(senderAddress).ifBlank { senderAddress }.hashCode()
        return if (hash == 0) 1 else hash
    }

    internal fun summaryNotificationId(senderAddress: String): Int {
        return SUMMARY_ID_BASE xor threadNotificationId(senderAddress)
    }
}

class CopyCodeActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val code = intent.getStringExtra(SmsNotificationHelper.EXTRA_COPY_CODE) ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("SMS Code", code))
        Toast.makeText(context, "Copied $code", Toast.LENGTH_SHORT).show()
    }
}

class MarkAsReadActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != SmsNotificationHelper.ACTION_MARK_AS_READ &&
            intent.action != null
        ) {
            return
        }
        val sender = intent.getStringExtra(SmsNotificationHelper.EXTRA_MARK_READ_SENDER) ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val db = PayamYarDatabase.getInstance(appContext)
                db.smsDao().markThreadAsRead(sender)
                db.threadDao().setMarkedUnread(sender, marked = false)
                SmsContentReader(appContext).markThreadReadInSystem(sender)
                SmsNotificationHelper.cancelThreadNotifications(appContext, sender)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
