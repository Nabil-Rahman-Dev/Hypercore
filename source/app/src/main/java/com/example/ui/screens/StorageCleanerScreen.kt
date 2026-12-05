package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tools.FoundFile
import com.example.tools.ReportBuilder
import com.example.ui.components.OnResume
import com.example.ui.components.SectionCard
import com.example.ui.components.ToolScaffold
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.tr
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel
import com.example.viewmodel.ToolsViewModel

@Composable
fun StorageCleanerScreen(
  viewModel: HyperCoreViewModel,
  tools: ToolsViewModel,
  modifier: Modifier = Modifier
) {
  val st by tools.storage.collectAsStateWithLifecycle()
  val context = LocalContext.current
  var confirmDelete by remember { mutableStateOf(false) }

  val permLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { tools.refreshStoragePermission() }

  OnResume { tools.refreshStoragePermission() }

  val title = tr("Storage Cleaner", "স্টোরেজ ক্লিনার")
  val subtitle = tr("Large files, old APKs, duplicates", "বড় ফাইল, পুরনো APK, ডুপ্লিকেট")
  val sizeBySelected = remember(st.result, st.selected) {
    val r = st.result
    if (r == null) 0L else {
      val all = HashMap<String, Long>()
      r.large.forEach { all[it.path] = it.sizeBytes }
      r.apks.forEach { all[it.path] = it.sizeBytes }
      r.duplicates.forEach { g -> g.forEach { all[it.path] = it.sizeBytes } }
      st.selected.sumOf { all[it] ?: 0L }
    }
  }

  ToolScaffold(
    title = title,
    subtitle = subtitle,
    onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
    modifier = modifier
  ) {
    if (!st.hasAccess) {
      item(key = "perm") {
        SectionCard(title = tr("Permission needed", "অনুমতি দরকার"), icon = Icons.Filled.CleaningServices) {
          Text(
            tr(
              "To find big files, APKs and duplicates, HyperCore needs access to your files. Nothing is uploaded; files are only deleted when you select them and confirm.",
              "বড় ফাইল, APK ও ডুপ্লিকেট খুঁজতে HyperCore-এর ফাইল অ্যাক্সেস লাগবে। কিছুই আপলোড হয় না; আপনি নিজে বেছে নিশ্চিত করলে তবেই ফাইল মুছবে।"
            ),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(Modifier.height(12.dp))
          Button(onClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
              try {
                context.startActivity(
                  Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}"))
                )
              } catch (_: Exception) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
              }
            } else {
              permLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE))
            }
          }) { Text(tr("Grant file access", "ফাইল অ্যাক্সেস দিন")) }
        }
      }
      return@ToolScaffold
    }

    item(key = "scan") {
      SectionCard(title = tr("Scan", "স্ক্যান"), icon = Icons.Filled.CleaningServices) {
        if (st.scanning) {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          Spacer(Modifier.height(8.dp))
          Text(
            tr("Scanned ${st.filesScanned} files...", "${st.filesScanned}টি ফাইল স্ক্যান হয়েছে..."),
            fontSize = 13.sp
          )
          Spacer(Modifier.height(8.dp))
          OutlinedButton(onClick = { tools.cancelScan() }) { Text(tr("Cancel", "বাতিল")) }
        } else {
          Button(onClick = { tools.scanStorage() }, modifier = Modifier.fillMaxWidth()) {
            Text(if (st.result == null) tr("Start scan", "স্ক্যান শুরু") else tr("Scan again", "আবার স্ক্যান"))
          }
          st.result?.let {
            Spacer(Modifier.height(8.dp))
            Text(
              tr("${it.filesScanned} files checked", "${it.filesScanned}টি ফাইল দেখা হয়েছে"),
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }

    val msg = st.message
    if (msg != null) {
      item(key = "msg") {
        val parts = msg.split(":")
        val text = if (parts.size == 3 && parts[0] == "DELETED") {
          tr(
            "Deleted ${parts[1]} files, freed ${ReportBuilder.formatBytes(parts[2].toLongOrNull() ?: 0L)}.",
            "${parts[1]}টি ফাইল মোছা হয়েছে, ${ReportBuilder.formatBytes(parts[2].toLongOrNull() ?: 0L)} খালি হয়েছে।"
          )
        } else msg
        Card(colors = CardDefaults.cardColors(containerColor = StatusGreen.copy(alpha = 0.15f))) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(text, fontSize = 13.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { tools.dismissStorageMessage() }) { Text("OK") }
          }
        }
      }
    }

    val r = st.result ?: return@ToolScaffold

    if (r.large.isNotEmpty() || r.apks.isNotEmpty() || r.duplicates.isNotEmpty()) {
      item(key = "actions") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = { tools.selectAllApks() }, modifier = Modifier.weight(1f), enabled = r.apks.isNotEmpty()) {
            Text(tr("Select APKs", "APK বাছুন"), fontSize = 12.sp, maxLines = 1)
          }
          OutlinedButton(onClick = { tools.selectDuplicateCopies() }, modifier = Modifier.weight(1f), enabled = r.duplicates.isNotEmpty()) {
            Text(tr("Select copies", "কপি বাছুন"), fontSize = 12.sp, maxLines = 1)
          }
          OutlinedButton(onClick = { tools.clearSelection() }, modifier = Modifier.weight(1f), enabled = st.selected.isNotEmpty()) {
            Text(tr("Clear", "মুছুন"), fontSize = 12.sp, maxLines = 1)
          }
        }
      }
      item(key = "deletebtn") {
        Button(
          onClick = { confirmDelete = true },
          enabled = st.selected.isNotEmpty(),
          colors = ButtonDefaults.buttonColors(containerColor = StatusRed),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            tr(
              "Delete ${st.selected.size} selected (${ReportBuilder.formatBytes(sizeBySelected)})",
              "${st.selected.size}টি মুছুন (${ReportBuilder.formatBytes(sizeBySelected)})"
            )
          )
        }
      }
    } else {
      item(key = "clean") {
        Text(
          tr("Nothing to clean. Your storage looks tidy!", "পরিষ্কার করার কিছু নেই। আপনার স্টোরেজ গোছানো!"),
          fontSize = 14.sp
        )
      }
    }

    if (r.large.isNotEmpty()) {
      item(key = "h_large") { SectionHeader(tr("Large files (50 MB+)", "বড় ফাইল (৫০ MB+)")) }
      items(r.large, key = { "L:" + it.path }) { f ->
        FileRow(f, f.path in st.selected) { tools.toggleSelected(f.path) }
      }
    }
    if (r.apks.isNotEmpty()) {
      item(key = "h_apk") { SectionHeader(tr("APK files", "APK ফাইল")) }
      items(r.apks, key = { "A:" + it.path }) { f ->
        FileRow(f, f.path in st.selected) { tools.toggleSelected(f.path) }
      }
    }
    if (r.duplicates.isNotEmpty()) {
      item(key = "h_dup") {
        SectionHeader(tr("Duplicate files (identical content)", "ডুপ্লিকেট ফাইল (একই কন্টেন্ট)"))
      }
      r.duplicates.take(50).forEachIndexed { idx, group ->
        item(key = "DG$idx") {
          Text(
            tr(
              "Group ${idx + 1}: ${group.size} copies × ${ReportBuilder.formatBytes(group[0].sizeBytes)}",
              "গ্রুপ ${idx + 1}: ${group.size}টি কপি × ${ReportBuilder.formatBytes(group[0].sizeBytes)}"
            ),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
          )
        }
        items(group, key = { "D$idx:" + it.path }) { f ->
          FileRow(f, f.path in st.selected) { tools.toggleSelected(f.path) }
        }
      }
    }
  }

  if (confirmDelete) {
    AlertDialog(
      onDismissRequest = { confirmDelete = false },
      title = { Text(tr("Delete files?", "ফাইল মুছবেন?")) },
      text = {
        Text(
          tr(
            "${st.selected.size} files (${ReportBuilder.formatBytes(sizeBySelected)}) will be permanently deleted. This cannot be undone.",
            "${st.selected.size}টি ফাইল (${ReportBuilder.formatBytes(sizeBySelected)}) চিরতরে মুছে যাবে। এটি আর ফেরানো যাবে না।"
          )
        )
      },
      confirmButton = {
        TextButton(onClick = {
          confirmDelete = false
          tools.deleteSelected()
        }) { Text(tr("Delete", "মুছুন"), color = StatusRed) }
      },
      dismissButton = {
        TextButton(onClick = { confirmDelete = false }) { Text(tr("Cancel", "বাতিল")) }
      }
    )
  }
}

@Composable
private fun SectionHeader(text: String) {
  Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
}

@Composable
private fun FileRow(file: FoundFile, checked: Boolean, onToggle: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onToggle)
      .padding(vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Checkbox(checked = checked, onCheckedChange = { onToggle() })
    Column(modifier = Modifier.weight(1f)) {
      Text(file.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text(
        file.path.substringBeforeLast('/'),
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
    Spacer(Modifier.width(8.dp))
    Text(ReportBuilder.formatBytes(file.sizeBytes), fontSize = 12.sp, fontWeight = FontWeight.Bold)
  }
}
