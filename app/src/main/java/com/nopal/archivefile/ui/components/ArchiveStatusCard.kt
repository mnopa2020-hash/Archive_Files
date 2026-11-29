package com.nopal.archivefile.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nopal.archivefile.ui.theme.VaultStatusExpired
import com.nopal.archivefile.ui.theme.VaultStatusExpiring
import com.nopal.archivefile.ui.theme.VaultStatusSafe

@Composable
fun ArchiveStatusCard(
    totalCount: Int,
    safeCount: Int,
    expiringCount: Int,
    expiredCount: Int,
    emptyPercentage: Int,
    activePercentage: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "VAULT STATUS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "$totalCount",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Documents",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Status Legends
                StatusLegendRow(
                    color = VaultStatusSafe,
                    text = "$safeCount Active & Safe"
                )
                Spacer(modifier = Modifier.height(6.dp))
                StatusLegendRow(
                    color = VaultStatusExpiring,
                    text = "$expiringCount Expiring Soon"
                )
                Spacer(modifier = Modifier.height(6.dp))
                StatusLegendRow(
                    color = VaultStatusExpired,
                    text = "$expiredCount Expired"
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Right Donut Chart
            DonutProgress(
                totalCount = totalCount,
                safeCount = safeCount,
                expiringCount = expiringCount,
                expiredCount = expiredCount,
                emptyPercentage = emptyPercentage,
                activePercentage = activePercentage
            )
        }
    }
}

@Composable
private fun StatusLegendRow(
    color: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun DonutProgress(
    totalCount: Int,
    safeCount: Int,
    expiringCount: Int,
    expiredCount: Int,
    emptyPercentage: Int,
    activePercentage: Int
) {
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val safeColor = VaultStatusSafe
    val expiringColor = VaultStatusExpiring
    val expiredColor = VaultStatusExpired

    Box(
        modifier = Modifier.size(110.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val strokeWidth = 14.dp.toPx()
            val canvasSize = size.minDimension
            val radius = (canvasSize - strokeWidth) / 2

            // Background Ring
            drawCircle(
                color = surfaceColor,
                radius = radius,
                style = Stroke(width = strokeWidth)
            )

            if (totalCount > 0) {
                var startAngle = -90f

                val safeSweep = (safeCount.toFloat() / totalCount) * 360f
                val expiringSweep = (expiringCount.toFloat() / totalCount) * 360f
                val expiredSweep = (expiredCount.toFloat() / totalCount) * 360f

                if (safeSweep > 0) {
                    drawArc(
                        color = safeColor,
                        startAngle = startAngle,
                        sweepAngle = safeSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += safeSweep
                }
                if (expiringSweep > 0) {
                    drawArc(
                        color = expiringColor,
                        startAngle = startAngle,
                        sweepAngle = expiringSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += expiringSweep
                }
                if (expiredSweep > 0) {
                    drawArc(
                        color = expiredColor,
                        startAngle = startAngle,
                        sweepAngle = expiredSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val centerText = if (totalCount == 0) "0%" else "$activePercentage%"
            val centerSub = if (totalCount == 0) "Empty" else "Safe"

            Text(
                text = centerText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerSub,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
