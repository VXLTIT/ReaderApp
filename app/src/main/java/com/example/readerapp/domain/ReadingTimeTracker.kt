package com.example.readerapp.domain

class ReadingTimeTracker {
    private var sessionStart: Long = 0
    private var sessionEnd: Long = 0
    private var isTracking = false

    fun getSessionStart(): Long {
        return sessionStart
    }

    fun getSessionEnd(): Long {
        return sessionEnd
    }

    fun startTracking(): Long {
        if (!isTracking) {
            sessionStart = System.currentTimeMillis()
            isTracking = true
        }
        return sessionStart
    }

    fun endTracking(): Long {
        if (isTracking) {
            sessionEnd = System.currentTimeMillis()
            isTracking = false
        }
        return sessionEnd
    }

    fun reset() {
        sessionStart = 0
        sessionEnd = 0
        isTracking = false
    }
}