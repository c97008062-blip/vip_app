package com.yassin.vip

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
        }
        
        val title = TextView(this).apply { text = "YASSIN VIP PANEL"; textSize = 24f }
        
        // خانة إدخال الـ IP
        val ipInput = EditText(this).apply { hint = "أدخل IP السيرفر (مثال: 192.168.1.5)" }
        // خانة إدخال الكود
        val keyInput = EditText(this).apply { hint = "أدخل كود التفعيل" }
        
        val btn = Button(this).apply { text = "تفعيل" }
        val statusText = TextView(this).apply { text = "الحالة: غير متصل" }

        layout.addView(title)
        layout.addView(ipInput)
        layout.addView(keyInput)
        layout.addView(btn)
        layout.addView(statusText)
        setContentView(layout)

        btn.setOnClickListener {
            val ip = ipInput.text.toString().trim()
            val key = keyInput.text.toString().trim()
            
            if (ip.isEmpty() || key.isEmpty()) {
                statusText.text = "الرجاء إدخال IP والكود"
                return@setOnClickListener
            }
            
            statusText.text = "جاري التحقق..."
            
            thread {
                try {
                    val url = URL("http://$ip:5000/verify")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "POST"
                    conn.doOutput = true
                    conn.connectTimeout = 5000 // مهلة 5 ثواني
                    conn.setRequestProperty("Content-Type", "application/json")
                    
                    val jsonInput = JSONObject().apply { put("key", key) }
                    conn.outputStream.write(jsonInput.toString().toByteArray())
                    
                    if (conn.responseCode == 200) {
                        runOnUiThread { statusText.text = "الحالة: تم التفعيل بنجاح!" }
                    } else {
                        runOnUiThread { statusText.text = "الحالة: كود خاطئ أو مستخدم" }
                    }
                } catch (e: Exception) {
                    runOnUiThread { statusText.text = "خطأ في الاتصال: ${e.message}" }
                }
            }
        }
    }
}
