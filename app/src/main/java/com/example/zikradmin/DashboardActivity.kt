package net.zikr.admin

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class DashboardActivity : AppCompatActivity() {

    private lateinit var etId: EditText
    private lateinit var btnCheckMobile: Button
    private lateinit var btnUnlock: Button
    private lateinit var btnResetPassword: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        etId = findViewById(R.id.etId)
        btnCheckMobile = findViewById(R.id.btnCheckMobile)
        btnUnlock = findViewById(R.id.btnUnlock)
        btnResetPassword = findViewById(R.id.btnResetPassword)
        progressBar = findViewById(R.id.progressBar)
        tvMessage = findViewById(R.id.tvMessage)

        btnCheckMobile.setOnClickListener {
            withValidId { id -> ApiHelper.getMobileNumber(id, resultCallback()) }
        }

        btnUnlock.setOnClickListener {
            withValidId { id -> ApiHelper.unlock(id, resultCallback()) }
        }

        btnResetPassword.setOnClickListener {
            withValidId { id -> ApiHelper.resetPassword(id, resultCallback()) }
        }
    }

    private fun withValidId(action: (String) -> Unit) {
        val id = etId.text.toString().trim()
        if (id.isEmpty()) {
            Toast.makeText(this, "Please enter an Id", Toast.LENGTH_SHORT).show()
            return
        }
        setLoading(true)
        action(id)
    }

    private fun resultCallback(): ApiHelper.ApiCallback {
        return object : ApiHelper.ApiCallback {
            override fun onSuccess(json: JSONObject) {
                setLoading(false)
                val message = json.optString("message", "")
                tvMessage.text = "Message: $message"
            }

            override fun onError(message: String) {
                setLoading(false)
                tvMessage.text = "Message: "
                Toast.makeText(this@DashboardActivity, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        btnCheckMobile.isEnabled = !loading
        btnUnlock.isEnabled = !loading
        btnResetPassword.isEnabled = !loading
    }
}
