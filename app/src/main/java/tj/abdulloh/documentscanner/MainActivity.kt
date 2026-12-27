package tj.abdulloh.documentscanner

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 56, 36, 36)
        }

        val title = TextView(this).apply {
            text = "Abdulloh Document Scanner"
            textSize = 24f
        }
        val description = TextView(this).apply {
            text = "Ҳуҷҷатро акс гиред: барнома кунҷҳоро муайян карда, онро рост ва равшан мекунад. Натиҷаро PDF ё JPG нигоҳ доред."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }
        val scanButton = Button(this).apply {
            text = "📷  Скан кардани ҳуҷҷат"
            setOnClickListener { startDocumentScan() }
        }
        status = TextView(this).apply {
            text = "Омода"
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }

        layout.addView(title)
        layout.addView(description)
        layout.addView(scanButton)
        layout.addView(status)
        setContentView(layout)
    }

    private fun startDocumentScan() {
        status.text = "Камера кушода мешавад..."
        val options = GmsDocumentScanningOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(30)
            .setResultFormats(
                GmsDocumentScanningOptions.RESULT_FORMAT_PDF,
                GmsDocumentScanningOptions.RESULT_FORMAT_JPEG
            )
            .setScannerMode(GmsDocumentScanningOptions.SCANNER_MODE_FULL)
            .build()

        val scanner = GmsDocumentScanning.getClient(options)
        scanner.getStartScanIntent(this)
            .addOnSuccessListener { intentSender ->
                try {
                    @Suppress("DEPRECATION")
                    startIntentSenderForResult(
                        intentSender, REQUEST_SCAN, null, 0, 0, 0
                    )
                } catch (e: Exception) {
                    status.text = "Камера оғоз нашуд: ${e.localizedMessage}"
                }
            }
            .addOnFailureListener { e ->
                status.text = "Хато: ${e.localizedMessage}"
                Toast.makeText(this, "Сканер дастрас нест ё Google Play services навсозӣ мехоҳад.", Toast.LENGTH_LONG).show()
            }
    }

    @Deprecated("Uses activity result API for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_SCAN) return

        if (resultCode == Activity.RESULT_OK && data != null) {
            val result = GmsDocumentScanningResult.fromActivityResultIntent(data)
            val pdf = result?.pdf
            val pages = result?.pages.orEmpty()
            val message = buildString {
                append("Сканкунӣ анҷом ёфт. Саҳифаҳо: ${pages.size}.")
                if (pdf != null) append("\nPDF омода аст.")
                append("\nФайлҳо дар натиҷаи сканер нигоҳ дошта шуданд.")
            }
            status.text = message
            Toast.makeText(this, "Ҳуҷҷат скан шуд.", Toast.LENGTH_SHORT).show()
        } else {
            status.text = "Сканкунӣ бекор карда шуд."
        }
    }

    companion object {
        private const val REQUEST_SCAN = 501
    }
}
