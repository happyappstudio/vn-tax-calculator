package com.happyappstudio.vntax.core.monetization

/**
 * Giữ một quảng cáo mới và một quảng cáo đã rời màn hình mà người dùng chưa nhìn thấy.
 * Quảng cáo đã được tính lượt hiển thị thì hủy, không bắt người dùng xem lại.
 */
class AdShelf<T : Any>(
    private val maxAge: Long,
    private val destroy: (T) -> Unit
) {

    class Entry<T>(val ad: T, val loadedAt: Long) {
        /** AdMob đã tính lượt hiển thị. */
        var isSeen = false
    }

    private var fresh: Entry<T>? = null
    private var unseen: Entry<T>? = null

    val hasFresh: Boolean get() = fresh != null

    fun put(ad: T, now: Long): Entry<T> {
        fresh?.let { destroy(it.ad) }
        return Entry(ad, now).also { fresh = it }
    }

    /** Ưu tiên quảng cáo mới; null nếu không còn quảng cáo nào còn hạn. */
    fun take(now: Long): Entry<T>? {
        fresh = fresh.dropIfExpired(now)
        unseen = unseen.dropIfExpired(now)
        val entry = fresh
        if (entry != null) {
            fresh = null
            return entry
        }
        return unseen.also { unseen = null }
    }

    fun giveBack(entry: Entry<T>, now: Long) {
        if (entry.isSeen) {
            destroy(entry.ad)
            return
        }
        val kept = entry.dropIfExpired(now) ?: return
        unseen?.let { destroy(it.ad) }
        unseen = kept
    }

    private fun Entry<T>?.dropIfExpired(now: Long): Entry<T>? {
        if (this == null || now - loadedAt <= maxAge) return this
        destroy(ad)
        return null
    }
}
