package ca.uwaterloo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Tax Line Data Class
data class TaxLine(
    val lineNumber: String,
    val title: String,
    val amount: String,
    val receiptCount: Int
)
// For some reason required to use TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDataScreen(onBack: () -> Unit) {
    // Sample Tax Lines
    val taxLines = listOf(
        TaxLine("8521", "Motor vehicle expenses", "$2450.00", 12),
        TaxLine("8810", "Business-use-of-home", "$1800.00", 6),
        TaxLine("33099", "Medical expenses", "$750.00", 5),
        TaxLine("34900", "Donations", "$500.00", 3),
        TaxLine("9270", "Office expenses", "$1200.00", 8)
    )

    Scaffold(
        // Top row with back button and header
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Export Data", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2563EB)),
                // Added this so there isn't such a massive gap at the top. Might delete
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) {
        // Part of scaffold requirements
        paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // TODO: Decide whether to have the deductible + date scroll too
                // Total Deductible Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Deductible", fontSize = 14.sp, color = Color.Gray)
                            Text("$6700.00", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                            Text("From 34 receipts", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }

                // Date Picker Row
                item {
                    Text("Export Period", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DateBox("01/01/2025")
                        Text("to", fontSize = 14.sp, color = Color.Gray)
                        DateBox("12/31/2025")
                    }
                }

                item {
                    Text("Aggregated by CRA Tax Lines", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                // Tax Line Items
                items(taxLines) { line ->
                    TaxLineCard(line)
                }
            }

            // Export CSV and PDF Buttons
            Column(modifier = Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Export CSV Button
                Button(
                    onClick = { /* Export CSV */ },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export CSV (By Tax Line)", fontWeight = FontWeight.SemiBold)
                }

                // Export PDF button
                OutlinedButton(
                    onClick = { /* Export PDF */ },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    border = BorderStroke(1.dp, Color(0xFF2563EB)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export PDF Summary", color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// Tax Line Card
@Composable
fun TaxLineCard(line: TaxLine) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Line ${line.lineNumber}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(line.title, fontSize = 12.sp, color = Color.Gray)
                }
                Text(line.amount, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = Color(0xFFF3F4F6))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(6.dp), shape = RoundedCornerShape(3.dp), color = Color(0xFF3B82F6)) {}
                Spacer(Modifier.width(8.dp))
                Text("${line.receiptCount} receipts aggregated", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

// Date Boxes for filtering
@Composable
fun DateBox(date: String) {
    Surface(
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        shape = RoundedCornerShape(8.dp),
        color = Color.White
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(date, fontSize = 14.sp, color = Color.Black)
            Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(18.dp), tint = Color.Gray)
        }
    }
}

// Preview Block
@Preview
@Composable
fun ExportDataScreenPreview() {
    MaterialTheme {
        ExportDataScreen(onBack = {})
    }
}