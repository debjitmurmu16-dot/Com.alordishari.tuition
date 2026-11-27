package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.DefaultCatalog
import com.example.data.StudyMaterial
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusBramhastraGreen
import com.example.ui.theme.StatusComingSoonOrange

@Composable
fun LearnScreen(
    materials: List<StudyMaterial>,
    isShaktimanActive: Boolean,
    language: AppLanguage,
    onRenewShaktiman: () -> Unit,
    onOpenAiAssistant: () -> Unit
) {
    var selectedClass by remember { mutableStateOf("All") }
    var selectedType by remember { mutableStateOf("ALL") }
    var activeMaterial by remember { mutableStateOf<StudyMaterial?>(null) }

    val classFilters = remember { listOf("All") + DefaultCatalog.classOptions }
    val typeFilters = remember { listOf("ALL", "VIDEO", "PDF", "NOTES", "ASSIGNMENT") }

    val filtered = remember(materials, selectedClass, selectedType) {
        materials.filter { mat ->
            val matchClass = selectedClass == "All" || mat.classLevel.equals(selectedClass, ignoreCase = true)
            val matchType = selectedType == "ALL" || mat.materialType == selectedType
            matchClass && matchType
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("learn_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (language == AppLanguage.BN) "পড়াশোনা ও স্টাডি লাইব্রেরি" else "Bilingual Learning Hub",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Class V–XII Video Lessons, PDF Library, Handwritten Notes & Assignments",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Class V–XII Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(classFilters) { cls ->
                    FilterChip(
                        selected = selectedClass == cls,
                        onClick = { selectedClass = cls },
                        label = { Text(cls) }
                    )
                }
            }
        }

        // Material Type Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(typeFilters) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = {
                            Text(
                                when (type) {
                                    "VIDEO" -> "Videos"
                                    "PDF" -> "PDF Library"
                                    "NOTES" -> "Handwritten Notes"
                                    "ASSIGNMENT" -> "Assignments"
                                    else -> "All Resources"
                                }
                            )
                        }
                    )
                }
            }
        }

        // Shaktiman Course Access Gate Banner
        if (!isShaktimanActive) {
            item {
                LiquidGlassCard(darkSurface = true, goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SHAKTIMAN COURSE Exclusive Content Locked",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldBright
                            )
                            Text(
                                text = "Requires active 1-month Shaktiman validity (Asia/Kolkata). Enrol or renew anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onRenewShaktiman,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Enrol", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id.ifBlank { it.title } }) { mat ->
            val locked = mat.courseCategory == "SHAKTIMAN" && !isShaktimanActive
            val icon = when (mat.materialType) {
                "VIDEO" -> Icons.Default.PlayCircle
                "PDF" -> Icons.Default.Description
                "ASSIGNMENT" -> Icons.Default.Assignment
                else -> Icons.Default.EditNote
            }
            LiquidGlassCard(
                goldAccent = mat.courseCategory == "SHAKTIMAN",
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (locked) onRenewShaktiman() else activeMaterial = mat
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (locked) Icons.Default.Lock else icon,
                        contentDescription = mat.materialType,
                        tint = when {
                            locked -> StatusComingSoonOrange
                            mat.courseCategory == "SHAKTIMAN" -> GoldRoyal
                            else -> RoyalBlue
                        },
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadgePill(mat.classLevel, RoyalBlue.copy(alpha = 0.12f), RoyalBlue)
                            StatusBadgePill(mat.materialType, StatusBramhastraGreen.copy(alpha = 0.12f), StatusBramhastraGreen)
                            if (mat.courseCategory == "SHAKTIMAN") {
                                StatusBadgePill(
                                    if (locked) "SHAKTIMAN LOCKED" else "SHAKTIMAN ✓",
                                    GoldBright.copy(alpha = 0.25f),
                                    NavyDeep
                                )
                            }
                        }
                        Text(
                            text = if (language == AppLanguage.BN && mat.bengaliTitle.isNotBlank()) mat.bengaliTitle else mat.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${mat.chapter}  •  ${mat.durationMinutes} min",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (locked) "Renew or enrol in SHAKTIMAN COURSE to unlock this lesson." else mat.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    activeMaterial?.let { mat ->
        AlertDialog(
            onDismissRequest = { activeMaterial = null },
            title = { Text(mat.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${mat.classLevel} • ${mat.chapter} • ${mat.materialType}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalBlue
                    )
                    Text(
                        text = mat.contentBody.ifBlank { mat.summary },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    activeMaterial = null
                    onOpenAiAssistant()
                }) {
                    Text("Ask ALOR AI")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeMaterial = null }) {
                    Text("Close")
                }
            }
        )
    }
}
