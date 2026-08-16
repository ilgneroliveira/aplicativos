package com.ilgnergames.cadernodefiado.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilgnergames.cadernodefiado.R
import com.ilgnergames.cadernodefiado.ui.theme.*
import com.ilgnergames.cadernodefiado.viewmodel.CadernoViewModel
import java.text.NumberFormat

@Composable
fun HomeScreen(
    viewModel: CadernoViewModel,
    onViewFinances: () -> Unit,
    onAddTransaction: () -> Unit,
    onAddClient: () -> Unit
) {
    val totalToReceive by viewModel.totalToReceive.collectAsState()
    val totalOverdue by viewModel.totalOverdue.collectAsState()
    val dueTodayCount by viewModel.dueTodayCount.collectAsState()
    
    val context = LocalContext.current
    val currencyFormatter = remember { NumberFormat.getCurrencyInstance() }
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundGray,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = OrangeAction,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF212121),
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.weight(1f))
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color(0xFF212121))
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.privacy_policy)) },
                            onClick = {
                                showMenu = false
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ilgner.com.br/apps/politica-de-privacidade"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Big Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TotalCardBlue,
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = stringResource(R.string.current_balance),
                        style = MaterialTheme.typography.labelLarge,
                        color = TotalTextBlue.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currencyFormatter.format(totalToReceive),
                        style = MaterialTheme.typography.displayMedium,
                        color = TotalTextBlue,
                        fontWeight = FontWeight.Black
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = onViewFinances,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = stringResource(R.string.history), color = TotalTextBlue, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TotalTextBlue)
                    }
                }
            }

            // Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HomeStatCard(
                    label = stringResource(R.string.total_overdue),
                    value = currencyFormatter.format(totalOverdue),
                    color = DebtRed,
                    bgColor = Color(0xFFFFEBEE),
                    modifier = Modifier.weight(1f),
                    onClick = onViewFinances
                )
                HomeStatCard(
                    label = stringResource(R.string.due_today_count),
                    value = dueTodayCount.toString(),
                    color = Color(0xFFE65100),
                    bgColor = Color(0xFFFFF3E0),
                    modifier = Modifier.weight(1f),
                    onClick = onViewFinances
                )
            }

            // Quick Actions
            Text(
                text = stringResource(R.string.dashboard),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF212121)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HomeActionButton(
                    label = stringResource(R.string.new_transaction),
                    icon = Icons.Default.AddCircle,
                    color = OrangeAction,
                    modifier = Modifier.weight(1f),
                    onClick = onAddTransaction
                )
                HomeActionButton(
                    label = stringResource(R.string.new_client),
                    icon = Icons.Default.PersonAdd,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f),
                    onClick = onAddClient
                )
            }
            
            Spacer(modifier = Modifier.height(100.dp)) // Padding for bottom bar
        }
    }
}

@Composable
fun HomeStatCard(label: String, value: String, color: Color, bgColor: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun HomeActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
    }
}
