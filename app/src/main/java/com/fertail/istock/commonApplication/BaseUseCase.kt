package com.fertail.istock.commonApplication

import io.reactivex.Observable

abstract class BaseUseCase<T> {

    abstract fun createObservable(data: HashMap<String, Any>? = null): Observable<T>


    fun observable(withData: HashMap<String, Any>? = null): Observable<T> = createObservable(withData)

   /* @Throws(JSONException::class)
    open fun jsonToMap(t: String?): HashMap<String, Any> {
        val map = HashMap<String, Any>()
        val jObject = JSONObject(t)
        val keys: Iterator<*> = jObject.keys()
        while (keys.hasNext()) {
            val key = keys.next() as String
            val value: String = jObject.getString(key)
            map[key] = value
        }
       return map
    }*/

}