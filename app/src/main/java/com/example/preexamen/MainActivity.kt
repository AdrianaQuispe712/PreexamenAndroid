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

// Composable = función que dibuja UI con Jetpack Compose.
// Esta pantalla se encarga de:
// - Recibir el carnet
// - Validarlo
// - Generar un nuevo carnet
// - Crear un código QR
// - Guardarlo en la base de datos
@Composable
fun CarnetScreen(carnetDao: CarnetDao) {

    // Estados (variables que recuerdan su valor aunque la UI se recalcule)
    var carnet by remember { mutableStateOf("") }            // Texto escrito por el usuario
    var nuevoCarnet by remember { mutableStateOf("") }       // Carnet reorganizado (impares + pares)
    var qrCode by remember { mutableStateOf("") }            // QR convertido a Base64
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) } // Imagen del QR
    var showSuccess by remember { mutableStateOf(false) }    // Muestra mensaje de "Guardado"
    var errorMessage by remember { mutableStateOf("") }      // Mensajes de error

    // Control del teclado (para cerrarlo cuando ya no se necesita)
    val keyboardController = LocalSoftwareKeyboardController.current

    // Contexto de Android → permite usar Toast y cosas del sistema
    val context = LocalContext.current

    // Fondo principal de toda la pantalla
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {

        // Columna principal que contiene todo el contenido de la pantalla
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(32.dp))

            // TÍTULO PRINCIPAL
            Text(
                text = "CARNET DE IDENTIDAD",
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            )

            // -----------------------------
            // CAMPO: CARNET (Entrada del usuario)
            // -----------------------------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Etiqueta a la izquierda
                Text(
                    text = "CARNET",
                    fontSize = 16.sp,
                    modifier = Modifier.width(140.dp)
                )

                // Caja de texto donde el usuario escribe el carnet
                OutlinedTextField(
                    value = carnet,
                    onValueChange = { newValue ->

                        // Conjunto de dígitos primos permitidos
                        val primos = setOf('2', '3', '5', '7')

                        // Si todos los caracteres ingresados son primos
                        if (newValue.all { it in primos }) {
                            carnet = newValue
                            errorMessage = ""     // Limpia error
                            nuevoCarnet = ""      // Limpia nuevo carnet
                            qrBitmap = null       // Quita QR si había
                            showSuccess = false   // Oculta mensaje de éxito
                        } else {
                            // Si se ingresa un número no permitido, muestra Toast
                            Toast.makeText(
                                context,
                                "\u26A0️ ¡El carnet debe contener solo dígitos primos",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)    // Ocupa todo el espacio disponible
                        .height(56.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Black,
                        focusedBorderColor = Color.Black
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            // -----------------------------
            // CAMPO: NUEVO CARNET (solo lectura)
            // -----------------------------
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

                // Campo donde se muestra el carnet reorganizado (impares + pares)
                OutlinedTextField(
                    value = nuevoCarnet,
                    onValueChange = {},   // Sin acción porque es solo lectura
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    singleLine = true,
                    readOnly = true,       // No se puede editar
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Black,
                        focusedBorderColor = Color.Black,
                        disabledBorderColor = Color.Black,
                        disabledTextColor = Color.Black
                    ),
                    enabled = false        // Deshabilitado completamente
                )
            }

            // Si existe error, mostrarlo en texto rojo
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // -----------------------------
            // MOSTRAR QR EN PANTALLA
            // -----------------------------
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

            // -----------------------------
            // BOTONES PRINCIPALES
            // -----------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                // -----------------------------
                // BOTÓN GENERA
                // -----------------------------
                Button(
                    onClick = {
                        // Validar que haya texto
                        if (carnet.isEmpty()) {
                            errorMessage = "Ingrese un carnet"
                            return@Button
                        }

                        // Validar longitud mínima
                        if(carnet.length < 7){
                            errorMessage = "El carnet debe tener al menos 7 dígitos"
                            return@Button
                        }

                        // Validar que todos sean dígitos primos
                        if (!validarDigitosPrimos(carnet)) {
                            errorMessage =
                                "El carnet debe contener solo dígitos primos (2, 3, 5, 7)"
                            return@Button
                        }

                        // Si todo es correcto → Ocultar teclado
                        keyboardController?.hide()

                        // Limpiar errores
                        errorMessage = ""

                        // Crear el nuevo carnet (impares + pares)
                        nuevoCarnet = generarNuevoCarnet(carnet)

                        // Crear QR
                        qrBitmap = generateQRCode(nuevoCarnet)

                        // Convertir QR a Base64 para guardar en BD
                        qrCode = generateBase64(qrBitmap)
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF424242)
                    ),
                    shape = RoundedCornerShape(0.dp)
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "GENERA",
                        fontSize = 11.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // -----------------------------
                // BOTÓN ALMACENA (GUARDA EN BD)
                // -----------------------------
                Button(
                    onClick = {
                        // Lanzar corrutina en hilo de base de datos (IO)
                        CoroutineScope(Dispatchers.IO).launch {

                            // Validar que haya datos para guardar
                            if (carnet.isNotEmpty() && nuevoCarnet.isNotEmpty() && qrCode.isNotEmpty()) {

                                // Crear entidad para BD
                                val newCarnet = CarnetEntity(
                                    carnet = carnet.toIntOrNull() ?: 0,
                                    nuevoCarnet = nuevoCarnet.toIntOrNull() ?: 0,
                                    qr = qrCode
                                )

                                // Insertar en BD
                                carnetDao.insert(newCarnet)

                                // Cambiar a hilo principal para actualizar UI
                                withContext(Dispatchers.Main) {
                                    showSuccess = true
                                }
                            }
                        }
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF424242)
                    ),
                    shape = RoundedCornerShape(0.dp)
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "ALMACENA",
                        fontSize = 11.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // -----------------------------
                // BOTÓN SALIR (LIMPIA TODO)
                // -----------------------------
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
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF424242)
                    ),
                    shape = RoundedCornerShape(0.dp)
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "SALIR",
                        fontSize = 11.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // -----------------------------
            // MENSAJE DE "GUARDADO"
            // -----------------------------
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
// Valida que TODOS los caracteres de `carnet` sean dígitos primos (2,3,5,7)
fun validarDigitosPrimos(carnet: String): Boolean {
    val digitosPrimos = setOf('2', '3', '5', '7')   // Conjunto de caracteres permitidos
    return carnet.all { it in digitosPrimos }      // Devuelve true si TODOS están en el conjunto
}

// Reordena el carnet: primero todos los dígitos impares, luego los pares (manteniendo el orden relativo)
fun generarNuevoCarnet(carnet: String): String {
    val impares = StringBuilder()   // Acumula dígitos impares
    val pares = StringBuilder()     // Acumula dígitos pares

    for (digito in carnet) {
        val num = digito.toString().toInt()   // Convierte el carácter a número entero
        if (num % 2 == 0) {
            pares.append(digito)    // Si es par, agregar a `pares`
        } else {
            impares.append(digito)  // Si es impar, agregar a `impares`
        }
    }

    return impares.toString() + pares.toString()  // Concatena impares + pares y devuelve la nueva cadena
}

// Genera un Bitmap que representa un código QR con el texto proporcionado
fun generateQRCode(text: String): Bitmap {
    val size = 512                                // Tamaño en pixeles del QR (ancho y alto)
    val qrCodeWriter = QRCodeWriter()             // Utilidad de ZXing para generar la matriz de QR
    val bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, size, size)
    // bitMatrix es una matriz booleana (true = celda negra, false = celda blanca)

    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
    // Crea un Bitmap vacío con la configuración RGB_565 (16 bits, sin canal alfa)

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

// Convierte un Bitmap a una cadena Base64 (útil para almacenar en texto en BD)
fun generateBase64(bitmap: Bitmap?): String {
    if (bitmap == null) return ""                // Si no hay bitmap, devuelve cadena vacía

    val outputStream = ByteArrayOutputStream()    // Stream que guarda bytes en memoria
    // Comprime el bitmap en formato PNG dentro del outputStream
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    val byteArray = outputStream.toByteArray()   // Extrae los bytes comprimidos del stream

    return Base64.encodeToString(byteArray, Base64.DEFAULT) // Codifica esos bytes a Base64 y devuelve la cadena
}
