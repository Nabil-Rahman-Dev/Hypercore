package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.core.PerformanceBooster
import com.example.model.BoostResult
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.DeveloperGold
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.viewmodel.BoostState

@Composable
fun BoostDialog(
  boostState: BoostState,
  boostProgress: Float,
  boostStepText: String,
  lastResult: BoostResult?,
  onDismiss: () -> Unit,
  onExecute: () -> Unit,
  onRestore: () -> Unit
) {
  Dialog(onDismissRequest = {
    if (boostState != BoostState.RUNNING) onDismiss()
  }) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("boost_dialog"),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
      ),
      border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        when (boostState) {
          BoostState.PREVIEW -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.Speed,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Safe Performance Boost",
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
              IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Close")
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = "HyperCore cleans only this app's own cache and memory, then shows the real before/after RAM numbers. Android does not allow apps to close other apps. No personal data is deleted.",
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "Optimization Actions Planned:",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.fillMaxWidth(),
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            val opts = PerformanceBooster.getSupportedOptimizations()
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .verticalScroll(rememberScrollState())
            ) {
              opts.forEach { opt ->
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                  colors = CardDefaults.cardColors(
                    containerColor = StatusGreen.copy(alpha = 0.08f)
                  ),
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Text(
                        text = opt.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                          .weight(1f)
                          .padding(end = 6.dp)
                      )
                      Surface(
                        color = StatusGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                      ) {
                        Text(
                          text = if (opt.isSupported) "ACTIVE" else "N/A",
                          fontSize = 10.sp,
                          fontWeight = FontWeight.ExtraBold,
                          color = if (opt.isSupported) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                          softWrap = false,
                          maxLines = 1,
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                      }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                      text = opt.description,
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                  .weight(1f)
                  .testTag("boost_cancel_button")
              ) {
                Text("Cancel")
              }
              Button(
                onClick = onExecute,
                modifier = Modifier
                  .weight(1.5f)
                  .testTag("boost_confirm_button"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary
                )
              ) {
                Text("Authorize & Boost", fontWeight = FontWeight.Bold)
              }
            }
          }

          BoostState.RUNNING -> {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator(
              modifier = Modifier.size(56.dp),
              color = MaterialTheme.colorScheme.primary,
              strokeWidth = 5.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = "Optimizing Device Resources...",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = boostStepText,
              fontSize = 12.sp,
              textAlign = TextAlign.Center,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
              progress = { boostProgress },
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp)),
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
          }

          BoostState.SUCCESS -> {
            Box(
              modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(StatusGreen.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Success",
                tint = StatusGreen,
                modifier = Modifier.size(36.dp)
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = "Device Optimization Complete",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (lastResult != null) {
              Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  InfoRow(label = "RAM Reclaimed", value = "+${lastResult.ramFreedMb} MB", valueColor = StatusGreen)
                  InfoRow(label = "Volatile Cache Purged", value = "+${"%.1f".format(lastResult.cacheClearedMb)} MB", valueColor = StatusGreen)
                  InfoRow(label = "RAM Load Before", value = "${lastResult.beforeRamPercent}%")
                  InfoRow(label = "RAM Load After", value = "${lastResult.afterRamPercent}%", valueColor = StatusGreen)
                  InfoRow(label = "SoC Temperature", value = "${lastResult.deviceTemp}°C")
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = onRestore,
                modifier = Modifier
                  .weight(1f)
                  .testTag("boost_restore_button")
              ) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Restore", fontSize = 12.sp)
              }
              Button(
                onClick = onDismiss,
                modifier = Modifier
                  .weight(1f)
                  .testTag("boost_done_button")
              ) {
                Text("Done", fontWeight = FontWeight.Bold)
              }
            }
          }

          else -> {}
        }
      }
    }
  }
}

@Composable
fun SuperPanelWarningDialog(
  stage: Int,
  countdownSeconds: Int,
  onConfirmW1: () -> Unit,
  onConfirmW2: () -> Unit,
  onConfirmFinal: () -> Unit,
  onCancel: () -> Unit
) {
  if (stage !in 1..3) return

  Dialog(onDismissRequest = onCancel) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("super_panel_warning_dialog"),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
      ),
      border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        when (stage) {
          1 -> {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(StatusYellow.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = "Warning",
                tint = StatusYellow,
                modifier = Modifier.size(32.dp)
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "SUPER PANEL — Warning 1 of 3",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = "You are requesting access to the advanced SUPER PANEL hardware inspection console.",
              fontSize = 13.sp,
              textAlign = TextAlign.Center,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = "This area displays direct hardware telemetry and advanced profiling parameters. HyperCore strictly enforces Android system security policies and prevents unsafe kernel tampering. Please read carefully before continuing.",
              fontSize = 12.sp,
              lineHeight = 17.sp,
              textAlign = TextAlign.Center,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                  .weight(1f)
                  .testTag("warning1_cancel")
              ) {
                Text("Decline")
              }
              Button(
                onClick = onConfirmW1,
                modifier = Modifier
                  .weight(1.3f)
                  .testTag("warning1_continue"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = StatusYellow
                )
              ) {
                Text("I Understand (1/3)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }

          2 -> {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(StatusRed.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = "Safety Reiteration",
                tint = StatusRed,
                modifier = Modifier.size(32.dp)
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "Hardware Safety Notice — Warning 2 of 3",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = "Device Integrity & Thermal Safeguards",
              fontSize = 13.sp,
              textAlign = TextAlign.Center,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = "1. Performance Mode only sends requests to Android (sustained performance, max refresh rate).\n2. HyperCore never changes CPU/GPU clocks, voltage or system files.\n3. Real results depend on your device and are not guaranteed.",
              fontSize = 12.sp,
              lineHeight = 18.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                  .weight(1f)
                  .testTag("warning2_cancel")
              ) {
                Text("Exit")
              }
              Button(
                onClick = onConfirmW2,
                modifier = Modifier
                  .weight(1.3f)
                  .testTag("warning2_continue"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = StatusRed
                )
              ) {
                Text("Confirm Safety (2/3)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }

          3 -> {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Timer,
                contentDescription = "Final Warning Countdown",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "Final Authorization Gate",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = "Mandatory 10-Second Safety Cooldown",
              fontSize = 13.sp,
              textAlign = TextAlign.Center,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = "The continue button is locked until the countdown reaches 0 seconds to ensure you have thoroughly reviewed device safety rules.",
              fontSize = 12.sp,
              lineHeight = 17.sp,
              textAlign = TextAlign.Center,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.padding(horizontal = 16.dp)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = if (countdownSeconds > 0) Icons.Filled.Lock else Icons.Filled.Check,
                  contentDescription = null,
                  tint = if (countdownSeconds > 0) StatusYellow else StatusGreen,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (countdownSeconds > 0) "Cooldown: $countdownSeconds seconds" else "Gate Unlocked",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (countdownSeconds > 0) StatusYellow else StatusGreen
                )
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                  .weight(1f)
                  .testTag("final_warning_cancel")
              ) {
                Text("Cancel")
              }
              Button(
                onClick = onConfirmFinal,
                enabled = countdownSeconds == 0,
                modifier = Modifier
                  .weight(1.5f)
                  .testTag("final_warning_continue"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
              ) {
                Text(
                  text = "I Understand & Continue",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ThemePickerDialog(
  currentTheme: AppThemeMode,
  onThemeSelected: (AppThemeMode) -> Unit,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Select Application Theme",
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "HyperCore features exactly 5 coordinated themes applied consistently across all screens.",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        AppThemeMode.values().forEach { mode ->
          val isSelected = mode == currentTheme
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
              .clickable { onThemeSelected(mode) }
              .testTag("theme_option_${mode.name.lowercase()}"),
            colors = CardDefaults.cardColors(
              containerColor = if (isSelected)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
              else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = mode.displayName,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = mode.description,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = "Selected",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss) {
        Text("Done")
      }
    }
  )
}
