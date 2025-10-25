package com.kluczynski.maciej.intracompanycrowdsensingv3.domain

import com.google.gson.Gson

class ObjectToResultConverter {
    fun <T> convertObjectToJson(obiect: T):String = Gson().toJson(obiect)
}