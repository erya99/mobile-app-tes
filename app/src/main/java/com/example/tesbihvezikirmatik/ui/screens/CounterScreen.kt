package com.example.tesbihvezikirmatik.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tesbihvezikirmatik.viewmodel.CounterViewModel

@Composable
fun CounterScreen(viewModel: CounterViewModel = viewModel()) {
    val context = LocalContext.current

    // ViewModel'den gelen veriler
    val currentCount by viewModel.currentCount.collectAsState()
    val targetCount by viewModel.targetCount.collectAsState()
    val isVibrationEnabled by viewModel.isVibrationEnabled.collectAsState()

    // Ekran içi anlık durumlar (State)
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var customTargetInput by remember { mutableStateOf("") }
    var dragAmount by remember { mutableStateOf(0f) } // Sürükleme miktarını tutar

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // --- 1. ÜST MENÜ VE TİTREŞİM İKONU ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sübhanallah", fontSize = 28.sp, fontWeight = FontWeight.Bold)

            IconButton(onClick = { viewModel.toggleVibration() }) {
                Icon(
                    imageVector = if (isVibrationEnabled) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                    contentDescription = "Titreşim Kontrolü",
                    tint = if (isVibrationEnabled) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 2. HEDEF SEÇİCİ BUTONLAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val targets = listOf(33, 99, 100)

            targets.forEach { target ->
                FilterChip(
                    selected = targetCount == target,
                    onClick = { viewModel.setTargetCount(target) },
                    label = { Text("$target") }
                )
            }

            // Özel Hedef Butonu
            FilterChip(
                selected = !targets.contains(targetCount),
                onClick = { showCustomTargetDialog = true },
                label = { Text("Özel") }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- 3. MEVCUT SAYI / HEDEF GÖSTERGESİ ---
        Text(
            text = "$currentCount / $targetCount",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- 4. ANA TESBİH ALANI (SÜRÜKLENEBİLİR) ---
        Box(
            modifier = Modifier
                .weight(1f) // Kalan tüm boşluğu doldurur
                .fillMaxWidth()
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta ->
                        if (delta > 0) { // Sadece aşağı doğru kaydırmaya izin ver
                            dragAmount += delta
                        }

                        // Eşik değeri: Kullanıcı 200 birim kaydırdığında 1 zikir say
                        if (dragAmount > 200f) {
                            viewModel.incrementCount()
                            if (isVibrationEnabled) triggerVibration(context, 40) // Kısa tık titreşimi
                            dragAmount = 0f // Bir sonraki boncuk için sıfırla

                            // Hedefe ulaşıldı kontrolü
                            if (currentCount == targetCount) {
                                showSuccessDialog = true
                                if (isVibrationEnabled) triggerVibration(context, 600) // Hedefte uzun titreşim
                            }
                        }
                    },
                    onDragStopped = { dragAmount = 0f } // Parmağı çekince boncuk yerine otursun
                ),
            contentAlignment = Alignment.Center
        ) {
            TesbihRopeWithBeads(dragAmount = dragAmount)
        }

        // --- 5. ALT KONTROL BUTONLARI (Geri Al / Sıfırla) ---
        Row(
            modifier = Modifier.padding(bottom = 40.dp, top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            OutlinedButton(onClick = { viewModel.decrementCount() }) {
                Text("Geri Al")
            }
            OutlinedButton(onClick = { viewModel.resetCount() }) {
                Text("Sıfırla")
            }
        }
    }

    // --- DİALOG PENCERELERİ ---

    // Özel Hedef Dialogu
    if (showCustomTargetDialog) {
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text("Özel Hedef Belirle") },
            text = {
                OutlinedTextField(
                    value = customTargetInput,
                    onValueChange = { input -> customTargetInput = input.filter { it.isDigit() } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Hedef Sayısı") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val newTarget = customTargetInput.toIntOrNull()
                    if (newTarget != null && newTarget > 0) {
                        viewModel.setTargetCount(newTarget)
                    }
                    showCustomTargetDialog = false
                    customTargetInput = ""
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }

    // Başarı (Hedefe Ulaşıldı) Dialogu
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Maşallah! 🎉") },
            text = { Text("Belirlediğiniz $targetCount hedefine ulaştınız. Allah kabul etsin.") },
            confirmButton = {
                Button(onClick = { showSuccessDialog = false }) {
                    Text("Devam Et")
                }
            }
        )
    }
}

// TESBİH TANELERİNİN GÖRSEL TASARIMI
@Composable
fun TesbihRopeWithBeads(dragAmount: Float) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(100.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Arka plandaki ip çizgisi
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .background(Color.Gray.copy(alpha = 0.3f))
        )

        // Boncuklar
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ekranda temsili olarak 6 adet boncuk gösteriyoruz
            repeat(6) { index ->
                val isCenter = index == 2 // 3. boncuk her zaman odakta (büyük) görünsün

                val animatedScale by animateFloatAsState(
                    targetValue = if (isCenter) 1.2f else 0.9f,
                    label = "scale"
                )

                Surface(
                    modifier = Modifier
                        .size(55.dp)
                        .graphicsLayer {
                            // Kullanıcı sürükledikçe boncuklar aşağı kaysın
                            translationY = dragAmount
                            scaleX = animatedScale
                            scaleY = animatedScale
                        },
                    shape = CircleShape,
                    color = Color(0xFF5D4037), // İleride değiştirilebilir (Örn: Kehribar, Gümüş rengi)
                    shadowElevation = if (isCenter) 8.dp else 4.dp
                ) {}
            }
        }
    }
}

// CİHAZ TİTREŞİM FONKSİYONU
fun triggerVibration(context: Context, duration: Long) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(duration)
    }
}