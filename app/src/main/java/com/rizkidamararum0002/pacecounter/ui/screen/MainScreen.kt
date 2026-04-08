package com.rizkidamararum0002.pacecounter.ui.screen

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.rizkidamararum0002.pacecounter.R
import com.rizkidamararum0002.pacecounter.navigation.Screen
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val modeEasy = stringResource(R.string.mode_easy)
    val modeModerate = stringResource(R.string.mode_moderate)
    val modeFast = stringResource(R.string.mode_fast)
    val errorWaktuKosong = stringResource(R.string.error_waktu_kosong)
    val errorWaktuPositif = stringResource(R.string.error_waktu_positif)
    val errorJarak = stringResource(R.string.error_jarak)
    val hitungPaceText = stringResource(R.string.hitung_pace)
    val hasilPaceText = stringResource(R.string.hasil_pace)
    val shareText = stringResource(R.string.share)
    val aboutText = stringResource(R.string.about)
    val jarakLabel = stringResource(R.string.jarak_label)
    val waktuLabel = stringResource(R.string.waktu_label)
    val menitLabel = stringResource(R.string.menit)
    val detikLabel = stringResource(R.string.detik)
    val paceModeLabel = stringResource(R.string.pace_mode_label)
    val appName = stringResource(R.string.app_name)
    val paceCalculatorTitle = stringResource(R.string.pace_calculator_title)
    val runnerIllustration = stringResource(R.string.runner_illustration)

    val paceModes = listOf(modeEasy, modeModerate, modeFast)

    var jarakInput by rememberSaveable { mutableStateOf("") }
    var menitInput by rememberSaveable { mutableStateOf("") }
    var detikInput by rememberSaveable { mutableStateOf("") }
    var selectedPaceMode by rememberSaveable { mutableStateOf(paceModes[0]) }
    var paceResult by remember { mutableStateOf<Double?>(null) }
    var jarakError by remember { mutableStateOf(false) }
    var waktuError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val scaleAnim by animateFloatAsState(
        targetValue = if (paceResult != null) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    fun parseDecimalInput(input: String): Double? {
        if (input.isBlank()) return null
        val normalized = input.replace(",", ".")
        return normalized.toDoubleOrNull()
    }

    fun calculatePace(): Double? {
        val jarak = parseDecimalInput(jarakInput)
        val menit = menitInput.toDoubleOrNull()
        val detik = detikInput.toDoubleOrNull()

        if (jarak == null || jarak <= 0) {
            jarakError = true
            return null
        }
        jarakError = false

        if ((menit == null || menit < 0) && (detik == null || detik < 0)) {
            waktuError = true
            errorMessage = errorWaktuKosong
            return null
        }

        val totalMenit = (menit ?: 0.0) + (detik ?: 0.0) / 60
        if (totalMenit <= 0) {
            waktuError = true
            errorMessage = errorWaktuPositif
            return null
        }
        waktuError = false

        return totalMenit / jarak
    }

    fun formatPace(pace: Double): String {
        val minutes = pace.toInt()
        val seconds = ((pace - minutes) * 60).toInt()
        return String.format(Locale.US, "%d:%02d", minutes, abs(seconds))
    }

    fun shareResult(context: Context, pace: Double) {
        val paceFormatted = formatPace(pace)
        val shareMessage = context.getString(
            R.string.share_template,
            paceFormatted,
            selectedPaceMode
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareMessage)
        }
        if (shareIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(shareIntent)
        }
    }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1A1A2E),
            Color(0xFF0F3460),
            Color(0xFF1A1A2E)
        )
    )

    Scaffold(
        modifier = Modifier.background(gradientBrush),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = appName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1A2E).copy(alpha = 0.9f),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.About.route) }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = aboutText,
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFE94560).copy(alpha = 0.3f),
                                Color(0xFF533483).copy(alpha = 0.1f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.runner),
                    contentDescription = runnerIllustration,
                    modifier = Modifier
                        .size(100.dp)
                        .scale(scaleAnim),
                    alpha = 0.95f
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = paceCalculatorTitle,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.3f),
                        offset = Offset(2f, 2f),
                        blurRadius = 4f
                    )
                ),
                textAlign = TextAlign.Center
            )

            Text(
                text = if (stringResource(R.string.app_name) == "Pace Counter") "Calculate your running pace" else "Hitung kecepatan larimu",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF16213E).copy(alpha = 0.85f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    OutlinedTextField(
                        value = jarakInput,
                        onValueChange = {
                            if (it.matches(Regex("^[0-9.,]*$"))) {
                                jarakInput = it
                            }
                            jarakError = false
                        },
                        label = { Text(jarakLabel, color = Color.White.copy(alpha = 0.7f)) },
                        placeholder = { Text("e.g., 5.5", color = Color.White.copy(alpha = 0.5f)) },
                        isError = jarakError,
                        supportingText = { if (jarakError) Text(errorJarak) },
                        trailingIcon = { Text("km", color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFE94560),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            cursorColor = Color(0xFFE94560)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(waktuLabel, color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Medium)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = menitInput,
                            onValueChange = {
                                if (it.matches(Regex("^[0-9]*$"))) menitInput = it
                                waktuError = false
                            },
                            label = { Text(menitLabel, color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("0", color = Color.White.copy(alpha = 0.5f)) },
                            isError = waktuError,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFE94560),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                cursorColor = Color(0xFFE94560)
                            )
                        )

                        OutlinedTextField(
                            value = detikInput,
                            onValueChange = {
                                if (it.matches(Regex("^[0-9]*$"))) detikInput = it
                                waktuError = false
                            },
                            label = { Text(detikLabel, color = Color.White.copy(alpha = 0.7f)) },
                            placeholder = { Text("0", color = Color.White.copy(alpha = 0.5f)) },
                            isError = waktuError,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFE94560),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                cursorColor = Color(0xFFE94560)
                            )
                        )
                    }

                    if (waktuError && errorMessage.isNotEmpty()) {
                        Text(errorMessage, color = Color(0xFFE94560), fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    var expanded by remember { mutableStateOf(false) }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedPaceMode,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(paceModeLabel, color = Color.White.copy(alpha = 0.7f)) },
                            trailingIcon = {
                                IconButton(onClick = { expanded = !expanded }) {
                                    Icon(Icons.Default.ArrowDropDown, null, tint = Color.White)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFE94560),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                cursorColor = Color(0xFFE94560)
                            )
                        )

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = Color(0xFF16213E)
                        ) {
                            paceModes.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(mode, color = Color.White) },
                                    onClick = {
                                        selectedPaceMode = mode
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val result = calculatePace()
                    paceResult = result
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE94560), contentColor = Color.White)
            ) {
                Icon(Icons.Default.Calculate, null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(hitungPaceText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (paceResult != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F3460).copy(alpha = 0.9f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(hasilPaceText, fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f), letterSpacing = 2.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        val animatedPace by animateFloatAsState(
                            targetValue = paceResult?.toFloat() ?: 0f,
                            animationSpec = tween(1000, easing = FastOutSlowInEasing),
                            label = "pace"
                        )

                        Text(
                            text = formatPace(animatedPace.toDouble()),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE94560)
                        )
                        Text("min / km", fontSize = 14.sp, color = Color.White.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFE94560).copy(alpha = 0.2f)
                        ) {
                            Text(selectedPaceMode, fontSize = 13.sp, color = Color(0xFFE94560), modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { shareResult(context, paceResult!!) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF533483), contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Share, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(shareText)
                        }
                    }
                }
            }
        }
    }
}