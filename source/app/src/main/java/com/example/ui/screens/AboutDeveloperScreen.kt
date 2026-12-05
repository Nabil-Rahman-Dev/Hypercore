package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionCard
import com.example.ui.theme.DeveloperGold
import com.example.ui.theme.StatusGreen
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HyperCoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutDeveloperScreen(
  viewModel: HyperCoreViewModel,
  onOpenThemePicker: () -> Unit,
  modifier: Modifier = Modifier
) {
  val theme by viewModel.currentTheme.collectAsStateWithLifecycle()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "About & Developer",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
          )
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            modifier = Modifier.testTag("about_back_button")
          ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = modifier.testTag("about_developer_screen")
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

      // 1. Developer Branding Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("developer_highlight_card"),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
          )
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Box(
              modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "NR",
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Nabil Rahman",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified Architect",
                tint = DeveloperGold,
                modifier = Modifier.size(20.dp)
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = "Lead Architect & Developer",
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
              Text(
                text = "“HyperCore — Know Your Device. Secure It. Optimize It.”",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
              )
            }
          }
        }
      }

      // 2. Application Architecture & Mission
      item {
        SectionCard(title = "Mission & Architectural Principles", icon = Icons.Filled.Code) {
          Text(
            text = "HyperCore is an enterprise-grade device intelligence and performance diagnostics platform engineered specifically for modern Android. Built with 100% Kotlin and Jetpack Compose Material 3, HyperCore provides transparency into hardware metrics while prioritizing device safety, user consent, and Android-supported optimizations.",
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // 3. Safety Rules & Commitments
      item {
        SectionCard(title = "Hardware Safety Commitments", icon = Icons.Filled.Security) {
          val rules = listOf(
            "Never deletes personal user files or photos without explicit permission.",
            "Never silently alters critical system configurations.",
            "Strictly respects Android security sandboxes and permission boundaries.",
            "Never bypasses hardware thermal throttling safeguards.",
            "Never forces dangerous, unsupported kernel overclocking or voltage spikes.",
            "Clearly and automatically identifies unsupported features per device.",
            "Provides instant restore functionality for optimizations."
          )

          rules.forEachIndexed { idx, rule ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.Top
            ) {
              Text(
                text = "${idx + 1}.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = StatusGreen,
                modifier = Modifier.width(22.dp)
              )
              Text(
                text = rule,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      // 4. Suite Metadata & Theme Switcher
      item {
        SectionCard(title = "Application Specifications", icon = Icons.Filled.Palette) {
          InfoRow("Suite Name", "HyperCore")
          InfoRow("Lead Developer", "Nabil Rahman", valueColor = MaterialTheme.colorScheme.primary)
          InfoRow("Software Version", "1.0.0 (Release Build 36)")
          InfoRow("Current Theme", theme.displayName)
          InfoRow("Platform Engine", "Android Jetpack Compose M3")

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = onOpenThemePicker,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("about_change_theme_button"),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary
            )
          ) {
            Icon(Icons.Filled.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Switch Theme (${theme.displayName})", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
