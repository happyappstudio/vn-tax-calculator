package com.happyappstudio.vntax.core.monetization

/**
 * Giãn thời gian giữa các lần gọi quảng cáo sau khi lỗi.
 * AdMob tạm chặn đơn vị quảng cáo bị gọi dồn dập khi không có quảng cáo để trả.
 */
class AdBackoff(
    private val firstDelay: Long = 30_000,
    private val maxDelay: Long = 300_000
) {

    private var failures = 0
    private var nextAttemptAt = 0L

    fun canRequest(now: Long): Boolean = now >= nextAttemptAt

    fun onFailed(now: Long) {
        val delay = (firstDelay shl failures.coerceAtMost(10)).coerceAtMost(maxDelay)
        failures++
        nextAttemptAt = now + delay
    }

    fun onLoaded() {
        failures = 0
        nextAttemptAt = 0
    }
}

/** Chỉ hiện quảng cáo toàn màn hình sau khi người dùng xong việc và đã cách lần trước đủ lâu. */
class InterstitialPacer(private val minInterval: Long) {

    private var hasFinishedTask = false
    private var lastShownAt: Long? = null

    fun onTaskFinished() {
        hasFinishedTask = true
    }

    fun shouldShow(now: Long): Boolean =
        hasFinishedTask && lastShownAt.let { it == null || now - it >= minInterval }

    fun onShown(now: Long) {
        hasFinishedTask = false
        lastShownAt = now
    }
}
