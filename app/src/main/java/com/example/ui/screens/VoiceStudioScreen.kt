package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.ClonedVoice
import com.example.ui.theme.*
import com.example.viewmodel.OrchestratorViewModel
import kotlinx.coroutines.delay
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceStudioTab(viewModel: OrchestratorViewModel) {
    val voicePitch by viewModel.voicePitch.collectAsState()
    val voiceSpeed by viewModel.voiceSpeed.collectAsState()
    val voiceEcho by viewModel.voiceEcho.collectAsState()
    val voiceNoiseSuppression by viewModel.voiceNoiseSuppression.collectAsState()
    val activeVocalPreset by viewModel.activeVocalPreset.collectAsState()
    val isVoiceChangerActive by viewModel.isVoiceChangerActive.collectAsState()
    
    val voiceCloneProfiles by viewModel.voiceCloneProfiles.collectAsState()
    val selectedCloneProfile by viewModel.selectedCloneProfile.collectAsState()
    val cloneStatusText by viewModel.cloneStatusText.collectAsState()
    val cloneProgress by viewModel.cloneProgress.collectAsState()
    val cloneTargetText by viewModel.cloneTargetText.collectAsState()
    val voiceLogLines by viewModel.voiceLogLines.collectAsState()

    var showCloneDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("voice_studio_screen")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER BANNER ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(CyberCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Audio Studio",
                            tint = CyberCyan,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "VOICE INTELLIGENCE STUDIO",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Real-time acoustic warping & professional voice cloner node.",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                    }
                }
            }
        }

        // --- SECTION A: REAL-TIME VOICE CHANGER ---
        item {
            Text(
                text = "REAL-TIME VOICE WARP CHANGER",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        // Preset row
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = listOf("Natural Narrator", "Sub-Zero Warden", "Helium Pixie", "Retro Synth Robot", "Deep Cinema Bass")
                presets.forEach { preset ->
                    val active = activeVocalPreset == preset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) CyberCyan else DeepSlateCard)
                            .border(1.dp, if (active) CyberCyan else CosmicPurple.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable { viewModel.setVocalPreset(preset) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = preset,
                            color = if (active) SpaceNavy else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Monitor Waveform and Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, CosmicPurple.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Oscilloscope Canvas Visualizer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SpaceNavy)
                            .border(1.dp, CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        OscilloscopeWaveform(isActive = isVoiceChangerActive)
                        
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isVoiceChangerActive) SuccessGreen else ErrorRed)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isVoiceChangerActive) "LIVE MONITOR ACTIVE" else "LIVE MONITOR STANDBY",
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextGray
                            )
                        }

                        // CodecInfo bottom left overlay
                        Text(
                            text = "Latency: <11ms | PCM 96kHz 32b",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextGray.copy(alpha = 0.7f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Controls Sliders
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Pitch Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Vocal Pitch Level", fontSize = 11.sp, color = Color.White)
                                Text(String.format("%.2fx", voicePitch), fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = voicePitch,
                                onValueChange = { viewModel.setVoicePitch(it) },
                                valueRange = 0.4f..2.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CyberCyan,
                                    activeTrackColor = CyberCyan,
                                    inactiveTrackColor = SpaceNavy
                                ),
                                modifier = Modifier.testTag("pitch_slider")
                            )
                        }

                        // Speed Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Acoustic Speed Meter", fontSize = 11.sp, color = Color.White)
                                Text(String.format("%.2fx", voiceSpeed), fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = voiceSpeed,
                                onValueChange = { viewModel.setVoiceSpeed(it) },
                                valueRange = 0.5f..1.8f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CyberCyan,
                                    activeTrackColor = CyberCyan,
                                    inactiveTrackColor = SpaceNavy
                                ),
                                modifier = Modifier.testTag("speed_slider")
                            )
                        }

                        // Echo slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Reverb & Echo Resonance", fontSize = 11.sp, color = Color.White)
                                Text(String.format("%.0f%%", voiceEcho * 100), fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = voiceEcho,
                                onValueChange = { viewModel.setVoiceEcho(it) },
                                valueRange = 0.0f..0.8f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CyberCyan,
                                    activeTrackColor = CyberCyan,
                                    inactiveTrackColor = SpaceNavy
                                ),
                                modifier = Modifier.testTag("echo_slider")
                            )
                        }

                        // Noise Suppression Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SpaceNavy)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.FilterHdr, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("High-entropy Noise Floor Suppression", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Eliminates persistent background environmental hiss", fontSize = 9.sp, color = TextGray)
                                }
                            }
                            Switch(
                                checked = voiceNoiseSuppression,
                                onCheckedChange = { viewModel.setVoiceNoiseSuppression(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SpaceNavy,
                                    checkedTrackColor = CyberCyan
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Live mic toggle button
                    Button(
                        onClick = { viewModel.toggleVoiceChanger() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isVoiceChangerActive) ErrorRed else CyberCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("toggle_voice_changer_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isVoiceChangerActive) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = null,
                            tint = if (isVoiceChangerActive) Color.White else SpaceNavy
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isVoiceChangerActive) "SHUTDOWN LIVE MONITOR FEED" else "STREAM WORKSTATION THROUGH MIC",
                            color = if (isVoiceChangerActive) Color.White else SpaceNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // --- SECTION B: VOICE CLONER CELL ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NEURAL VOICE CLONE DIRECTORY",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                    letterSpacing = 1.sp
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberCyan.copy(alpha = 0.15f))
                        .clickable { showCloneDialog = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SPAWN NEW CLONE", color = CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Profile Selection Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                voiceCloneProfiles.forEach { profile ->
                    val isSelected = selectedCloneProfile?.id == profile.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectCloneProfile(profile) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) SpaceNavy else DeepSlateCard
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) CyberCyan else CosmicPurple.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (profile.gender == "MALE") Icons.Default.RecordVoiceOver else Icons.Default.Hearing,
                                        contentDescription = null,
                                        tint = if (isSelected) CyberCyan else TextGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = profile.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                // Accuracy badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (profile.accuracy >= 0.95f) SuccessGreen.copy(alpha = 0.2f) else ElectricGold.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = String.format("Accuracy: %.1f%%", profile.accuracy * 100),
                                        color = if (profile.accuracy >= 0.95f) SuccessGreen else ElectricGold,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Notes: ${profile.voiceNotes} • Duration: ${profile.sampleDurationSeconds}s",
                                fontSize = 10.sp,
                                color = TextGray
                            )
                        }
                    }
                }
            }
        }

        // Selected Clone Speech Synthesizer Workspace
        if (selectedCloneProfile != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, CosmicPurple.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.RecordVoiceOver, contentDescription = null, tint = CosmicPurple, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SYNTHESIZE SPEECH USING: ${selectedCloneProfile?.name}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = cloneTargetText,
                            onValueChange = { viewModel.updateCloneTargetText(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clone_text_input"),
                            placeholder = { Text("What sentences should this cloned profile voice speak?", fontSize = 12.sp) },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CosmicPurple.copy(alpha = 0.5f),
                                focusedContainerColor = SpaceNavy,
                                unfocusedContainerColor = SpaceNavy
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.triggerClonedVoiceSynthesis() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("synthesize_clone_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Audiotrack, contentDescription = null, tint = SpaceNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("COMPILE PHONETIC SPEECH", color = SpaceNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        if (voiceLogLines.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Console Stream
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SpaceNavy)
                                    .border(1.dp, CosmicPurple.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp)
                            ) {
                                voiceLogLines.forEach { line ->
                                    Text(
                                        text = line,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        color = if (line.contains("🌟") || line.contains("SUCCESS")) SuccessGreen else textLogColor(line)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG FOR SPAWNING VOICE CLONE ---
    if (showCloneDialog) {
        var cloneName by remember { mutableStateOf("") }
        var cloneGender by remember { mutableStateOf("NEUTRAL") }
        var cloneNotes by remember { mutableStateOf("") }
        var isRecording by remember { mutableStateOf(false) }
        var recordSecond by remember { mutableStateOf(0) }

        LaunchedEffect(isRecording) {
            if (isRecording) {
                recordSecond = 0
                while (recordSecond < 10) {
                    delay(1000)
                    recordSecond += 1
                }
                isRecording = false
            }
        }

        AlertDialog(
            onDismissRequest = { if (cloneProgress == 0f) showCloneDialog = false },
            containerColor = DeepSlateCard,
            title = {
                Text(
                    text = "Neural Vocal Fingerprint Recorder",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Say something in your natural voice. We will capture a 10s audio sample and extract formants, harmonics, and vocal pitch timbre.",
                        fontSize = 11.sp,
                        color = TextGray
                    )

                    OutlinedTextField(
                        value = cloneName,
                        onValueChange = { cloneName = it },
                        label = { Text("Profile Nickname") },
                        modifier = Modifier.fillMaxWidth().testTag("clone_name_field"),
                        textStyle = TextStyle(color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CosmicPurple.copy(alpha = 0.5f),
                            focusedContainerColor = SpaceNavy,
                            unfocusedContainerColor = SpaceNavy
                        )
                    )

                    Column {
                        Text("Vocal Gender Classification", fontSize = 10.sp, color = TextGray)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val genders = listOf("MALE", "FEMALE", "NEUTRAL")
                            genders.forEach { gender ->
                                val active = cloneGender == gender
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (active) CyberCyan else SpaceNavy)
                                        .border(1.dp, if (active) CyberCyan else CosmicPurple.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                        .clickable { cloneGender = gender }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = gender,
                                        fontSize = 10.sp,
                                        color = if (active) SpaceNavy else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = cloneNotes,
                        onValueChange = { cloneNotes = it },
                        label = { Text("Acoustic Timbre Description") },
                        placeholder = { Text("e.g. raspy, warm, deep, crisp") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CosmicPurple.copy(alpha = 0.5f),
                            focusedContainerColor = SpaceNavy,
                            unfocusedContainerColor = SpaceNavy
                        )
                    )

                    // Recording button and status
                    if (cloneProgress > 0f) {
                        Column {
                            LinearProgressIndicator(
                                progress = { cloneProgress },
                                modifier = Modifier.fillMaxWidth(),
                                color = CyberCyan,
                                trackColor = SpaceNavy
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = cloneStatusText,
                                fontSize = 10.sp,
                                color = CyberCyan,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    } else if (isRecording) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SpaceNavy)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(ErrorRed)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "STREAMING MICROPHONE: 0:0${recordSecond} / 0:10",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { isRecording = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Mic, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RECORD MIC SAMPLE (10S)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.triggerVoiceCloneRecord(cloneName, cloneGender, cloneNotes)
                        // inside viewModel callback, showCloneDialog will clear or we can dismiss after some time
                        showCloneDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    enabled = (cloneName.isNotBlank() && !isRecording && cloneProgress == 0f),
                    modifier = Modifier.testTag("compile_fingerprint_btn")
                ) {
                    Text("COMPILE CLONE", color = SpaceNavy)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCloneDialog = false },
                    enabled = (cloneProgress == 0f && !isRecording)
                ) {
                    Text("ABORT", color = TextGray)
                }
            }
        )
    }
}

@Composable
fun OscilloscopeWaveform(isActive: Boolean) {
    val transition = rememberInfiniteTransition(label = "osci")
    val phaseOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val midY = height / 2f

        val path = Path()
        val path2 = Path()

        val pointsCount = 100
        val scale = if (isActive) 1.2f else 0.15f

        for (i in 0..pointsCount) {
            val progress = i.toFloat() / pointsCount
            val x = progress * width
            
            // Apply gaussian-like window envelope to damp ends of the oscilloscope
            val envelope = sin(progress * Math.PI.toFloat())
            
            val y1 = midY + (sin(progress * 5f * Math.PI.toFloat() + phaseOffset) * 24f * scale * envelope).toFloat()
            val y2 = midY + (sin(progress * 7.5f * Math.PI.toFloat() - phaseOffset * 1.5f) * 15f * scale * envelope).toFloat()

            if (i == 0) {
                path.moveTo(x, y1)
                path2.moveTo(x, y2)
            } else {
                path.lineTo(x, y1)
                path2.lineTo(x, y2)
            }
        }

        // Draw primary grid lines for cool sci-fi osci feel
        val gridLines = 5
        for (g in 1 until gridLines) {
            val xGrid = (width / gridLines) * g
            drawLine(
                color = CyberCyan.copy(alpha = 0.08f),
                start = Offset(xGrid, 0f),
                end = Offset(xGrid, height),
                strokeWidth = 1f
            )
            val yGrid = (height / gridLines) * g
            drawLine(
                color = CyberCyan.copy(alpha = 0.08f),
                start = Offset(0f, yGrid),
                end = Offset(width, yGrid),
                strokeWidth = 1f
            )
        }

        drawPath(
            path = path,
            color = CyberCyan.copy(alpha = if (isActive) 0.9f else 0.5f),
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )

        drawPath(
            path = path2,
            color = CosmicPurple.copy(alpha = if (isActive) 0.6f else 0.3f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }
}

fun textLogColor(line: String): Color {
    return when {
        line.contains("🎙️") || line.contains("DIRECTIVE") -> CyberCyan
        line.contains("Running") || line.contains("Allocating") -> ElectricGold
        else -> TextGray
    }
}
