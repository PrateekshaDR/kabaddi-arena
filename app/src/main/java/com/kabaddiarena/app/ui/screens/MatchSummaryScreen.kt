package com.kabaddiarena.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.app.data.local.KabaddiAction
import com.kabaddiarena.app.data.local.MatchWithActions
import com.kabaddiarena.app.ui.theme.*
import com.kabaddiarena.app.utils.ShareUtils
import java.util.*
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchSummaryScreen(
    matchWithActions: MatchWithActions?,
    onSaveVideoLink: (Long, String) -> Unit,
    onNavigateBack: () -> Unit
) {
    if (matchWithActions == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val context = LocalContext.current
    val match = matchWithActions.match
    val actions = matchWithActions.actions

    // Video URL input state
    var videoUrlInput by remember(match.bestRaidVideoUri) {
        mutableStateOf(match.bestRaidVideoUri ?: "")
    }

    // Dynamic stats calculations
    val totalRaids = actions.count { it.actionType == "RAID" }
    val emptyRaids = actions.count { it.actionType == "RAID" && it.outcome == "EMPTY" }
    val caughtRaids = actions.count { it.actionType == "RAID" && it.outcome == "CAUGHT" }
    val touchRaids = actions.count { it.actionType == "RAID" && it.outcome.startsWith("TOUCH") }
    val touchPoints = actions.filter { it.actionType == "RAID" && it.outcome.startsWith("TOUCH") }.sumOf { it.points }

    val totalTackles = actions.count { it.actionType == "TACKLE" }
    val failedTackles = actions.count { it.actionType == "TACKLE" && it.outcome == "FAILED_TACKLE" }
    val successTackles = actions.count { it.actionType == "TACKLE" && (it.outcome == "SUCCESS_TACKLE" || it.outcome == "SUPER_TACKLE") }
    val tacklePoints = actions.filter { it.actionType == "TACKLE" }.sumOf { it.points }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Match Analysis", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            ShareUtils.sharePerformanceCard(context, match, actions)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Card",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Title Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "vs ${match.opponentTeam}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "SCOUT CARD",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = "Match Date: ${match.date}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = BorderColor.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBox(
                            value = "${match.totalPoints}",
                            label = "Total Points",
                            subtext = "$touchPoints Raid | $tacklePoints Def",
                            color = MaterialTheme.colorScheme.secondary
                        )
                        StatBox(
                            value = String.format(Locale.getDefault(), "%.0f%%", match.raidSuccessRate),
                            label = "Raid Success",
                            subtext = "$touchRaids/$totalRaids Raids",
                            color = MaterialTheme.colorScheme.primary
                        )
                        StatBox(
                            value = String.format(Locale.getDefault(), "%.0f%%", match.tackleSuccessRate),
                            label = "Tackle Success",
                            subtext = "$successTackles/$totalTackles Tackles",
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            // 2. Point progression Graph
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Point Progression Graph",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Timeline of points accumulated during the match",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    PointGraph(
                        actions = actions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(bottom = 8.dp)
                    )
                }
            }

            // 3. Heatmap Court Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Raid Heatmap (Where points are scored / caught)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Analyzes raid endpoints to study safe zones and caught areas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        KabaddiCourt(
                            actions = actions,
                            selectedX = -1f,
                            selectedY = -1f,
                            onTap = { _, _ -> },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Heatmap Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        LegendItem(color = NeonGreen, text = "Touch Point")
                        LegendItem(color = AthleticGold, text = "Empty Raid")
                        LegendItem(color = NeonRed, text = "Caught")
                    }
                }
            }

            // 4. Video Link Section (Simulated)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Best Raid Video Link",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Attach a simulated video link of your best raid for scouts to review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = videoUrlInput,
                        onValueChange = { videoUrlInput = it },
                        label = { Text("Video URL (e.g. YouTube)") },
                        placeholder = { Text("https://www.youtube.com/watch?v=...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            if (videoUrlInput.isNotEmpty()) {
                                IconButton(onClick = { videoUrlInput = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = BorderColor
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                onSaveVideoLink(match.id, videoUrlInput.trim())
                                Toast.makeText(context, "Best raid video saved!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Link", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val url = if (videoUrlInput.trim().isNotEmpty()) {
                                    videoUrlInput.trim()
                                } else {
                                    // Fallback simulated pro kabaddi video
                                    "https://www.youtube.com/results?search_query=best+kabaddi+raids"
                                }
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Could not open video URL", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play Best Raid", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 5. Social Share & Return Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Text("Back to Home", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        ShareUtils.sharePerformanceCard(context, match, actions)
                    },
                    modifier = Modifier.weight(1.2f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Stats Card", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatBox(value: String, label: String, subtext: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp)
    ) {
        Text(
            text = value,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtext,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = text,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PointGraph(
    actions: List<KabaddiAction>,
    modifier: Modifier = Modifier
) {
    val pointsList = remember(actions) {
        val sortedActions = actions.sortedBy { it.timestamp }
        val list = mutableListOf(0f)
        var cumulative = 0f
        for (action in sortedActions) {
            cumulative += action.points
            list.add(cumulative)
        }
        list
    }

    Box(
        modifier = modifier
            .background(LightCard.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .border(1.dp, BorderColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (pointsList.size <= 1) {
                // If no data points, draw a placeholder flat line
                drawLine(
                    color = Color.Gray.copy(alpha = 0.3f),
                    start = Offset(0f, h / 2),
                    end = Offset(w, h / 2),
                    strokeWidth = 2.dp.toPx()
                )
                return@Canvas
            }

            val maxPoints = max(pointsList.maxOrNull() ?: 1f, 5f)
            val totalSteps = pointsList.size

            val xSpacing = w / (totalSteps - 1)

            val points = pointsList.mapIndexed { index, pts ->
                val px = index * xSpacing
                val py = h - (pts / maxPoints) * h
                Offset(px, py)
            }

            // Draw grid lines
            val gridLines = 4
            for (g in 1..gridLines) {
                val gy = h * (g.toFloat() / gridLines)
                drawLine(
                    color = BorderColor.copy(alpha = 0.2f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Construct line path
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    // Smooth quadratic bezier curves or straight lines
                    lineTo(points[i].x, points[i].y)
                }
            }

            // Fill area under the curve
            val fillPath = Path().apply {
                addPath(path)
                lineTo(points.last().x, h)
                lineTo(points.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ElectricBlue.copy(alpha = 0.3f),
                        Color.Transparent
                    ),
                    startY = points.map { it.y }.minOrNull() ?: 0f,
                    endY = h
                )
            )

            // Draw line
            drawPath(
                path = path,
                color = ElectricBlue,
                style = Stroke(width = 3.dp.toPx())
            )

            // Draw circles at data points
            points.forEachIndexed { idx, point ->
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = point
                )
                drawCircle(
                    color = ElectricBlue,
                    radius = 2.dp.toPx(),
                    center = point
                )
            }
        }

        // Overlay y axis values
        val maxPoints = max(pointsList.maxOrNull() ?: 1f, 5f)
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = String.format(Locale.getDefault(), "%.0f pts", maxPoints),
                color = TextSecondary,
                fontSize = 9.sp
            )
            Text(
                text = "0 pts",
                color = TextSecondary,
                fontSize = 9.sp
            )
        }
    }
}
