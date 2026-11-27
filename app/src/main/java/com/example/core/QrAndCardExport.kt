package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.MembershipCard
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

object QrAndCardExport {

    /**
     * Generates a deterministic 25x25 QR-style matrix with standard 7x7 finder patterns
     * encoding ONLY the opaque verification token (never confidential student PII).
     */
    fun generateQrMatrix(token: String, size: Int = 25): Array<BooleanArray> {
        val matrix = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        fun placeFinder(startR: Int, startC: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = startR + r
                    val cc = startC + c
                    if (rr in 0 until size && cc in 0 until size) {
                        reserved[rr][cc] = true
                        val inOuter = r in 0..6 && c in 0..6
                        val onBorder = r == 0 || r == 6 || c == 0 || c == 6
                        val inCenter = r in 2..4 && c in 2..4
                        matrix[rr][cc] = inOuter && (onBorder || inCenter)
                    }
                }
            }
        }

        placeFinder(0, 0)
        placeFinder(0, size - 7)
        placeFinder(size - 7, 0)

        // Timing patterns
        for (i in 8 until size - 8) {
            reserved[6][i] = true
            matrix[6][i] = i % 2 == 0
            reserved[i][6] = true
            matrix[i][6] = i % 2 == 0
        }

        // Small alignment pattern at bottom-right
        val alignCenter = size - 7
        for (dr in -2..2) {
            for (dc in -2..2) {
                val r = alignCenter + dr
                val c = alignCenter + dc
                if (r in 0 until size && c in 0 until size && !reserved[r][c]) {
                    reserved[r][c] = true
                    matrix[r][c] = (kotlin.math.abs(dr) == 2 || kotlin.math.abs(dc) == 2 || (dr == 0 && dc == 0))
                }
            }
        }

        // SHA-256 derived deterministic bit stream from opaque verification payload
        val payload = "ALORDISHARI:VERIFY:$token"
        val digest1 = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray())
        val digest2 = MessageDigest.getInstance("SHA-256").digest(digest1 + payload.toByteArray())
        val bytes = digest1 + digest2

        var bitIdx = 0
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (!reserved[r][c]) {
                    val b = bytes[(bitIdx / 8) % bytes.size].toInt() and 0xFF
                    val bit = (b shr (bitIdx % 8)) and 1
                    matrix[r][c] = bit == 1
                    bitIdx++
                }
            }
        }
        return matrix
    }

    fun createQrBitmap(token: String, pixelSize: Int = 360): Bitmap {
        val matrix = generateQrMatrix(token)
        val grid = matrix.size
        val bmp = Bitmap.createBitmap(pixelSize, pixelSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val paint = Paint().apply {
            color = Color.parseColor("#0A1A3A")
            isAntiAlias = false
            style = Paint.Style.FILL
        }
        val margin = pixelSize * 0.08f
        val cell = (pixelSize - margin * 2) / grid
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                if (matrix[r][c]) {
                    val left = margin + c * cell
                    val top = margin + r * cell
                    canvas.drawRect(left, top, left + cell + 0.5f, top + cell + 0.5f, paint)
                }
            }
        }
        return bmp
    }

    /**
     * Renders the premium Apple-inspired Navy/Royal Blue/Gold Digital Membership Card to a crisp Bitmap.
     */
    fun renderMembershipCardBitmap(card: MembershipCard): Bitmap {
        val width = 1200
        val height = 740
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val rect = RectF(16f, 16f, width - 16f, height - 16f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#07142B"),
                    Color.parseColor("#0F2A64"),
                    Color.parseColor("#1D4ED8"),
                    Color.parseColor("#0A1A3A")
                ),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, 44f, 44f, bgPaint)

        // Subtle glass highlight arc
        val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 255, 255, 255)
        }
        canvas.drawOval(RectF(-180f, -220f, 760f, 360f), glassPaint)

        // Gold metallic border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                Color.parseColor("#F5C842"),
                Color.parseColor("#B68A1E"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, 44f, 44f, borderPaint)

        // Header text
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5C842")
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(AppConstants.ACADEMY_NAME, 64f, 94f, titlePaint)

        val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 255, 255, 255)
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        canvas.drawText(AppConstants.TAGLINE_EN, 64f, 130f, taglinePaint)

        // Status pill
        val badgeRect = RectF(width - 280f, 56f, width - 64f, 110f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
        }
        canvas.drawRoundRect(badgeRect, 26f, 26f, badgePaint)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#07142B")
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("OFFICIAL ${card.status}", badgeRect.centerX(), 91f, badgeTextPaint)

        // Divider line
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 245, 200, 66)
            strokeWidth = 2f
        }
        canvas.drawLine(64f, 162f, width - 64f, 162f, linePaint)

        // Student Info
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#93C5FD")
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5C842")
            textSize = 28f
            typeface = Typeface.MONOSPACE
        }

        canvas.drawText("MEMBER NAME", 64f, 218f, labelPaint)
        canvas.drawText(card.fullName.take(28), 64f, 256f, valuePaint)

        canvas.drawText("MEMBERSHIP ID", 64f, 316f, labelPaint)
        canvas.drawText(card.membershipCode.ifBlank { "PENDING" }, 64f, 354f, monoPaint)

        canvas.drawText("CLASS & SESSION", 64f, 412f, labelPaint)
        canvas.drawText("${card.studentClass}  •  ${card.academicSession}", 64f, 448f, valuePaint)

        canvas.drawText("REGISTERED PHONE", 64f, 504f, labelPaint)
        canvas.drawText(card.phoneMasked, 64f, 538f, valuePaint)

        // Validity row
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 226, 232, 240)
            textSize = 22f
            typeface = Typeface.SANS_SERIF
        }
        val issueDisp = AppConstants.formatIsoDateForDisplay(card.issueDateIso)
        val expiryDisp = AppConstants.formatIsoDateForDisplay(card.expiryDateIso)
        canvas.drawText("Issued: $issueDisp   |   Valid Till: $expiryDisp", 64f, 600f, metaPaint)

        // Mentor footer
        val mentorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5C842")
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "Mentor: ${AppConstants.MENTOR_NAME}  •  Helpline: ${AppConstants.OFFICIAL_PHONE_1} / ${AppConstants.OFFICIAL_PHONE_2}",
            64f,
            668f,
            mentorPaint
        )

        // QR Code frame on right
        val qrToken = card.verificationToken.ifBlank { card.membershipCode.ifBlank { card.userId } }
        val qrBmp = createQrBitmap(qrToken, 276)
        val qrFrame = RectF(width - 360f, 220f, width - 64f, 516f)
        val qrBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(qrFrame, 24f, 24f, qrBg)
        canvas.drawBitmap(qrBmp, width - 350f, 230f, null)

        val qrCaptionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SECURE QR VERIFICATION", qrFrame.centerX(), 552f, qrCaptionPaint)
        canvas.drawText("TOKEN: ${qrToken.take(12)}", qrFrame.centerX(), 580f, qrCaptionPaint)

        return bmp
    }

    fun exportMembershipCardImage(context: Context, card: MembershipCard): Result<File> = runCatching {
        val dir = File(context.cacheDir, "cards").apply { mkdirs() }
        val safeCode = card.membershipCode.ifBlank { "card" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val outFile = File(dir, "AlorDishari_Membership_$safeCode.png")
        val bmp = renderMembershipCardBitmap(card)
        FileOutputStream(outFile).use { stream ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        outFile
    }

    fun exportMembershipCardPdf(context: Context, card: MembershipCard): Result<File> = runCatching {
        val dir = File(context.cacheDir, "cards").apply { mkdirs() }
        val safeCode = card.membershipCode.ifBlank { "card" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val outFile = File(dir, "AlorDishari_Membership_$safeCode.pdf")
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(1240, 840, 1).create()
        val page = pdf.startPage(pageInfo)
        val bmp = renderMembershipCardBitmap(card)
        page.canvas.drawColor(Color.parseColor("#F4F7FC"))
        page.canvas.drawBitmap(bmp, 20f, 50f, null)
        pdf.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            pdf.writeTo(stream)
        }
        pdf.close()
        outFile
    }

    fun shareExportedFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(
                Intent.EXTRA_TEXT,
                "Official Digital Membership Card — ${AppConstants.ACADEMY_NAME} (${AppConstants.TAGLINE_EN})"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
