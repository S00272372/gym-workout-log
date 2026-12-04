package com.example.gymlog.sensors

//counts repetitions from the size of the acceleration, it has no android code so it is easy to unit test
//a rep is counted when the size goes above the upper limit and the phone has calmed down below the lower limit since the last rep
class RepDetector(
    private val upperThreshold: Float = 12f,
    private val lowerThreshold: Float = 10.5f,
    private val minGapMillis: Long = 500L
) {
    //armed means the phone has calmed down so the next peak counts as a new rep
    private var armed = true
    private var lastRepMillis = -minGapMillis

    //returns true when this sample is a new rep
    fun onSample(magnitude: Float, timeMillis: Long): Boolean {
        if (magnitude < lowerThreshold) {
            armed = true
        }
        if (armed && magnitude > upperThreshold && timeMillis - lastRepMillis >= minGapMillis) {
            armed = false
            lastRepMillis = timeMillis
            return true
        }
        return false
    }

    fun reset() {
        armed = true
        lastRepMillis = -minGapMillis
    }
}