package com.ilgnergames.cadernodefiado.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.flow.flowOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilgnergames.cadernodefiado.R
import com.ilgnergames.cadernodefiado.ui.theme.*
import com.ilgnergames.cadernodefiado.viewmodel.CadernoViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    viewModel: CadernoViewModel,
    transactionId: Long,
    onBack: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onViewClient: (Long) -> Unit
) {
    val transaction by viewModel.getTransactionById(transactionId).collectAsState(initial = null)
    val client by remember(transaction) {
        if (transaction != null) viewModel.getClient(transaction!!.clientId) else flowOf(null)
    }.collectAsState(initial = null)

    val currencyFormatter = remember { NumberFormat.getCurrencyInstance() }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val dueDateFormatter = remember { 
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    Scaffold(
        containerColor = BackgroundGray,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.transaction_details), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { onEditTransaction(transactionId) }) {
                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_transaction))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundGray)
            )
        }
    ) { paddingValues ->
        transaction?.let { trans ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Status Header
                val (statusText, statusColor, bgColor) = getTransactionStatus(trans)
                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = statusText.uppercase(),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        fontWeight = FontWeight.Black
                    )
                }

                // Amount
                Text(
                    text = currencyFormatter.format(kotlin.math.abs(trans.amount)),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (trans.amount > 0) DebtRed else CreditGreen,
                    fontWeight = FontWeight.Black
                )

                // Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        DetailRow(Icons.Default.Person, stringResource(R.string.client_name), client?.name ?: "...")
                        DetailRow(Icons.Default.Description, stringResource(R.string.description), trans.description)
                        if (trans.category != null) {
                            DetailRow(Icons.Default.Category, stringResource(R.string.category), trans.category)
                        }
                        DetailRow(Icons.Default.CalendarToday, stringResource(R.string.pdf_date), dateFormatter.format(Date(trans.timestamp)))
                        if (trans.dueDate != null) {
                            DetailRow(Icons.Default.Event, stringResource(R.string.due_date), dueDateFormatter.format(Date(trans.dueDate)))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons
                Button(
                    onClick = { onViewClient(trans.clientId) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = OrangeAction),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OrangeAction)
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.view_client_profile), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = BackgroundGray,
            shape = CircleShape,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = TextGray)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextGray)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
    }
}

@Composable
private fun getTransactionStatus(transaction: com.ilgnergames.cadernodefiado.data.model.Transaction): Triple<String, Color, Color> {
    val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    now.set(Calendar.HOUR_OF_DAY, 0)
    now.set(Calendar.MINUTE, 0)
    now.set(Calendar.SECOND, 0)
    now.set(Calendar.MILLISECOND, 0)
    val todayUtc = now.timeInMillis

    return when {
        transaction.isPaid || transaction.amount < 0 -> Triple(stringResource(R.string.status_paid), CreditGreen, Color(0xFFC8E6C9))
        transaction.dueDate == null -> Triple(stringResource(R.string.status_open), TextGray, SearchBarGray)
        transaction.dueDate!! < todayUtc -> Triple(stringResource(R.string.status_overdue), DebtRed, Color(0xFFFFEBEE))
        transaction.dueDate!! == todayUtc -> Triple(stringResource(R.string.status_due_today), Color(0xFFE65100), Color(0xFFFFF3E0))
        else -> Triple(stringResource(R.string.status_pending), Color(0xFF1976D2), Color(0xFFE3F2FD))
    }
}
