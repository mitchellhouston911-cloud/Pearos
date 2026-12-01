package com.example.pearos.ui.apps

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint as AndroidPaint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PearBlue
import com.example.ui.theme.PearEmerald
import com.example.ui.theme.PearLightOnSurface
import com.example.ui.theme.PearLightSecondaryText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

@Composable
fun PaintAppContent(
    onSaveBitmap: (Bitmap, (Boolean) -> Unit) -> Unit
) {
    val palette = remember {
        listOf(
            Color(0xFF0071E3),
            Color(0xFF1D1D1F),
            Color(0xFFFF3B30),
            Color(0xFF34C759),
            Color(0xFFFF9500),
            Color(0xFFAF52DE)
        )
    }
    var selectedColor by remember { mutableStateOf(palette.first()) }
    var brushSize by remember { mutableFloatStateOf(12f) }
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }
    var canvasWidth by remember { mutableIntStateOf(660) }
    var canvasHeight by remember { mutableIntStateOf(660) }
    var statusText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(selectedColor, brushSize) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                canvasWidth = size.width
                                canvasHeight = size.height
                                activePoints.clear()
                                activePoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints.add(change.position)
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    strokes.add(
                                        DrawStroke(
                                            points = activePoints.toList(),
                                            color = selectedColor,
                                            width = brushSize
                                        )
                                    )
                                    activePoints.clear()
                                }
                            },
                            onDragCancel = { activePoints.clear() }
                        )
                    }
            ) {
                drawRect(Color.White)
                strokes.forEach { stroke ->
                    drawStrokePath(stroke.points, stroke.color, stroke.width)
                }
                if (activePoints.isNotEmpty()) {
                    drawStrokePath(activePoints, selectedColor, brushSize)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            palette.forEach { color ->
                val isSelected = color == selectedColor
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) PearLightOnSurface else Color.White,
                            shape = CircleShape
                        )
                        .clickable { selectedColor = color }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("Brush size: ${brushSize.toInt()}px", style = MaterialTheme.typography.labelMedium, color = PearLightSecondaryText)
        Slider(
            value = brushSize,
            onValueChange = { brushSize = it },
            valueRange = 4f..32f
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    strokes.clear()
                    activePoints.clear()
                    statusText = ""
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Clear")
            }
            Button(
                onClick = {
                    val bmp = renderStrokesToBitmap(
                        strokes = strokes.toList(),
                        sourceW = canvasWidth.coerceAtLeast(1),
                        sourceH = canvasHeight.coerceAtLeast(1)
                    )
                    onSaveBitmap(bmp) { ok ->
                        statusText = if (ok) "Saved to PearOS Photos!" else "Could not save drawing"
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Save to Photos")
            }
        }
        if (statusText.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(statusText, color = PearBlue, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStrokePath(
    points: List<Offset>,
    color: Color,
    width: Float
) {
    if (points.size == 1) {
        drawCircle(color = color, radius = width / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun renderStrokesToBitmap(
    strokes: List<DrawStroke>,
    sourceW: Int,
    sourceH: Int
): Bitmap {
    val outSize = 720
    val bitmap = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val scaleX = outSize.toFloat() / sourceW
    val scaleY = outSize.toFloat() / sourceH

    strokes.forEach { stroke ->
        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = stroke.color.toArgb()
            strokeWidth = stroke.width * scaleX
            style = AndroidPaint.Style.STROKE
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }
        if (stroke.points.size == 1) {
            paint.style = AndroidPaint.Style.FILL
            canvas.drawCircle(
                stroke.points.first().x * scaleX,
                stroke.points.first().y * scaleY,
                (stroke.width * scaleX) / 2f,
                paint
            )
        } else if (stroke.points.size > 1) {
            val path = android.graphics.Path().apply {
                moveTo(stroke.points.first().x * scaleX, stroke.points.first().y * scaleY)
                for (i in 1 until stroke.points.size) {
                    lineTo(stroke.points[i].x * scaleX, stroke.points[i].y * scaleY)
                }
            }
            canvas.drawPath(path, paint)
        }
    }
    return bitmap
}

@Composable
fun PhotosAppContent(
    savedPhotoPaths: List<String>,
    onSaveImportedBitmap: (Bitmap, (Boolean) -> Unit) -> Unit,
    onDeletePhoto: (String) -> Unit
) {
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()?.let { bmp ->
                onSaveImportedBitmap(bmp) {}
            }
        }
    }

    val sampleColors = remember {
        listOf(
            Color(0xFFFC3C44),
            Color(0xFFFF9500),
            Color(0xFFFFCC00),
            Color(0xFF34C759),
            Color(0xFF0A84FF),
            Color(0xFFBF5AF2)
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "${savedPhotoPaths.size} saved photos",
                style = MaterialTheme.typography.bodyMedium,
                color = PearLightSecondaryText
            )
            Button(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Pick Photo")
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(savedPhotoPaths, key = { it }) { path ->
                SavedPhotoTile(path = path, onDelete = { onDeletePhoto(path) })
            }
            items(sampleColors) { color ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun SavedPhotoTile(
    path: String,
    onDelete: () -> Unit
) {
    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val f = File(path)
                if (f.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
            }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE5E5EA))
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap!!,
                contentDescription = "Saved photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Surface(
            onClick = onDelete,
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete photo",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

private enum class SnakeDir(val dx: Int, val dy: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0)
}

@Composable
fun SnakeGameAppContent(
    highScore: Int,
    onNewHighScore: (Int) -> Unit
) {
    val gridSize = 15
    var snake by remember { mutableStateOf(listOf(7 to 7, 6 to 7, 5 to 7)) }
    var dir by remember { mutableStateOf(SnakeDir.RIGHT) }
    var food by remember { mutableStateOf(11 to 7) }
    var score by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }

    fun resetGame() {
        snake = listOf(7 to 7, 6 to 7, 5 to 7)
        dir = SnakeDir.RIGHT
        food = 11 to 7
        score = 0
        gameOver = false
        running = true
    }

    LaunchedEffect(running) {
        while (running) {
            delay(150L)
            val head = snake.first()
            val next = (head.first + dir.dx) to (head.second + dir.dy)
            if (next.first !in 0 until gridSize ||
                next.second !in 0 until gridSize ||
                snake.contains(next)
            ) {
                running = false
                gameOver = true
                onNewHighScore(score)
                break
            }
            val ate = next == food
            val updated = listOf(next) + if (ate) snake else snake.dropLast(1)
            snake = updated
            if (ate) {
                score += 10
                onNewHighScore(score)
                var candidate: Pair<Int, Int>
                do {
                    candidate = Random.nextInt(gridSize) to Random.nextInt(gridSize)
                } while (updated.contains(candidate))
                food = candidate
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Text("Score: $score", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Best: ${maxOf(highScore, score)}", style = MaterialTheme.typography.titleMedium, color = PearBlue)
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .pointerInput(dir) {
                    detectDragGestures { _, dragAmount ->
                        if (abs(dragAmount.x) > abs(dragAmount.y)) {
                            if (dragAmount.x > 16 && dir != SnakeDir.LEFT) dir = SnakeDir.RIGHT
                            else if (dragAmount.x < -16 && dir != SnakeDir.RIGHT) dir = SnakeDir.LEFT
                        } else {
                            if (dragAmount.y > 16 && dir != SnakeDir.UP) dir = SnakeDir.DOWN
                            else if (dragAmount.y < -16 && dir != SnakeDir.DOWN) dir = SnakeDir.UP
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellW = size.width / gridSize
                val cellH = size.height / gridSize
                snake.forEachIndexed { idx, seg ->
                    drawRect(
                        color = if (idx == 0) PearEmerald else PearEmerald.copy(alpha = 0.8f),
                        topLeft = Offset(seg.first * cellW + 2f, seg.second * cellH + 2f),
                        size = Size(cellW - 4f, cellH - 4f)
                    )
                }
                drawCircle(
                    color = Color(0xFFFF375F),
                    radius = (minOf(cellW, cellH) * 0.4f),
                    center = Offset((food.first + 0.5f) * cellW, (food.second + 0.5f) * cellH)
                )
            }
            if (gameOver) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text("Game Over", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text("Score: $score", color = PearEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = { if (dir != SnakeDir.DOWN) dir = SnakeDir.UP },
                modifier = Modifier.size(52.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Button(
                    onClick = { if (dir != SnakeDir.RIGHT) dir = SnakeDir.LEFT },
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Left")
                }
                Button(
                    onClick = { if (dir != SnakeDir.LEFT) dir = SnakeDir.RIGHT },
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Right")
                }
            }
            Button(
                onClick = { if (dir != SnakeDir.UP) dir = SnakeDir.DOWN },
                modifier = Modifier.size(52.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Down")
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { resetGame() },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(if (running) "Restart" else "Start Game")
        }
    }
}

@Composable
fun ClockAppContent(
    currentTimeText: String,
    region: String
) {
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<String>() }

    LaunchedEffect(running) {
        var lastTick = System.currentTimeMillis()
        while (running) {
            delay(50L)
            val now = System.currentTimeMillis()
            elapsedMs += (now - lastTick)
            lastTick = now
        }
    }

    val seconds = elapsedMs / 1000.0
    val formattedStopwatch = String.format(Locale.US, "%.1fs", seconds)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 12.dp)
    ) {
        Text(
            text = region,
            style = MaterialTheme.typography.titleMedium,
            color = PearLightSecondaryText
        )
        Text(
            text = currentTimeText,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 60.sp,
            fontWeight = FontWeight.Bold,
            color = PearLightOnSurface
        )
        Spacer(Modifier.height(22.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp)
            ) {
                Text("Stopwatch", style = MaterialTheme.typography.labelLarge, color = PearLightSecondaryText)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = formattedStopwatch,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = PearLightOnSurface
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { running = !running },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (running) Color(0xFFFF3B30) else PearEmerald
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (running) "Stop" else "Start")
                    }
                    OutlinedButton(
                        onClick = {
                            if (running) {
                                laps.add(0, "Lap ${laps.size + 1}: $formattedStopwatch")
                            } else {
                                elapsedMs = 0L
                                laps.clear()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (running) "Lap" else "Reset")
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        laps.forEach { lap ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Text(
                    text = lap,
                    fontFamily = JetBrainsMonoFamily,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
