package com.yash.cocalarm

data class CoCAlarm(val id: String, val label: String, val triggerAt: Long)
data class Account(val id: String, val name: String, val timers: MutableList<CoCAlarm>)
