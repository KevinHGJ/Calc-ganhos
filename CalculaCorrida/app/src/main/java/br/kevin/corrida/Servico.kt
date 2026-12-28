package br.kevin.corrida

import android.accessibilityservice.AccessibilityService
import android.graphics.*
import android.os.*
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

private const val META_KM = 2.00 // abaixo disso o aviso fica vermelho

class Servico : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val ocr = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private var aviso: TextView? = null
    private var visto = 0L

    private val preco = Regex("""(?<![+\d])(?<!\+ )R\$\s*(\d+[.,]\d{2})(?!\s*/)""")
    private val trecho = Regex("""(?:(\d+)\s*h\s*(?:e\s*)?)?(\d+)\s*min(?:utos?)?\s*\(\s*(\d+(?:[.,]\d+)?)\s*(km|m)\b""")

    private val ciclo = object : Runnable {
        override fun run() {
            if (getSystemService(PowerManager::class.java).isInteractive) capturar()
            if (SystemClock.elapsedRealtime() - visto > 8000) esconder()
            handler.postDelayed(this, 1500)
        }
    }

    override fun onServiceConnected() { handler.post(ciclo) }
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { handler.removeCallbacks(ciclo); esconder(); super.onDestroy() }

    private fun capturar() = takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor,
        object : TakeScreenshotCallback {
            override fun onSuccess(r: ScreenshotResult) {
                val bmp = Bitmap.wrapHardwareBuffer(r.hardwareBuffer, r.colorSpace)
                    ?.copy(Bitmap.Config.ARGB_8888, false)
                r.hardwareBuffer.close()
                if (bmp != null) ocr.process(InputImage.fromBitmap(bmp, 0))
                    .addOnSuccessListener { analisar(it.text) }
            }
            override fun onFailure(code: Int) {}
        })

    private fun num(s: String) = s.replace(',', '.').toDouble()

    private fun analisar(texto: String) {
        val valor = preco.find(texto)?.let { num(it.groupValues[1]) } ?: return
        val t = trecho.findAll(texto).take(2).toList() // busca + viagem
        if (t.size < 2) return
        val km = t.sumOf { num(it.groupValues[3]) / if (it.groupValues[4] == "m") 1000 else 1 }
        val min = t.sumOf { (it.groupValues[1].toIntOrNull() ?: 0) * 60 + it.groupValues[2].toInt() }
        if (km <= 0 || min <= 0) return
        visto = SystemClock.elapsedRealtime()
        mostrar("R$ %.2f/km   R$ %.2f/h\n%.1f km   %d min".format(valor / km, valor * 60 / min, km, min),
            valor / km >= META_KM)
    }

    private fun mostrar(msg: String, bom: Boolean) {
        val v = aviso ?: TextView(this).also {
            it.textSize = 20f
            it.setTextColor(Color.WHITE)
            it.setPadding(32, 20, 32, 20)
            val p = WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT)
            p.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            p.y = 120
            getSystemService(WindowManager::class.java).addView(it, p)
            aviso = it
        }
        v.text = msg
        v.setBackgroundColor(if (bom) 0xEE1B7F3A.toInt() else 0xEEB3261E.toInt())
    }

    private fun esconder() {
        aviso?.let { getSystemService(WindowManager::class.java).removeView(it) }
        aviso = null
    }
}
