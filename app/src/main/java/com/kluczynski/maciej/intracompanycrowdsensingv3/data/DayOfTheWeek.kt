package com.kluczynski.maciej.intracompanycrowdsensingv3.data

enum class DayOfTheWeek(val value:String){
    NONE("x"),
    MONDAY("MON"),
    TUESDAY("TUE"),
    WEDNESDAY("WED"),
    THURSDAY("THU"),
    FRIDAY("FRI");
    companion object {
        fun fromString(value: String): DayOfTheWeek {
            return values().find { it.name.equals(value, ignoreCase = true) || it.value.equals(value, ignoreCase = true) }
                ?: NONE
        }
    }
}
