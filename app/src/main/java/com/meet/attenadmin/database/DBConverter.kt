package com.meet.attenadmin.database

import androidx.room.TypeConverter
import java.util.Calendar


class DBConverter {

    @TypeConverter
    fun calendartoLong(cal:Calendar):Long{
        return cal.timeInMillis
    }

    @TypeConverter
    fun longToCalendar(long: Long): Calendar {
        val c = Calendar.getInstance()
        c.timeInMillis = long
        return c
    }

    private var strSeparator = "__,__"

    @TypeConverter
    fun convertArrayToString(array: ArrayList<String>?): String? {
        if(array == null){return null}
        var str = ""
        for (i in array.indices) {
            str += array[i]
            // Do not append comma at the end of last element
            if (i < array.size - 1) {
                str += strSeparator
            }
        }
        return str
    }

    @TypeConverter
    fun convertStringToArray(str: String?): ArrayList<String>? {
        if(str==null){return null}
        return str.split(strSeparator.toRegex()).dropLastWhile { it.isEmpty() }
            .toTypedArray().toCollection(ArrayList())
    }
}