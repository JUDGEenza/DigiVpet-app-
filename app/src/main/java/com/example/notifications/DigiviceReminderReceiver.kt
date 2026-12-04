package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.DigiDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DigiviceReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != DigiviceNotificationManager.ACTION_CARE_CHECKIN) return
        val notificationManager = DigiviceNotificationManager(context)
        if (!notificationManager.canPostNotifications()) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = DigiDatabase.getInstance(context).digiDao()
                val partner = dao.getMostRecentPartnerOnce()
                val title = if (partner != null) {
                    "${partner.nickname} is calling on your Digivice!"
                } else {
                    "Digivice Care Check-In"
                }
                val body = when {
                    partner == null -> "Open DigiVPet to feed, train, and battle with your Digimon partner."
                    partner.sick -> "${partner.nickname} feels sick and needs a vaccine right away!"
                    partner.poopCount > 0 -> "${partner.nickname}'s screen needs flushing (${partner.poopCount} mess)."
                    partner.hunger <= 30 -> "${partner.nickname} is getting hungry (${partner.hunger}% Hunger). Time for Digi-Meat!"
                    else -> "${partner.nickname} (Lv.${partner.level}) is ready for training and a Link Battle!"
                }
                notificationManager.notifyIfEligible(
                    type = DigiviceAlertType.CARE_CHECKIN,
                    title = title,
                    body = body,
                    cooldownMs = 60L * 60L * 1000L
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
