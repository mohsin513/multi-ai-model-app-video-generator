package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.GenerativePhoto
import com.example.ui.theme.*
import com.example.viewmodel.OrchestratorViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoStudioTab(viewModel: OrchestratorViewModel) {
    val photoPrompt by viewModel.photoPrompt.collectAsState()
    val photoStylePreset by viewModel.photoStylePreset.collectAsState()
    val photoAspectRatio by viewModel.photoAspectRatio.collectAsState()
    val photoGenEngine by viewModel.photoGenEngine.collectAsState()
    val photoGenProgress by viewModel.photoGenProgress.collectAsState()
    val photoGenStatus by viewModel.photoGenStatus.collectAsState()
    val isPhotoProcessing by viewModel.isPhotoProcessing.collectAsState()
    val photoLogLines by viewModel.photoLogLines.collectAsState()
    
    val generativePhotos by viewModel.generativePhotos.collectAsState()
    val selectedEditingPhoto by viewModel.selectedEditingPhoto.collectAsState()

    // If a photo is selected for editing, show the advanced Interactive editor workspace
    if (selectedEditingPhoto != null) {
        InteractivePhotoEditor(
            photo = selectedEditingPhoto!!,
            onDismiss = { viewModel.selectEditingPhoto(null) },
            onSave = { viewModel.savePhotoEdits() },
            onUpdateAttributes = { b, c, s, bl, h, f, st ->
                viewModel.updatePhotoEditingAttributes(b, c, s, bl, h, f, st)
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("photo_studio_screen")
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- HEADER TITLE ---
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
                            .background(CosmicPurple.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Photo Studio",
                            tint = CosmicPurple,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "IMAGE SYNTHESIS & EDITOR",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Deploy advanced generative imagery and dynamic edits.",
                            fontSize = 11.sp,
                            color = TextGray
                        )
                    }
                }
            }

            // --- GENERATIVE MAKER WORKSPACE ---
            Text(
                text = "SPAWN NEW VISUAL MATRIX",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan,
                letterSpacing = 1.sp
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, CosmicPurple.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Prompt Input
                    OutlinedTextField(
                        value = photoPrompt,
                        onValueChange = { viewModel.updatePhotoPrompt(it) },
                        label = { Text("Photographic Latent Prompt", fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("photo_prompt_field"),
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CosmicPurple.copy(alpha = 0.4f),
                            focusedContainerColor = SpaceNavy,
                            unfocusedContainerColor = SpaceNavy
                        )
                    )

                    // Styles Presets
                    Column {
                        Text("Visual Artstyle Preset", fontSize = 11.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val styles = listOf("Cinematic 3D Render", "Neon Cyberpunk", "Vector Minimalist", "Surreal Cosmos", "Thermal Glitch")
                            styles.forEach { style ->
                                val active = photoStylePreset == style
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (active) CosmicPurple else SpaceNavy)
                                        .border(1.dp, if (active) CosmicPurple else CosmicPurple.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                        .clickable { viewModel.updatePhotoStylePreset(style) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = style,
                                        fontSize = 10.sp,
                                        color = if (active) Color.White else TextGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Engine Selection
                    Column {
                        Text("Diffusion Model Engine Core", fontSize = 11.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val engines = listOf("Midjourney v6 Alpha", "DALL-E 3 Astro", "Stable Diffusion XL")
                            engines.forEach { engine ->
                                val active = photoGenEngine == engine
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (active) CyberCyan else SpaceNavy)
                                        .border(1.dp, if (active) CyberCyan else CosmicPurple.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                        .clickable { viewModel.updatePhotoGenEngine(engine) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = engine,
                                        fontSize = 9.sp,
                                        color = if (active) SpaceNavy else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Aspect Ratio
                    Column {
                        Text("Aspect Frame Ratio", fontSize = 11.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val ratios = listOf("1:1", "16:9", "9:16", "4:3")
                            ratios.forEach { ratio ->
                                val active = photoAspectRatio == ratio
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (active) CyberCyan.copy(alpha = 0.2f) else SpaceNavy)
                                        .border(1.dp, if (active) CyberCyan else CosmicPurple.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                        .clickable { viewModel.updatePhotoAspectRatio(ratio) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (ratio) {
                                                "1:1" -> Icons.Default.CropSquare
                                                "16:9" -> Icons.Default.Crop169
                                                "9:16" -> Icons.Default.CropPortrait
                                                else -> Icons.Default.Crop32
                                            },
                                            contentDescription = null,
                                            tint = if (active) CyberCyan else TextGray,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = ratio,
                                            fontSize = 10.sp,
                                            color = if (active) CyberCyan else Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Spawn Button
                    Button(
                        onClick = { viewModel.triggerPhotoGeneration() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("trigger_photo_gen_btn"),
                        shape = RoundedCornerShape(10.dp),
                        enabled = photoPrompt.isNotBlank() && !isPhotoProcessing
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = SpaceNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SPAWN VISUAL RECONSTRUCTION", color = SpaceNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // Processing overlay if active
                    if (isPhotoProcessing || photoGenProgress > 0f) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SpaceNavy),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = photoGenStatus, color = CyberCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text(text = String.format("%.0f%%", photoGenProgress * 100), color = CyberCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                                LinearProgressIndicator(
                                    progress = { photoGenProgress },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = CyberCyan,
                                    trackColor = SpaceNavy
                                )
                                
                                // Logs Terminal
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Black.copy(alpha = 0.4f))
                                        .verticalScroll(rememberScrollState())
                                        .padding(8.dp)
                                ) {
                                    photoLogLines.forEach { line ->
                                        Text(
                                            text = line,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            color = if (line.contains("🌟") || line.contains("SUCCESS")) SuccessGreen else TextGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- PHOTO GALLERY CELL DIRECTORY ---
            Text(
                text = "SYNTHESIZED RENDERS & DESIGN BOARDS",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (generativePhotos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepSlateCard),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No visual assets rendered in local cache.", color = TextGray, fontSize = 12.sp)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    generativePhotos.forEach { photo ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                            border = BorderStroke(1.dp, CosmicPurple.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // procedural preview container!
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(SpaceNavy)
                                    ) {
                                        ProceduralArtifactCanvas(photo = photo, modifier = Modifier.fillMaxSize())
                                    }

                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = photo.style.uppercase() + " PORTAL",
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = photo.title,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2
                                        )
                                        Text(
                                            text = "Dim: HD ${photo.aspectRatio} • Engine: ${photo.engine}",
                                            fontSize = 9.sp,
                                            color = TextGray
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Edit Button
                                            Button(
                                                onClick = { viewModel.selectEditingPhoto(photo) },
                                                colors = ButtonDefaults.buttonColors(containerColor = CosmicPurple),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.height(28.dp).testTag("edit_photo_${photo.id}")
                                            ) {
                                                Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("OPEN EDITOR WORKSPACE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }

                                            // Delete icon
                                            IconButton(
                                                onClick = { viewModel.deletePhoto(photo.id) },
                                                modifier = Modifier.size(28.dp).testTag("delete_photo_${photo.id}")
                                            ) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProceduralArtifactCanvas(photo: GenerativePhoto, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Background styled base gradient
        val backgroundGradient = when (photo.style) {
            "Neon Cyberpunk" -> Brush.radialGradient(listOf(Color(0xFF7303c0), SpaceNavy), center = Offset(w/2f, h/2f), radius = w)
            "Vector Minimalist" -> Brush.radialGradient(listOf(Color(0xFF00b4db), SpaceNavy), center = Offset(w/3f, h/3f), radius = w)
            "Thermal Glitch" -> Brush.radialGradient(listOf(Color(0xFFF12711), Color(0xFFf5af19)), center = Offset(w/2f, h/2f), radius = w)
            else -> Brush.radialGradient(listOf(CosmicPurple.copy(alpha = 0.8f), SpaceNavy), center = Offset(w/2f, h/2f), radius = w)
        }

        drawRect(brush = backgroundGradient)

        // Draw grids
        val step = w / 4f
        for (i in 1..3) {
            val offset = i * step
            drawLine(Color.White.copy(alpha = 0.05f), Offset(offset, 0f), Offset(offset, h))
            drawLine(Color.White.copy(alpha = 0.05f), Offset(0f, offset), Offset(w, offset))
        }

        // Draw centered geometry representing seed
        val seedHash = photo.id.hashCode()
        val shapeType = seedHash % 3
        val center = Offset(w / 2f, h / 2f)

        // ColorMatrix or overlay calculations corresponding to live edits!!
        val contentColor = when {
            photo.filterShader == "Cyan Matrix Glow" -> Color(0xFF00FFCC)
            photo.filterShader == "Infrared Thermal" -> Color(0xFFFF3366)
            photo.filterShader == "Monochrome Noir" -> Color.White
            else -> CyberCyan
        }

        // Render abstract elements representing neural imagery
        when (shapeType) {
            0 -> {
                // Spherical quantum net
                drawCircle(
                    color = contentColor.copy(alpha = 0.5f),
                    radius = w * 0.3f,
                    center = center,
                    style = Stroke(width = 3f)
                )
                // orbit ring
                drawOval(
                    color = contentColor,
                    topLeft = Offset(w * 0.1f, h * 0.35f),
                    size = Size(w * 0.8f, h * 0.3f),
                    style = Stroke(width = 2f)
                )
            }
            1 -> {
                // tech triangles
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.2f)
                    lineTo(w * 0.8f, h * 0.75f)
                    lineTo(w * 0.2f, h * 0.75f)
                    close()
                }
                drawPath(path, color = contentColor.copy(alpha = 0.3f))
                drawPath(path, color = contentColor, style = Stroke(width = 3f))
            }
            else -> {
                // dimensional portals
                drawRect(
                    color = contentColor.copy(alpha = 0.2f),
                    topLeft = Offset(w * 0.25f, h * 0.25f),
                    size = Size(w * 0.5f, h * 0.5f)
                )
                drawRect(
                    color = contentColor,
                    topLeft = Offset(w * 0.25f, h * 0.25f),
                    size = Size(w * 0.5f, h * 0.5f),
                    style = Stroke(width = 4f)
                )
                // tiny dots inside
                drawCircle(color = Color.White, radius = 5f, center = center)
            }
        }

        // Apply hue/brightness/contrast visual shading indicators
        if (photo.brightness != 0f || photo.contrast != 0f) {
            val alphaMod = ((photo.brightness + 100f) / 200f).coerceIn(0f, 1f)
            drawRect(
                color = Color.White.copy(alpha = alphaMod * 0.2f),
                topLeft = Offset.Zero,
                size = size,
                blendMode = BlendMode.Overlay
            )
        }
        
        if (photo.saturation < 0f) {
            // make desaturated look-alike with gray tint
            drawRect(
                color = Color.Gray.copy(alpha = (-photo.saturation / 100f).coerceIn(0f, 0.5f)),
                topLeft = Offset.Zero,
                size = size,
                blendMode = BlendMode.Hue
            )
        }

        // Custom Overlay Sticker Text
        if (photo.stickerText.isNotBlank()) {
            // Draw a neat label representing Sticker
            drawRoundRect(
                color = Color.Yellow,
                topLeft = Offset(w * 0.1f, h * 0.08f),
                size = Size(w * 0.8f, h * 0.16f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

// Advanced editor workspace layout
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractivePhotoEditor(
    photo: GenerativePhoto,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onUpdateAttributes: (brightness: Float, contrast: Float, saturation: Float, blur: Float, hueRotation: Float, filterShader: String, stickerText: String) -> Unit
) {
    var brightness by remember { mutableStateOf(photo.brightness) }
    var contrast by remember { mutableStateOf(photo.contrast) }
    var saturation by remember { mutableStateOf(photo.saturation) }
    var blurVal by remember { mutableStateOf(photo.blur) }
    var hueVal by remember { mutableStateOf(photo.hueRotation) }
    var selectedShader by remember { mutableStateOf(photo.filterShader) }
    var overlayText by remember { mutableStateOf(photo.stickerText) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("interactive_editor_workspace")
            .background(SpaceNavy)
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Toolbar Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            Text(
                text = "COSMIC COLOR GRADING PIPELINE",
                fontSize = 11.sp,
                color = CyberCyan,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                modifier = Modifier.height(30.dp).testTag("save_edits_button"),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("SAVE CODES", color = SpaceNavy, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        // Master Preview Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(DeepSlateCard)
                .border(2.dp, CosmicPurple.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Draw real-time updating procedurals
            ProceduralArtifactCanvas(
                photo = photo,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                // our canvas actually reads photo properties which are bound to edit states in real-time
            )

            // Canvas decorative camera grid
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cornerSz = 20f
                val strokeW = 4f
                val cornerCol = CyberCyan.copy(alpha = 0.6f)
                
                // Top-left corner brackets
                drawLine(cornerCol, Offset(16f, 16f), Offset(16f + cornerSz, 16f), strokeWidth = strokeW)
                drawLine(cornerCol, Offset(16f, 16f), Offset(16f, 16f + cornerSz), strokeWidth = strokeW)

                // Top-right
                drawLine(cornerCol, Offset(w - 16f - cornerSz, 16f), Offset(w - 16f, 16f), strokeWidth = strokeW)
                drawLine(cornerCol, Offset(w - 16f, 16f), Offset(w - 16f, 16f + cornerSz), strokeWidth = strokeW)

                // Bottom-left
                drawLine(cornerCol, Offset(16f, h - 16f), Offset(16f, h - 16f - cornerSz), strokeWidth = strokeW)
                drawLine(cornerCol, Offset(16f, h - 16f), Offset(16f + cornerSz, h - 16f), strokeWidth = strokeW)

                // Bottom-right
                drawLine(cornerCol, Offset(w - 16f, h - 16f), Offset(w - 16f - cornerSz, h - 16f), strokeWidth = strokeW)
                drawLine(cornerCol, Offset(w - 16f, h - 16f), Offset(w - 16f, h - 16f - cornerSz), strokeWidth = strokeW)
            }

            // Real-time HUD stats
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(8.dp)
            ) {
                Text("HISTOGRAM SATURATION: ${(saturation + 100f).toInt()}%", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                Text("HUE ROTATION MATRIX: ${hueVal.toInt()} DEG", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = CyberCyan)
                Text("FILTER: $selectedShader", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = ElectricGold)
            }

            // Render visual sticker overlay if set
            if (overlayText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Yellow)
                        .border(2.dp, Color.Black, RoundedCornerShape(6.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = overlayText.uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Sliders & Filters Drawer
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, CosmicPurple.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Filter Shaders list
                Column {
                    Text("GLITCH & TECH SHADERS", fontSize = 10.sp, color = TextGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val shaders = listOf("None", "Cyan Matrix Glow", "Infrared Thermal", "Monochrome Noir")
                        shaders.forEach { shader ->
                            val active = selectedShader == shader
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (active) CyberCyan else SpaceNavy)
                                    .border(1.dp, if (active) CyberCyan else CosmicPurple.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .clickable {
                                        selectedShader = shader
                                        onUpdateAttributes(brightness, contrast, saturation, blurVal, hueVal, shader, overlayText)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = shader,
                                    fontSize = 9.sp,
                                    color = if (active) SpaceNavy else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Brightness Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Matrix Brightness Exposure", fontSize = 11.sp, color = Color.White)
                        Text(String.format("%+.0f", brightness), fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it
                            onUpdateAttributes(brightness, contrast, saturation, blurVal, hueVal, selectedShader, overlayText)
                        },
                        valueRange = -100f..100f,
                        colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan, inactiveTrackColor = SpaceNavy),
                        modifier = Modifier.testTag("brightness_slider")
                    )
                }

                // Saturation Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Color.Green
                        Text("Chroma Saturation Multiplier", fontSize = 11.sp, color = Color.White)
                        Text(String.format("%+.0f", saturation), fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = saturation,
                        onValueChange = {
                            saturation = it
                            onUpdateAttributes(brightness, contrast, saturation, blurVal, hueVal, selectedShader, overlayText)
                        },
                        valueRange = -100f..100f,
                        colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan, inactiveTrackColor = SpaceNavy),
                        modifier = Modifier.testTag("saturation_slider")
                    )
                }

                // Hue Rotation Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Aesthetic Color Spectrum Rotation", fontSize = 11.sp, color = Color.White)
                        Text("${hueVal.toInt()}°", fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = hueVal,
                        onValueChange = {
                            hueVal = it
                            onUpdateAttributes(brightness, contrast, saturation, blurVal, hueVal, selectedShader, overlayText)
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan, inactiveTrackColor = SpaceNavy)
                    )
                }

                // Overlay stickers text field
                OutlinedTextField(
                    value = overlayText,
                    onValueChange = {
                        overlayText = it
                        onUpdateAttributes(brightness, contrast, saturation, blurVal, hueVal, selectedShader, overlayText)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("overlay_text_field"),
                    label = { Text("Cyber Sticker Label Overlay", fontSize = 11.sp) },
                    textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CosmicPurple.copy(alpha = 0.4f),
                        focusedContainerColor = SpaceNavy,
                        unfocusedContainerColor = SpaceNavy
                    )
                )
            }
        }
    }
}
