package net.zikr.admin

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Very small helper for calling the backend endpoints.
 * All network methods run on a background thread and deliver the
 * result back on the main (UI) thread through the callback.
 */
object ApiHelper {

    // Endpoint paths - edit these if your controller routes are different.
    private const val LOGIN_PATH = "/SalesLogin/Login"
    private const val GET_MOBILE_NUMBER_PATH = "/StoreLogin/GetMobileNumber"
    private const val UNLOCK_PATH = "/StoreLogin/Unlock"
    private const val RESET_PASSWORD_PATH = "/StoreLogin/ResetPassword"

    private val mainHandler = Handler(Looper.getMainLooper())

    interface ApiCallback {
        fun onSuccess(json: JSONObject)
        fun onError(message: String)
    }

    /** POST {"username":..,"password":..} -> {"success":bool,"message":string} */
    fun login(username: String, password: String, callback: ApiCallback) {
        Thread {
            try {
                val url = URL(Constants.BASE_URL + LOGIN_PATH)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Accept", "application/json")
                connection.doOutput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val body = JSONObject()
                body.put("UserName", username)
                body.put("Password", password)
                body.put("MobileNo", "01911187840")
                body.put("IsFromAdmin", true)

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(body.toString())
                    writer.flush()
                }

                handleResponse(connection, callback)
            } catch (e: Exception) {
                deliverError(callback, e.message ?: "Network error")
            }
        }.start()
    }

    /** GET .../GetMobileNumber?id=<id> -> {"message":string} */
    fun getMobileNumber(id: String, callback: ApiCallback) {
        getWithId(GET_MOBILE_NUMBER_PATH, id, callback)
    }

    /** GET .../Unlock?id=<id> -> {"message":string} */
    fun unlock(id: String, callback: ApiCallback) {
        getWithId(UNLOCK_PATH, id, callback)
    }

    /** GET .../ResetPassword?id=<id> -> {"message":string} */
    fun resetPassword(id: String, callback: ApiCallback) {
        getWithId(RESET_PASSWORD_PATH, id, callback)
    }

    private fun getWithId(path: String, id: String, callback: ApiCallback) {
        Thread {
            try {
                val encodedId = URLEncoder.encode(id, "UTF-8")
                val url = URL(Constants.BASE_URL + path + "?zikrId=" + encodedId)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Accept", "application/json")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                handleResponse(connection, callback)
            } catch (e: Exception) {
                deliverError(callback, e.message ?: "Network error")
            }
        }.start()
    }

    private fun handleResponse(connection: HttpURLConnection, callback: ApiCallback) {
        try {
            val responseCode = connection.responseCode
            val stream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val text = stream?.let {
                BufferedReader(InputStreamReader(it)).use { reader -> reader.readText() }
            } ?: ""

            if (text.isBlank()) {
                deliverError(callback, "Empty response from server (HTTP $responseCode)")
                return
            }

            val json = JSONObject(text)
            deliverSuccess(callback, json)
        } catch (e: Exception) {
            deliverError(callback, e.message ?: "Failed to parse response")
        } finally {
            connection.disconnect()
        }
    }

    private fun deliverSuccess(callback: ApiCallback, json: JSONObject) {
        mainHandler.post { callback.onSuccess(json) }
    }

    private fun deliverError(callback: ApiCallback, message: String) {
        mainHandler.post { callback.onError(message) }
    }
}
