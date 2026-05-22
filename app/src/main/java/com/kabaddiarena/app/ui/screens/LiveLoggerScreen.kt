package com.kabaddiarena.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.app.data.local.KabaddiAction
import com.kabaddiarena.app.data.local.MatchWithActions
import com.kabaddiarena.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveLoggerScreen(
    matchWithActions: MatchWithActions?,
    onLogRaid: (Long, String, Float, Float) -> Unit,
    onLogTackle: (Long, String) -> Unit,
    onUndo: (Long) -> Unit,
    onFinish: () -> Unit,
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

    // State for temporary court tap coordinates
    var selectedX by remember { mutableStateOf(-1f) }
    var selectedY by remember { mutableStateOf(-1f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "vs ${match.opponentTeam}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Live Logger",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = onFinish,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Finish", color = Color.Black, fontWeight = FontWeight.Bold)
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Score / Point Dashboard Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        RoundedCornerShape(16.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PLAYER POINTS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${match.totalPoints} PTS",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    // Undo Button
                    Button(
                        onClick = {
                            if (actions.isNotEmpty()) {
                                onUndo(match.id)
                                Toast.makeText(context, "Last action undone", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "No actions to undo", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Undo,
                            contentDescription = "Undo",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Undo Tap", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2. Interactive Court Layout for Heatmap logging
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Court Target (Tap where Raid ended)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (selectedX >= 0) {
                        Text(
                            text = "Target Locked",
                            fontSize = 11.sp,
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // The Court Canvas
                KabaddiCourt(
                    actions = actions,
                    selectedX = selectedX,
                    selectedY = selectedY,
                    onTap = { x, y ->
                        selectedX = x
                        selectedY = y
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                )
            }

            // 3. Logger Action Buttons (Fast Buttons)
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Recent Action Log Row (scrollable)
                Text(
                    text = "Recent Actions Log:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (actions.isEmpty()) {
                        item {
                            Text(
                                text = "Start tapping below to log actions...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    } else {
                        items(actions.take(6)) { action ->
                            ActionLogChip(action = action)
                        }
                    }
                }

                // Logger Buttons
                Text(
                    text = "LOG RAIDS (Select location first, then tap point)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Empty Raid Button
                    Button(
                        onClick = {
                            onLogRaid(match.id, "EMPTY", selectedX, selectedY)
                            // Reset selection
                            selectedX = -1f
                            selectedY = -1f
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Empty", fontWeight = FontWeight.Bold)
                    }

                    // Caught Button
                    Button(
                        onClick = {
                            onLogRaid(match.id, "CAUGHT", selectedX, selectedY)
                            selectedX = -1f
                            selectedY = -1f
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonRed.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Caught", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    // Touch Point Buttons
                    Button(
                        onClick = {
                            onLogRaid(match.id, "TOUCH_1", selectedX, selectedY)
                            selectedX = -1f
                            selectedY = -1f
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Touch +1", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onLogRaid(match.id, "TOUCH_2", selectedX, selectedY)
                            selectedX = -1f
                            selectedY = -1f
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Touch +2", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            onLogRaid(match.id, "TOUCH_3", selectedX, selectedY)
                            selectedX = -1f
                            selectedY = -1f
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Touch +3", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "LOG DEFENSE / TACKLES (No location required)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onLogTackle(match.id, "FAILED_TACKLE") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightCard
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tackle Fail", color = TextSecondary, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onLogTackle(match.id, "SUCCESS_TACKLE") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tackle Success", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onLogTackle(match.id, "SUPER_TACKLE") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AthleticGold
                        ),
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Super Tackle", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ActionLogChip(action: KabaddiAction) {
    val (text, color) = when (action.outcome) {
        "EMPTY" -> "Empty Raid" to TextSecondary
        "CAUGHT" -> "Caught" to NeonRed
        "TOUCH_1" -> "+1 Touch" to NeonGreen
        "TOUCH_2" -> "+2 Touch" to NeonGreen
        "TOUCH_3" -> "+3 Touch" to NeonGreen
        "SUCCESS_TACKLE" -> "Tackle +1" to ElectricBlue
        "SUPER_TACKLE" -> "Super Tackle +2" to AthleticGold
        "FAILED_TACKLE" -> "Tackle Fail" to Color.Gray
        else -> "Action" to Color.White
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun KabaddiCourt(
    actions: List<KabaddiAction>,
    selectedX: Float,
    selectedY: Float,
    onTap: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFF2C1E1A)) // Clay field base color
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    // Convert offsets to relative percentage values (0f to 1f)
                    val relX = offset.x / size.width
                    val relY = offset.y / size.height
                    onTap(relX, relY)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Draw Court Borders
            drawRect(
                color = Color(0xFFD4A373),
                topLeft = Offset.Zero,
                size = size,
                style = Stroke(width = 4.dp.toPx())
            )

            // Lobbies: 1m wide on both sides of a 10m court (10% of width each side)
            val lobbyWidth = w * 0.1f
            drawLine(
                color = Color(0x66D4A373),
                start = Offset(lobbyWidth, 0f),
                end = Offset(lobbyWidth, h),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = Color(0x66D4A373),
                start = Offset(w - lobbyWidth, 0f),
                end = Offset(w - lobbyWidth, h),
                strokeWidth = 2.dp.toPx()
            )

            // Midline at the bottom (Y = h)
            drawLine(
                color = Color(0xFFE05A36),
                start = Offset(0f, h - 2.dp.toPx()),
                end = Offset(w, h - 2.dp.toPx()),
                strokeWidth = 6.dp.toPx()
            )

            // Baulk Line: 3.75m from midline (6.5m total height, so 3.75/6.5 = 57.7% from midline)
            // Midline is at bottom, so Baulk line is at Y = h - 0.577 * h
            val baulkY = h - (3.75f / 6.5f) * h
            drawLine(
                color = Color.White,
                start = Offset(0f, baulkY),
                end = Offset(w, baulkY),
                strokeWidth = 3.dp.toPx()
            )

            // Bonus Line: 4.75m from midline (4.75/6.5 = 73.1% from midline)
            // Bonus line is at Y = h - 0.731 * h
            val bonusY = h - (4.75f / 6.5f) * h
            drawLine(
                color = AthleticGold,
                start = Offset(0f, bonusY),
                end = Offset(w, bonusY),
                strokeWidth = 3.dp.toPx()
            )

            // 2. Draw historical raids in the current match (Heatmap dots)
            for (action in actions) {
                if (action.actionType == "RAID" && action.courtX >= 0 && action.courtY >= 0) {
                    val actX = action.courtX * w
                    val actY = action.courtY * h

                    val dotColor = when (action.outcome) {
                        "EMPTY" -> Color(0xFFFFB300) // Gold/Orange for Empty
                        "CAUGHT" -> Color(0xFFFF1744) // Neon Red for Caught
                        else -> Color(0xFF00E676)     // Neon Green for Touch points
                    }

                    // Draw inner circle
                    drawCircle(
                        color = dotColor,
                        radius = 8.dp.toPx(),
                        center = Offset(actX, actY)
                    )
                    // Draw outer ring
                    drawCircle(
                        color = Color.White.copy(alpha = 0.8f),
                        radius = 10.dp.toPx(),
                        center = Offset(actX, actY),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            // 3. Draw current active selection (target locked marker)
            if (selectedX >= 0 && selectedY >= 0) {
                val selX = selectedX * w
                val selY = selectedY * h

                // Outer animated pulse ring (drawn statically as a large transparent ring)
                drawCircle(
                    color = Color.White.copy(alpha = 0.4f),
                    radius = 18.dp.toPx(),
                    center = Offset(selX, selY)
                )

                // Inner crosshairs/circle
                drawCircle(
                    color = ClayOrange,
                    radius = 8.dp.toPx(),
                    center = Offset(selX, selY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 10.dp.toPx(),
                    center = Offset(selX, selY),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Draw horizontal/vertical lines in crosshair
                drawLine(
                    color = Color.White,
                    start = Offset(selX - 16.dp.toPx(), selY),
                    end = Offset(selX + 16.dp.toPx(), selY),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = Color.White,
                    start = Offset(selX, selY - 16.dp.toPx()),
                    end = Offset(selX, selY + 16.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        // Court side labels overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "END LINE",
                color = Color.White.copy(alpha = 0.3f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LOBBY",
                    color = Color.White.copy(alpha = 0.15f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "LOBBY",
                    color = Color.White.copy(alpha = 0.15f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "MID LINE (ATTACK ENTRANCE)",
                color = Color(0xFFFFE0B2).copy(alpha = 0.5f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
    }
}
