package com.example.contacts

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class QRCodeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_qrcode)
        val contactName = intent.getStringExtra("name")
        val vcfData = intent.getStringExtra("vcfData")
        val ivQrCode = findViewById<ImageView>(R.id.ivQrCode)
        val tvQrContactName = findViewById<TextView>(R.id.tvQrContactName)
        tvQrContactName.text = contactName

        if(!vcfData.isNullOrEmpty()){
            val qrCodeBitmap= generateQRCode(vcfData)
            qrCodeBitmap?.let {
                ivQrCode.setImageBitmap(it)
            }
            if(qrCodeBitmap == null){
                Toast.makeText(applicationContext, "Error in QR Code generation",
                    Toast.LENGTH_LONG).show()

            }

        }else{
            Toast.makeText(applicationContext, "Error in QR Code: No VCF data",
                Toast.LENGTH_LONG).show()
        }

        }

    private fun generateQRCode(data: String): Bitmap? {
        val qrCodeWriter = QRCodeWriter()
        return try {
            val bitMatrix = qrCodeWriter.encode(data,
                BarcodeFormat.QR_CODE, 512, 512)

            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for(x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLUE else Color.YELLOW)
                }
            }
            bitmap
        }catch (e: Exception){
            Toast.makeText(applicationContext,
                "Error in QR Code generation: "+e.message.toString(),
                Toast.LENGTH_LONG).show()

            null
        }


    }





    }
