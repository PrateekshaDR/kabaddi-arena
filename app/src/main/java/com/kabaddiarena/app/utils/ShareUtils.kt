package com.kabaddiarena.app.utils

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import androidx.core.content.FileProvider
import com.kabaddiarena.app.data.local.KabaddiAction
import com.kabaddiarena.app.data.local.Match
import java.io.File
import java.io.FileOutputStream
import java.util.*

object ShareUtils {

    fun sharePerformanceCard(context: Context, match: Match, actions: List<KabaddiAction>) {
        val width = 1000
        val height = 1300
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Draw Background Gradient
        val bgPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.parseColor("#1E2638"), // Slate Blue
                Color.parseColor("#121824"), // Dark Charcoal
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Draw Decorative Border
        val borderPaint = Paint().apply {
            color = Color.parseColor("#E05A36") // Clay Orange
            style = Paint.Style.STROKE
            strokeWidth = 15f
            isAntiAlias = true
        }
        canvas.drawRect(20f, 20f, width - 20f, height - 20f, borderPaint)

        // 3. Draw App Header
        val headerPaint = Paint().apply {
            color = Color.parseColor("#E05A36")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val headerRect = RectF(100f, 60f, width - 100f, 130f)
        canvas.drawRoundRect(headerRect, 16f, 16f, headerPaint)

        val headerTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("KABADDI ARENA SCOUT CARD", width / 2f, 110f, headerTextPaint)

        // 4. Opponent & Date Info
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 52f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("vs ${match.opponentTeam}", width / 2f, 220f, titlePaint)

        val datePaint = Paint().apply {
            color = Color.parseColor("#8A99AD") // TextSecondary
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("MATCH DATE: ${match.date}", width / 2f, 270f, datePaint)

        // Draw Divider
        val divPaint = Paint().apply {
            color = Color.parseColor("#2E3B52") // BorderColor
            strokeWidth = 4f
        }
        canvas.drawLine(100f, 320f, width - 100f, 320f, divPaint)

        // 5. Player Stats (Total Points, Raid %, Tackle %)
        val statValuePaint = Paint().apply {
            textSize = 72f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val statLabelPaint = Paint().apply {
            color = Color.parseColor("#8A99AD")
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        // Total Points
        statValuePaint.color = Color.parseColor("#FFB300") // Athletic Gold
        canvas.drawText(match.totalPoints.toString(), width * 0.22f, 410f, statValuePaint)
        canvas.drawText("TOTAL POINTS", width * 0.22f, 455f, statLabelPaint)

        // Raid Success Rate
        statValuePaint.color = Color.parseColor("#E05A36") // Clay Orange
        canvas.drawText(String.format(Locale.getDefault(), "%.0f%%", match.raidSuccessRate), width * 0.50f, 410f, statValuePaint)
        canvas.drawText("RAID SUCCESS", width * 0.50f, 455f, statLabelPaint)

        // Tackle Success Rate
        statValuePaint.color = Color.parseColor("#00D2FF") // Electric Blue
        canvas.drawText(String.format(Locale.getDefault(), "%.0f%%", match.tackleSuccessRate), width * 0.78f, 410f, statValuePaint)
        canvas.drawText("TACKLE SUCCESS", width * 0.78f, 455f, statLabelPaint)

        canvas.drawLine(100f, 500f, width - 100f, 500f, divPaint)

        // 6. Draw Mini Heatmap Court
        val sectionTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 32f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("PLAYER HEATMAP", width / 2f, 560f, sectionTitlePaint)

        // Draw Court
        val courtLeft = 200f
        val courtRight = width - 200f
        val courtTop = 610f
        val courtBottom = 1010f
        val courtWidth = courtRight - courtLeft
        val courtHeight = courtBottom - courtTop

        // Court background (mud clay)
        val courtBgPaint = Paint().apply {
            color = Color.parseColor("#2C1E1A")
            style = Paint.Style.FILL
        }
        canvas.drawRect(courtLeft, courtTop, courtRight, courtBottom, courtBgPaint)

        // Court border outline
        val courtOutlinePaint = Paint().apply {
            color = Color.parseColor("#D4A373")
            style = Paint.Style.STROKE
            strokeWidth = 6f
            isAntiAlias = true
        }
        canvas.drawRect(courtLeft, courtTop, courtRight, courtBottom, courtOutlinePaint)

        // Midline (at the bottom)
        val midlinePaint = Paint().apply {
            color = Color.parseColor("#E05A36")
            strokeWidth = 10f
        }
        canvas.drawLine(courtLeft, courtBottom, courtRight, courtBottom, midlinePaint)

        // Baulk line: 3.75m / 6.5m = 57.7% from midline
        val miniBaulkY = courtBottom - (3.75f / 6.5f) * courtHeight
        val miniLinePaint = Paint().apply {
            color = Color.WHITE
            strokeWidth = 4f
            isAntiAlias = true
        }
        canvas.drawLine(courtLeft, miniBaulkY, courtRight, miniBaulkY, miniLinePaint)

        // Bonus line: 4.75m / 6.5m = 73.1% from midline
        val miniBonusY = courtBottom - (4.75f / 6.5f) * courtHeight
        val miniBonusPaint = Paint().apply {
            color = Color.parseColor("#FFB300")
            strokeWidth = 4f
            isAntiAlias = true
        }
        canvas.drawLine(courtLeft, miniBonusY, courtRight, miniBonusY, miniBonusPaint)

        // Lobbies: 10% width
        val miniLobbyW = courtWidth * 0.1f
        val lobbyOutlinePaint = Paint().apply {
            color = Color.parseColor("#44D4A373")
            strokeWidth = 3f
        }
        canvas.drawLine(courtLeft + miniLobbyW, courtTop, courtLeft + miniLobbyW, courtBottom, lobbyOutlinePaint)
        canvas.drawLine(courtRight - miniLobbyW, courtTop, courtRight - miniLobbyW, courtBottom, lobbyOutlinePaint)

        // Court label text
        val courtLabelPaint = Paint().apply {
            color = Color.WHITE
            alpha = 50
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("MIDLINE (ATTACK ENTRANCE)", width / 2f, courtBottom + 35f, courtLabelPaint)
        canvas.drawText("END LINE", width / 2f, courtTop - 15f, courtLabelPaint)

        // Plot Raid Dots on mini court
        val dotPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val dotOutlinePaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }

        for (action in actions) {
            if (action.actionType == "RAID" && action.courtX >= 0 && action.courtY >= 0) {
                val dx = courtLeft + action.courtX * courtWidth
                val dy = courtTop + action.courtY * courtHeight

                val dotColor = when (action.outcome) {
                    "EMPTY" -> Color.parseColor("#FFB300") // Gold
                    "CAUGHT" -> Color.parseColor("#FF1744") // Red
                    else -> Color.parseColor("#00E676")     // Green
                }

                dotPaint.color = dotColor
                canvas.drawCircle(dx, dy, 12f, dotPaint)
                canvas.drawCircle(dx, dy, 14f, dotOutlinePaint)
            }
        }

        canvas.drawLine(100f, 1100f, width - 100f, 1100f, divPaint)

        // 7. Footer - Watermark/Credits
        val footerPaint = Paint().apply {
            color = Color.parseColor("#8A99AD")
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("Generated via Kabaddi-Arena App", width / 2f, 1170f, footerPaint)

        val mottoPaint = Paint().apply {
            color = Color.parseColor("#E05A36")
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("Digitizing local \"Matti\" talent for Pro scouts.", width / 2f, 1215f, mottoPaint)

        // Save bitmap to file and share
        saveBitmapAndShare(context, bitmap, match.opponentTeam, match.id)
    }

    private fun saveBitmapAndShare(context: Context, bitmap: Bitmap, opponentTeam: String, matchId: Long) {
        val cachePath = File(context.cacheDir, "shared_images")
        cachePath.mkdirs()
        val file = File(cachePath, "match_scout_card_${matchId}.jpg")
        try {
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
            stream.flush()
            stream.close()

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Kabaddi Performance Card")
                putExtra(Intent.EXTRA_TEXT, "Here's my performance card vs $opponentTeam! Digitizing the game via Kabaddi-Arena.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Scout Card"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
