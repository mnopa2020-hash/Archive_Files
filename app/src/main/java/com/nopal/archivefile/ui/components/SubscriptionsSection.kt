package com.nopal.archivefile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nopal.archivefile.model.SubscriptionItem
import com.nopal.archivefile.ui.theme.VaultPrimary
import com.nopal.archivefile.ui.theme.VaultStatusExpired
import com.nopal.archivefile.ui.theme.VaultStatusExpiring
import com.nopal.archivefile.ui.theme.VaultStatusSafe

@Composable
fun SubscriptionsSection(
    subscriptions: List<SubscriptionItem>,
    onAddSubClick: () -> Unit,
    onTogglePaid: (SubscriptionItem) -> Unit,
    onDeleteSub: (SubscriptionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "JEJAK LANGGANAN & TAGIHAN",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "+ Tambah",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = VaultPrimary,
                modifier = Modifier.clickable { onAddSubClick() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (subscriptions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada langganan/tagihan tersimpan.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                subscriptions.forEach { sub ->
                    SubscriptionCard(
                        sub = sub,
                        onTogglePaid = { onTogglePaid(sub) },
                        onDeleteSub = { onDeleteSub(sub) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionCard(
    sub: SubscriptionItem,
    onTogglePaid: () -> Unit,
    onDeleteSub: () -> Unit
) {
    val daysLeft = sub.getDaysLeft()
    val (statusLabel, statusColor) = when {
        sub.isPaid -> "Sudah Dibayar" to VaultStatusSafe
        daysLeft <= 3 -> "Segera Jatuh Tempo ($daysLeft hr lagi)" to VaultStatusExpired
        else -> "Jatuh Tempo: $daysLeft hr lagi" to VaultStatusExpiring
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(18.dp),
                spotColor = Color.Black.copy(alpha = 0.06f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (sub.isPaid) VaultStatusSafe.copy(alpha = 0.12f)
                        else VaultPrimary.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Payments,
                    contentDescription = null,
                    tint = if (sub.isPaid) VaultStatusSafe else VaultPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Information
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = sub.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sub.amount,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = VaultPrimary
                    )
                    Text(
                        text = " • ${sub.cycle}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = statusLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            // Mark Paid Checkbox Button
            IconButton(
                onClick = onTogglePaid,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (sub.isPaid) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Tandai Lunas",
                    tint = if (sub.isPaid) VaultStatusSafe else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Delete
            IconButton(
                onClick = onDeleteSub,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus Langganan",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
