package com.happyappstudio.vntax.core.monetization

/**
 * Giữ một quảng cáo mới và một quảng cáo đã rời màn hình.
 * Khi AdMob không có quảng cáo mới, màn hình sau dùng lại cái cũ thay vì để trống.
 */
class AdShelf<T : Any>(
    private val maxAge: Long,
    private val destroy: (T) -> Unit
) {

    class Entry<T>(val ad: T, val loadedAt: Long)

    private var fresh: Entry<T>? = null
    private var used: Entry<T>? = null

    val hasFresh: Boolean get() = fresh != null

    fun put(ad: T, now: Long) {
        fresh?.let { destroy(it.ad) }
        fresh = Entry(ad, now)
    }

    /** Ưu tiên quảng cáo mới; null nếu không còn quảng cáo nào còn hạn. */
    fun take(now: Long): Entry<T>? {
        fresh = fresh.dropIfExpired(now)
        used = used.dropIfExpired(now)
        val entry = fresh
        if (entry != null) {
            fresh = null
            return entry
        }
        return used.also { used = null }
    }

    fun giveBack(entry: Entry<T>, now: Long) {
        val kept = entry.dropIfExpired(now) ?: return
        used?.let { destroy(it.ad) }
        used = kept
    }

    private fun Entry<T>?.dropIfExpired(now: Long): Entry<T>? {
        if (this == null || now - loadedAt <= maxAge) return this
        destroy(ad)
        return null
    }
}
