package com.example.preexamen

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.preexamen.room.CarnetDao
import com.example.preexamen.room.CarnetEntity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {
    private lateinit var database: Parcial2
    private lateinit var carnetDao: CarnetDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = Parcial2.getDatabase(this)
        carnetDao = database.carnetDao()

        setContent {
            MaterialTheme {
                CarnetScreen(carnetDao)
            }
        }
    }
}

@Composable
fun CarnetScreen(carnetDao: CarnetDao) {
    var carnet by remember { mutableStateOf("") }
    var nuevoCarnet by remember { mutableStateOf("") }
    var qrCode by remember { mutableStateOf("") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showSuccess by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val keyboardController = LocalSoftwareKeyboardController.current

    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Título
            Text(
                text = "CARNET DE IDENTIDAD",
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            )

            // CARNET con label y campo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CARNET",
                    fontSize = 16.sp,
                    modifier = Modifier.width(140.dp)
                )

                OutlinedTextField(
                    value = carnet,
                    onValueChange = { newValue ->
                        val primos = setOf('2', '3', '5', '7')

                        if (newValue.all { it in primos }) {
                            carnet = newValue
                            errorMessage = ""
                            nuevoCarnet = ""
                            qrBitmap = null
                            showSuccess = false
                        } else {
                            Toast.makeText(
                                context,
                                "\u26A0️ ¡El carnet debe contener solo dígitos primos", // ⚠️ emoji de alerta
                                Toast.LENGTH_SHORT
                            ).show()

                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Black,
                        focusedBorderColor = Color.Black
                    ), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            // NUEVO CARNET con label y campo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NUEVO CARNET",
                    fontSize = 16.sp,
                    modifier = Modifier.width(140.dp)
                )

                OutlinedTextField(
                    value = nuevoCarnet,
                    onValueChange = {},
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    singleLine = true,
                    readOnly = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Black,
                        focusedBorderColor = Color.Black,
                        disabledBorderColor = Color.Black,
                        disabledTextColor = Color.Black
                    ),
                    enabled = false
                )
            }

            // Mensaje de error
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Mostrar QR si existe
            qrBitmap?.let { bitmap ->
                Box(
                    modifier = Modifier .size(280.dp)
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Código QR",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "CODIGO QR GENERADO",
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        if (carnet.isEmpty()) {
                            errorMessage = "Ingrese un carnet"
                            return@Button
                        }

                        if(carnet.length < 7){
                            errorMessage = "El carnet debe tener al menos 7 dígitos"
                            return@Button
                        }

                        if (!validarDigitosPrimos(carnet)) {
                            errorMessage =
                                "El carnet debe contener solo dígitos primos (2, 3, 5, 7)"
                            return@Button
                        }

                        // ✔️ Validaciones pasaron → cerrar teclado
                        keyboardController?.hide()

                        errorMessage = ""
                        nuevoCarnet = generarNuevoCarnet(carnet)
                        qrBitmap = generateQRCode(nuevoCarnet)
                        qrCode = generateBase64(qrBitmap)
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF424242)
                    ),
                    shape = RoundedCornerShape(0.dp)
                ) {
                    Text(modifier = Modifier.fillMaxWidth(), text =
                        "GENERA", fontSize = 11.sp, color = Color.White, textAlign = TextAlign.Center)
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            if (carnet.isNotEmpty() && nuevoCarnet.isNotEmpty() && qrCode.isNotEmpty()) {
                                val newCarnet = CarnetEntity(
                                    carnet = carnet.toIntOrNull() ?: 0,
                                    nuevoCarnet = nuevoCarnet.toIntOrNull() ?: 0,
                                    qr = qrCode
                                )
                                carnetDao.insert(newCarnet)
                                withContext(Dispatchers.Main) {
                                    showSuccess = true
                                }
                            }
                        }
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF424242)
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp)
                ) {
                    Text(modifier = Modifier.fillMaxWidth(), text =
                        "ALMACENA", fontSize = 11.sp, color = Color.White, textAlign = TextAlign.Center)
                }

                Spacer(modifier = Modifier.width(4.dp))


                Button(
                    onClick = {
                        carnet = ""
                        nuevoCarnet = ""
                        qrCode = ""
                        qrBitmap = null
                        showSuccess = false
                        errorMessage = ""
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF424242)
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp)
                ) {
                    Text(modifier = Modifier.fillMaxWidth(), text =
                        "SALIR", fontSize = 11.sp, color = Color.White, textAlign = TextAlign.Center)
                }
            }

            // Mensaje de éxito
            if (showSuccess) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "✓ Carnet almacenado exitosamente",
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun validarDigitosPrimos(carnet: String): Boolean {
    val digitosPrimos = setOf('2', '3', '5', '7')
    return carnet.all { it in digitosPrimos }
}

fun generarNuevoCarnet(carnet: String): String {
    val impares = StringBuilder()
    val pares = StringBuilder()

    for (digito in carnet) {
        val num = digito.toString().toInt()
        if (num % 2 == 0) {
            pares.append(digito)
        } else {
            impares.append(digito)
        }
    }

    return impares.toString() + pares.toString()
}

fun generateQRCode(text: String): Bitmap {
    val size = 512
    val qrCodeWriter = QRCodeWriter()
    val bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, size, size)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            )
        }
    }

    return bitmap
}

fun generateBase64(bitmap: Bitmap?): String {
    if (bitmap == null) return ""

    val outputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    val byteArray = outputStream.toByteArray()

    return Base64.encodeToString(byteArray, Base64.DEFAULT)
}
