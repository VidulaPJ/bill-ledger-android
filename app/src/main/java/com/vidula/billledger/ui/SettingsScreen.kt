package com.vidula.billledger.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import com.vidula.billledger.data.AppSettings
import java.text.DateFormat
import java.util.Date

@Composable
fun SettingsScreen(
    s: AppSettings, onChange: ((AppSettings) -> AppSettings) -> Unit,
    onLinkExcel: () -> Unit, onUnlink: () -> Unit, onSyncNow: () -> Unit, onExportCopy: () -> Unit, onImport: () -> Unit,
) {
    val l = LocalLedger.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 20.dp))

        SectionTitle("Excel workbook")
        LedgerCard {
            if (s.excelUri.isNotBlank()) {
                Text("Linked: ${s.excelName.ifBlank { "workbook" }}", fontWeight = FontWeight.SemiBold)
                Text(
                    "Rewritten after every bill you add, edit or delete" + if (s.lastExcelSync > 0) " · last updated ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(s.lastExcelSync))}" else "",
                    color = l.mute, style = MaterialTheme.typography.labelMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                    Button(onClick = onSyncNow) { Text("Update now") }
                    OutlinedButton(onClick = onUnlink) { Text("Unlink") }
                }
            } else {
                Text("Create a workbook in Downloads, Google Drive or anywhere on your phone. The app keeps it up to date after every change.", color = l.mute)
                Button(onClick = onLinkExcel, modifier = Modifier.padding(top = 10.dp)) { Text("Create & link workbook") }
            }
            Text("Sheets: Bills, Items, Item by month, Item by year, Category by month. The summary sheets use formulas, so rows you add in Excel are counted too.",
                color = l.mute, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                TextButton(onClick = onExportCopy) { Text("Save a copy") }
                TextButton(onClick = onImport) { Text("Load from Excel") }
            }
        }

        SectionTitle("Reading bills")
        Text("Bills are read on this phone, offline. Photos and data never leave your device. If an item name comes out wrong, tap the bill in the Bills tab to fix it.",
            color = l.mute)

        SectionTitle("Main currency")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("AED", "USD", "EUR", "GBP", "INR", "SAR").forEach { c ->
                FilterChip(selected = s.currency == c, onClick = { onChange { it.copy(currency = c) } }, label = { Text(c) })
            }
        }
        Text("Totals and charts count bills in this currency.", color = l.mute, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))

        SectionTitle("About")
        val context = LocalContext.current
        val uri = LocalUriHandler.current
        val version = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "" }
        Text("Bill Ledger $version · made by Vidula", fontWeight = FontWeight.SemiBold)
        Text("Your bills are kept only on this phone and are not copied to any cloud backup. To keep a backup or move to a new phone, link an Excel workbook above (Google Drive works well), then use Load from Excel on the new phone.",
            color = l.mute, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
        // these open the phone's browser or email app; Bill Ledger itself has no internet access
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { runCatching { uri.openUri(SITE) } }) { Text("Website & updates") }
            TextButton(onClick = { runCatching { uri.openUri(FEEDBACK) } }) { Text("Send feedback") }
            TextButton(onClick = { runCatching { uri.openUri("$SITE" + "privacy.html") } }) { Text("Privacy") }
        }
        Spacer(Modifier.height(40.dp))
    }
}

private const val SITE = "https://vidulapj.github.io/bill-ledger/"
private const val FEEDBACK = "mailto:vidula.rane0306@gmail.com?subject=Bill%20Ledger%20feedback"
