package com.example.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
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
import com.example.tools.AppManager
import com.example.tools.ReportBuilder
import com.example.ui.components.OnResume
import com.example.ui.components.SectionCard
import com.example.ui.components.ToolScaffold
import com.example.ui.theme.StatusRed
import com.example.ui.tr
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppSort
import com.example.viewmodel.HyperCoreViewModel
import com.example.viewmodel.ToolsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppManagerScreen(
  viewModel: HyperCoreViewModel,
  tools: ToolsViewModel,
  modifier: Modifier = Modifier
) {
  val st by tools.apps.collectAsStateWithLifecycle()
  val context = LocalContext.current

  LaunchedEffect(Unit) { tools.loadApps() }
  OnResume { if (!st.loading) tools.loadApps() }

  val visible = remember(st.apps, st.sort, st.query) {
    val q = st.query.trim().lowercase()
    val filtered = if (q.isEmpty()) st.apps else st.apps.filter {
      it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
    }
    when (st.sort) {
      AppSort.SIZE -> filtered.sortedByDescending { it.sizeBytes }
      AppSort.NAME -> filtered.sortedBy { it.label.lowercase() }
      AppSort.LAST_USED -> filtered.sortedBy { if (it.lastUsedMs == 0L) Long.MAX_VALUE else it.lastUsedMs }
    }
  }

  val title = tr("App Manager", "অ্যাপ ম্যানেজার")
  val subtitle = tr("${st.apps.size} user apps", "${st.apps.size}টি ইউজার অ্যাপ")

  ToolScaffold(
    title = title,
    subtitle = subtitle,
    onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
    modifier = modifier
  ) {
    if (!st.usageAccess) {
      item(key = "usage") {
        SectionCard(title = tr("More accurate info", "আরও সঠিক তথ্য"), icon = Icons.Filled.Apps) {
          Text(
            tr(
              "Allow Usage Access to see real app size and when each app was last used. Without it, only the APK size is shown.",
              "প্রতিটি অ্যাপের আসল সাইজ ও শেষ ব্যবহারের সময় দেখতে Usage Access দিন। না দিলে শুধু APK সাইজ দেখাবে।"
            ),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(Modifier.height(10.dp))
          Button(onClick = { context.startActivity(AppManager.usageAccessIntent()) }) {
            Text(tr("Open Usage Access settings", "Usage Access সেটিংস খুলুন"))
          }
        }
      }
    }

    item(key = "search") {
      Column {
        OutlinedTextField(
          value = st.query,
          onValueChange = { tools.setQuery(it) },
          singleLine = true,
          label = { Text(tr("Search apps", "অ্যাপ খুঁজুন")) },
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = st.sort == AppSort.SIZE,
            onClick = { tools.setSort(AppSort.SIZE) },
            label = { Text(tr("Size", "সাইজ")) }
          )
          FilterChip(
            selected = st.sort == AppSort.NAME,
            onClick = { tools.setSort(AppSort.NAME) },
            label = { Text(tr("Name", "নাম")) }
          )
          FilterChip(
            selected = st.sort == AppSort.LAST_USED,
            onClick = { tools.setSort(AppSort.LAST_USED) },
            label = { Text(tr("Least used", "কম ব্যবহৃত")) },
            enabled = st.usageAccess
          )
        }
      }
    }

    if (st.loading && st.apps.isEmpty()) {
      item(key = "loading") {
        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      }
    }

    items(visible, key = { it.packageName }) { app ->
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
          Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
              Text(app.label, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(
                app.packageName,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Text(
              (if (app.sizeIsExact) "" else "≈ ") + ReportBuilder.formatBytes(app.sizeBytes),
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
          }
          Spacer(Modifier.height(6.dp))
          val lastUsed = if (app.lastUsedMs > 0L) {
            DateUtils.getRelativeTimeSpanString(app.lastUsedMs, System.currentTimeMillis(), DateUtils.DAY_IN_MILLIS).toString()
          } else tr("unknown", "অজানা")
          Text(
            tr(
              "Last used: $lastUsed  •  ${app.grantedPermissions} permissions granted",
              "শেষ ব্যবহার: $lastUsed  •  ${app.grantedPermissions}টি পারমিশন দেওয়া"
            ),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { context.startActivity(AppManager.appInfoIntent(app.packageName)) }) {
              Text(tr("App info", "অ্যাপ তথ্য"), fontSize = 12.sp)
            }
            OutlinedButton(onClick = { context.startActivity(AppManager.uninstallIntent(app.packageName)) }) {
              Text(tr("Uninstall", "আনইনস্টল"), fontSize = 12.sp, color = StatusRed)
            }
          }
        }
      }
    }
  }
}
