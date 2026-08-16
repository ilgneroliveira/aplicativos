package com.ilgnergames.cadernodefiado.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ilgnergames.cadernodefiado.R
import com.ilgnergames.cadernodefiado.data.model.Transaction
import com.ilgnergames.cadernodefiado.ui.theme.*
import java.text.NumberFormat
import java.util.*

@Composable
fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) Color.White else Color.Transparent,
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) OrangeAction else TextGray,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun TransactionDueDateCard(
    transaction: Transaction,
    clientName: String,
    currencyFormatter: NumberFormat,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val (statusText, statusColor, bgColor) = remember(transaction.dueDate, transaction.isPaid, transaction.amount) {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        now.set(Calendar.HOUR_OF_DAY, 0)
        now.set(Calendar.MINUTE, 0)
        now.set(Calendar.SECOND, 0)
        now.set(Calendar.MILLISECOND, 0)
        val todayUtc = now.timeInMillis

        when {
            transaction.isPaid || transaction.amount < 0 -> Triple(context.getString(R.string.status_paid), CreditGreen, Color(0xFFC8E6C9))
            transaction.dueDate == null -> Triple(context.getString(R.string.status_open), TextGray, SearchBarGray)
            transaction.dueDate!! < todayUtc -> Triple(context.getString(R.string.status_overdue), DebtRed, Color(0xFFFFEBEE))
            transaction.dueDate!! == todayUtc -> Triple(context.getString(R.string.status_due_today), Color(0xFFE65100), Color(0xFFFFF3E0))
            else -> Triple(context.getString(R.string.status_pending), Color(0xFF1976D2), Color(0xFFE3F2FD))
        }
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = clientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                Text(text = transaction.description, style = MaterialTheme.typography.bodySmall, color = TextGray)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(color = bgColor, shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = currencyFormatter.format(kotlin.math.abs(transaction.amount)),
                style = MaterialTheme.typography.titleLarge,
                color = if (transaction.amount > 0) DebtRed else CreditGreen,
                fontWeight = FontWeight.Black
            )
        }
    }
}
