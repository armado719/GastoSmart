package com.tuapp.gastosmart.ui.scanner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors
import java.util.regex.Pattern

private val NavyBg = Color(0xFF0A1628)
private val NavyCard = Color(0xFF112240)
private val AccentTeal = Color(0xFF00D4AA)
private val TextPrimary = Color(0xFFE8F4FD)
private val TextSecondary = Color(0xFF8BA7C0)

@Composable
fun ReceiptScannerScreen(
    onBack: () -> Unit,
    onAmountDetected: (Double) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }
    var detectedAmount by remember { mutableStateOf<Double?>(null) }
    var detectedText by remember { mutableStateOf("") }
    var scanning by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyBg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = AccentTeal)
                }
                Column {
                    Text("Escanear Recibo", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Apunta la cámara al monto total", fontSize = 12.sp, color = TextSecondary)
                }
            }

            if (!hasCameraPermission) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Icon(Icons.Default.CameraAlt, null, tint = TextSecondary, modifier = Modifier.size(52.dp))
                        Text("Se necesita permiso de cámara", color = TextSecondary, fontSize = 15.sp)
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628))
                        ) { Text("Conceder permiso") }
                    }
                }
            } else {
                // Camera preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (scanning) {
                        CameraPreview(
                            onTextDetected = { text ->
                                detectedText = text
                                extractAmount(text)?.let { amount ->
                                    detectedAmount = amount
                                    scanning = false
                                }
                            }
                        )
                        // Scan frame overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(250.dp, 120.dp)
                                .border(2.dp, AccentTeal, RoundedCornerShape(12.dp))
                        )
                        Text(
                            "Centra el monto total",
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                            color = AccentTeal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Result panel
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (detectedAmount != null) {
                            Text("Monto detectado", fontSize = 13.sp, color = TextSecondary)
                            Text(
                                "$${"%.2f".format(detectedAmount)}",
                                fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = AccentTeal
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(
                                    onClick = { detectedAmount = null; scanning = true },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1A2F50))
                                ) { Text("Volver a escanear") }
                                Button(
                                    onClick = { detectedAmount?.let { onAmountDetected(it) } },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628)),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Usar monto", fontWeight = FontWeight.Bold) }
                            }
                        } else {
                            Text(
                                if (scanning) "Escaneando..." else "No se detectó monto",
                                color = TextSecondary, fontSize = 14.sp
                            )
                            if (!scanning) {
                                Button(
                                    onClick = { scanning = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal, contentColor = Color(0xFF0A1628))
                                ) { Text("Intentar de nuevo") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreview(onTextDetected: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build().also { analysis ->
                        analysis.setAnalyzer(executor) { imageProxy ->
                            processImage(imageProxy, recognizer, onTextDetected)
                        }
                    }
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis
                    )
                } catch (e: Exception) { /* ignore */ }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}

@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
private fun processImage(
    imageProxy: ImageProxy,
    recognizer: com.google.mlkit.vision.text.TextRecognizer,
    onResult: (String) -> Unit
) {
    val mediaImage = imageProxy.image ?: run { imageProxy.close(); return }
    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    recognizer.process(image)
        .addOnSuccessListener { result -> onResult(result.text) }
        .addOnCompleteListener { imageProxy.close() }
}

private fun extractAmount(text: String): Double? {
    // Match common receipt patterns: $1,234.56 | 1234.56 | $1234 | Total: 234.50
    val patterns = listOf(
        Pattern.compile("""(?:total|monto|importe|pagar)[:\s]*\$?([0-9]+(?:[,.]?[0-9]{3})*(?:\.[0-9]{1,2})?)""", Pattern.CASE_INSENSITIVE),
        Pattern.compile("""\$([0-9]+(?:[,.]?[0-9]{3})*(?:\.[0-9]{1,2})?)"""),
        Pattern.compile("""([0-9]+(?:,[0-9]{3})*\.[0-9]{2})""")
    )
    for (pattern in patterns) {
        val matcher = pattern.matcher(text)
        val amounts = mutableListOf<Double>()
        while (matcher.find()) {
            matcher.group(1)?.replace(",", "")?.toDoubleOrNull()?.let {
                if (it > 0.5) amounts.add(it)
            }
        }
        if (amounts.isNotEmpty()) return amounts.maxOrNull()
    }
    return null
}
