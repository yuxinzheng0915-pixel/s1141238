package tw.edu.pu.csim.tcyang.s1141238


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import tw.edu.pu.csim.tcyang.s1141238.ui.theme.S1141238Theme
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import com.google.mlkit.vision.digitalink.RecognitionResult
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S1141238Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }


    // 定義塗鴉線條的資料結構
    data class Line(
        val points: List<Offset>,
        val color: Color = Color.Black,
        val strokeWidth: Float = 8f
    )

    // 第三題：動物資料結構
    data class AnimalItem(
        val id: String,
        val chineseName: String,
        val resId: Int
    )

    @Composable
    fun ExamScreen(modifier: Modifier = Modifier) {
        val lines = remember { mutableStateListOf<Line>() }
        val currentLine = remember { mutableStateListOf<Offset>() }

        val animals = remember {
            listOf(
                AnimalItem("fish", "幸福魚", R.drawable.fish),
                AnimalItem("sheep", "喜樂羊", R.drawable.sheep),
                AnimalItem("dove", "平安鴿", R.drawable.dove)
            )
        }

        var selectedAnimal by remember { mutableStateOf<AnimalItem?>(animals.first()) }

        var hintText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }
        var isModelDownloaded by remember { mutableStateOf(false) }

        val model = remember {
            val modelIdentifier =
                DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
            modelIdentifier?.let { DigitalInkRecognitionModel.builder(it).build() }
        }
        val recognizer = remember(model) {
            val currentModel = model ?: return@remember null
            val options = DigitalInkRecognizerOptions.builder(currentModel).build()
            DigitalInkRecognition.getClient(options)
        }

        LaunchedEffect(model) {
            if (model != null) {
                val conditions = DownloadConditions.Builder().build()
                RemoteModelManager.getInstance()
                    .download(model, conditions)
                    .addOnSuccessListener { isModelDownloaded = true }
                    .addOnFailureListener { e ->
                        hintText = "模型下載失敗：${e.localizedMessage}"
                    }
            }
        }

        DisposableEffect(recognizer) {
            onDispose { recognizer?.close() }
        }

        val buttonColor = Color(0xFF5D4A80)

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Text(
                        text = "動物塗鴉 (鄭宇芯)",
                        fontSize = 18.sp,
                        color = Color.Black
                    )
                    Text(
                        text = selectedAnimal?.let { "請畫出 ${it.chineseName} (${it.id})" }
                            ?: "請先點選左側動物",
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                }
                Button(
                    onClick = {
                        if (lines.isEmpty() && currentLine.isEmpty()) {
                            hintText = "請先塗鴉"
                            return@Button
                        }
                        if (recognizer == null) {
                            hintText = "辨識器初始化失敗"
                            return@Button
                        }
                        if (!isModelDownloaded) {
                            hintText = "模型下載中，請稍候再試"
                            return@Button
                        }

                        val inkBuilder = Ink.builder()
                        val allLines = if (currentLine.isNotEmpty()) {
                            lines + Line(points = currentLine.toList())
                        } else {
                            lines.toList()
                        }
                        allLines.forEach { line ->
                            val strokeBuilder = Ink.Stroke.builder()
                            line.points.forEach { offset ->
                                strokeBuilder.addPoint(Ink.Point.create(offset.x, offset.y))
                            }
                            inkBuilder.addStroke(strokeBuilder.build())
                        }

                        recognizer.recognize(inkBuilder.build())
                            .addOnSuccessListener { result ->
                                val candidates = result.candidates.map { it.text }
                                val bestMatch = candidates.firstOrNull() ?: "unknown"
                                val targetId = selectedAnimal?.id ?: ""
                                val isCorrect = bestMatch.equals(targetId, ignoreCase = true)
                                hintText = if (isCorrect) {
                                    "辨識結果: $bestMatch，答對了！"
                                } else {
                                    "辨識結果: $bestMatch，再試一次"
                                }
                            }
                            .addOnFailureListener { e ->
                                hintText = "辨識失敗：${e.localizedMessage}"
                            }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    modifier = Modifier.height(38.dp)
                ) {
                    Text("辨識", fontSize = 14.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        lines.clear()
                        currentLine.clear()
                        hintText = "請在畫布塗鴉，再按「辨識」"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    modifier = Modifier.height(38.dp)
                ) {
                    Text("清除", fontSize = 14.sp, color = Color.White)
                }

                if (hintText.isNotEmpty()) {
                    Text(
                        text = hintText,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.3f)
                        .fillMaxHeight()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(animals, key = { it.id }) { animal ->
                            val isSelected = selectedAnimal?.id == animal.id
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Color.Blue else Color.LightGray,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedAnimal = animal }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = animal.resId),
                                    contentDescription = animal.chineseName,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(0.7f)
                        .fillMaxHeight()
                        .border(width = 2.dp, color = Color.Blue)
                        .background(Color.White)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    hintText = ""
                                    currentLine.add(offset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentLine.add(change.position)
                                },
                                onDragEnd = {
                                    if (currentLine.isNotEmpty()) {
                                        lines.add(Line(points = currentLine.toList()))
                                        currentLine.clear()
                                    }
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        lines.forEach { line ->
                            for (i in 0 until line.points.size - 1) {
                                drawLine(
                                    color = line.color,
                                    start = line.points[i],
                                    end = line.points[i + 1],
                                    strokeWidth = line.strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        for (i in 0 until currentLine.size - 1) {
                            drawLine(
                                color = Color.Black,
                                start = currentLine[i],
                                end = currentLine[i + 1],
                                strokeWidth = 8f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

    }
}

