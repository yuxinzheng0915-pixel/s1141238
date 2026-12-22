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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.edu.pu.csim.tcyang.s1141238.ui.theme.S1141238Theme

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
}

// 定義塗鴉線條的資料結構
data class Line(
    val points: List<Offset>,
    val color: Color = Color.Black,
    val strokeWidth: Float = 8f
)
@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    // 塗鴉狀態管理
    var lines = remember { mutableStateListOf<Line>() }
    var currentLine = remember { mutableStateListOf<Offset>() }
    // 被選中的動物（點選左側動物時可用）
    var selectedAnimal by remember { mutableStateOf("") }

    // 深紫色按鈕顏色設定 (對應圖中 辨識、清除 按鈕)
    val buttonColor = Color(0xFF5D4A80)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // 1. 頂部列：標題與功能按鈕
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 左側標題
            Text(
                text = "動物塗鴉 (鄭宇芯)",
                fontSize = 18.sp,
                color = Color.Black,
                modifier = Modifier.padding(end = 8.dp)
            )

            // 按鈕與提示區
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { /* 辨識邏輯 */ },
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("辨識", fontSize = 14.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        lines.clear()
                        currentLine.clear()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("清除", fontSize = 14.sp, color = Color.White)
                }

                Text(
                    text = "請在畫布塗鴉，再按「辨識」",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            }
        }

        // 2. 主內容區：左側動物捲動清單 + 右側畫布 (Row)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f), // 填滿剩餘高度
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 左側：上下捲動，點選動物 (約佔 25% ~ 30% 寬度)
            Column(
                modifier = Modifier
                    .weight(0.3f)
                    .fillMaxHeight()
            ) {
                Text(
                    text = "上下捲動，點選動物",
                    fontSize = 13.sp,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // 動物清單 (LazyColumn)
                val animalList = listOf(
                    Pair("fish", R.drawable.fish),
                    Pair("sheep", R.drawable.sheep),
                    Pair("dove", R.drawable.dove)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ){
                    items(animalList) { (name, resId) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f) // 正方形
                                .border(
                                    width = if (selectedAnimal == name) 3.dp else 1.dp,
                                    color = if (selectedAnimal == name) Color.Blue else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedAnimal = name }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = name,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // 右側：畫布區 (Canvas，佔約 70% 寬度)
            Box(
                modifier = Modifier
                    .weight(0.7f)
                    .fillMaxHeight()
                    .border(width = 2.dp, color = Color.Blue) // 藍色邊框 Canvas
                    .background(Color.White)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentLine.add(offset)
                            },
                            onDrag = { change, dragAmount ->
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
            ){
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 繪製已完成的所有線條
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
                    // 繪製當前正在畫的線條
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
