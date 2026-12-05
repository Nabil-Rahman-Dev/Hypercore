package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionCard
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityCenterScreen(
  viewModel: HyperCoreViewModel,
  modifier: Modifier = Modifier
) {
  val audit by viewModel.securityAudit.collectAsStateWithLifecycle()
  val isScanning by viewModel.isSecurityScanning.collectAsStateWithLifecycle()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Security Center",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Device Integrity & Privacy Audit",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            modifier = Modifier.testTag("security_back_button")
          ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { viewModel.refreshSecurityAudit() },
            modifier = Modifier.testTag("security_rescan_button")
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = "Rescan")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = modifier.testTag("security_center_screen")
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

      // 1. Overall Security Score Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            if (isScanning) {
              CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                color = MaterialTheme.colorScheme.primary
              )
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = "Auditing device security & permissions...",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            } else {
              val score = audit?.score ?: 100
              val scoreColor = when {
                score >= 85 -> StatusGreen
                score >= 60 -> StatusYellow
                else -> StatusRed
              }

              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(96.dp)
              ) {
                CircularProgressIndicator(
                  progress = { 1f },
                  modifier = Modifier.size(96.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  strokeWidth = 9.dp
                )
                CircularProgressIndicator(
                  progress = { score / 100f },
                  modifier = Modifier.size(96.dp),
                  color = scoreColor,
                  strokeWidth = 9.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = "$score",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = "/100",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Surface(
                color = scoreColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text(
                  text = audit?.riskLevel ?: "Auditing",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = scoreColor,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              Text(
                text = "Read-only security assessment based on Android permission hierarchy and system developer exposure.",
                fontSize = 11.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // 2. System Settings & Lock Status
      item {
        SectionCard(title = "System Security Checks", icon = Icons.Filled.Shield) {
          audit?.let { a ->
            InfoRow(
              label = "Screen Lock Status",
              value = if (a.screenLockSecure) "Configured & Protected" else "No Lock Configured",
              valueColor = if (a.screenLockSecure) StatusGreen else StatusRed
            )
            InfoRow(
              label = "Storage Encryption",
              value = if (a.deviceEncrypted) "Hardware Encrypted" else "Unencrypted",
              valueColor = if (a.deviceEncrypted) StatusGreen else StatusRed
            )
            InfoRow(
              label = "USB Debugging (ADB)",
              value = if (a.adbEnabled) "Active (Exposed)" else "Disabled (Secure)",
              valueColor = if (a.adbEnabled) StatusYellow else StatusGreen
            )
            InfoRow(
              label = "Developer Options",
              value = if (a.developerOptionsEnabled) "Unlocked" else "Locked",
              valueColor = if (a.developerOptionsEnabled) StatusYellow else StatusGreen
            )
          }
        }
      }

      // 3. Application Permission Audit
      item {
        SectionCard(title = "Application Permissions Overview", icon = Icons.Filled.Security) {
          audit?.let { a ->
            InfoRow("User Apps Audited", "${a.appsAuditedCount} Applications")
            InfoRow(
              "High-Privilege Apps (3+ sensors)",
              "${a.highRiskAppsCount} Applications",
              valueColor = if (a.highRiskAppsCount > 5) StatusYellow else StatusGreen
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Sensitive Permission Demands:",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              a.permissionDistribution.forEach { (perm, count) ->
                Surface(
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                  Column(
                    modifier = Modifier.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Text(
                      text = "$count",
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                      text = perm,
                      fontSize = 9.sp,
                      maxLines = 1,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 4. Security Findings & Recommendations
      item {
        Text(
          text = "Security Findings & Audit Report",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(top = 6.dp)
        )
      }

      items(audit?.issues ?: emptyList()) { issue ->
        val iconColor = when (issue.severity) {
          "High" -> StatusRed
          "Medium" -> StatusYellow
          "Low" -> StatusYellow
          else -> StatusGreen
        }

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          )
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.Top
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = if (issue.severity in listOf("High", "Medium")) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = issue.title,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Surface(
                  color = iconColor.copy(alpha = 0.15f),
                  shape = RoundedCornerShape(6.dp)
                ) {
                  Text(
                    text = issue.severity,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = iconColor,
                    softWrap = false,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(4.dp))

              Text(
                text = issue.description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(6.dp))

              Text(
                text = "Recommendation: ${issue.recommendation}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }
    }
  }
}
