package com.everfold.core.liveactivity

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat

private const val ATTENTION_CAPSULE_TIMEOUT_MS = 600_000L
private const val SEGMENT_PLAN_LENGTH = 30
private const val SEGMENT_EXECUTE_LENGTH = 50
private const val SEGMENT_FINISH_LENGTH = 20
private const val POINT_EXECUTE_START = 30
private const val POINT_REVIEW_START = 80
private const val PROGRESS_AT_REVIEW = 80
private const val PROGRESS_COMPLETED = 100
private const val COLOR_SEGMENT_ACTIVE = 0xFF1A73E8L
private const val COLOR_SEGMENT_ATTENTION = 0xFFD97706L
private const val COLOR_SEGMENT_ERROR = 0xFFD32F2FL
private const val COLOR_SEGMENT_DONE = 0xFF2E7D32L
private const val COLOR_SEGMENT_MUTED = 0xFF9E9E9EL

object LiveActivityNotificationFactory {
    fun buildEventNotification(
        context: Context,
        event: LiveActivityEvent,
        openIntent: PendingIntent,
    ): Notification {
        val subText = formatContextSubText(event)
        val body = formatEventBody(context, event)
        val style =
            if (event.promoteAsCapsule) {
                buildLiveUpdateProgressStyle(event.kind)
            } else {
                NotificationCompat.BigTextStyle().bigText(body)
            }
        val builder =
            NotificationCompat
                .Builder(context, LiveActivityChannels.CHANNEL_ALERTS)
                .setSmallIcon(R.drawable.ic_stat_everfold)
                .setContentTitle(formatEventTitle(context, event))
                .setContentText(body)
                .setStyle(style)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(
                    if (event.kind == LiveActivityEventKind.FAILED) {
                        NotificationCompat.CATEGORY_ERROR
                    } else {
                        NotificationCompat.CATEGORY_STATUS
                    },
                ).setContentIntent(openIntent)

        if (subText.isNotEmpty()) {
            builder.setSubText(subText)
        }

        if (event.promoteAsCapsule) {
            builder
                .setOngoing(true)
                .setAutoCancel(false)
                .setRequestPromotedOngoing(true)
                .setShortCriticalText(formatShortChipText(context, event.kind))
                .setTimeoutAfter(ATTENTION_CAPSULE_TIMEOUT_MS)
                .addAction(0, context.getString(R.string.live_action_open), openIntent)
        } else {
            builder
                .setOngoing(false)
                .setAutoCancel(true)
        }
        return builder.build()
    }
}

internal fun buildLiveUpdateProgressStyle(kind: LiveActivityEventKind): NotificationCompat.ProgressStyle {
    val active = COLOR_SEGMENT_ACTIVE.toInt()
    val attention = COLOR_SEGMENT_ATTENTION.toInt()
    val error = COLOR_SEGMENT_ERROR.toInt()
    val done = COLOR_SEGMENT_DONE.toInt()
    val muted = COLOR_SEGMENT_MUTED.toInt()

    val (progress, segmentColors, milestoneColor) =
        when (kind) {
            LiveActivityEventKind.AWAITING_INPUT -> {
                Triple(PROGRESS_AT_REVIEW, Triple(active, active, attention), attention)
            }

            LiveActivityEventKind.FAILED -> {
                Triple(PROGRESS_AT_REVIEW, Triple(active, error, muted), error)
            }

            LiveActivityEventKind.COMPLETED -> {
                Triple(PROGRESS_COMPLETED, Triple(done, done, done), done)
            }
        }

    return NotificationCompat
        .ProgressStyle()
        .setStyledByProgress(true)
        .setProgress(progress)
        .setProgressSegments(
            listOf(
                NotificationCompat.ProgressStyle.Segment(SEGMENT_PLAN_LENGTH).setColor(segmentColors.first),
                NotificationCompat.ProgressStyle.Segment(SEGMENT_EXECUTE_LENGTH).setColor(segmentColors.second),
                NotificationCompat.ProgressStyle.Segment(SEGMENT_FINISH_LENGTH).setColor(segmentColors.third),
            ),
        ).setProgressPoints(
            listOf(
                NotificationCompat.ProgressStyle.Point(POINT_EXECUTE_START).setColor(active),
                NotificationCompat.ProgressStyle.Point(POINT_REVIEW_START).setColor(milestoneColor),
            ),
        )
}
