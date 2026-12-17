package io.github.chindeaone.collectiontracker.utils

object TpsUtils {

    private val intervals = ArrayDeque<Double>()
    private var lastPingTime: EpochMark? = null
    private var lastPingId = -1

    val isStalled: Boolean
        get() {
            val last = lastPingTime ?: return true
            return last.timePassedSince().inWholeMilliseconds >= 1000.0
        }

    val tps: Double
        get() {
            if (isStalled || intervals.isEmpty()) return 0.0

            val avg = intervals.average()
            if (avg <= 0.0) return 0.0

            return (1000.0 / avg).coerceIn(0.0, 20.0)
        }

    val lagFactor: Double
        get() {
            val t = tps
            if (t <= 0.0) return 1.0
            return (20.0 / t).coerceAtLeast(1.0)
        }

    @JvmStatic
    fun onPing(id: Int) {
        if (id == lastPingId) return

        lastPingId = id

        val now = EpochMark.now()
        val last = lastPingTime

        if (last != null) {
            val interval = (now - last).inWholeMilliseconds.toDouble()
            if (interval in 1.0..2000.0) {
                intervals.addLast(interval)
                if (intervals.size > 40) intervals.removeFirst()
            }
        }

        lastPingTime = now
    }

    fun reset() {
        intervals.clear()
        lastPingTime = null
        lastPingId = -1
    }
}