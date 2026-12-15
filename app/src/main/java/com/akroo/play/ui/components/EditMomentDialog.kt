package com.akroo.play.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.data.model.AkrooMoment
import com.akroo.play.data.model.MomentCategory
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender

/**
 * AKROO NEXUS EditMomentDialog
 * Allows renaming a saved moment and updating its category
 * with quick preset suggestions and category chips.
 */
@Composable
fun EditMomentDialog(
    moment: AkrooMoment,
    onDismiss: () -> Unit,
    onSave: (newName: String, newCategory: String?) -> Unit
) {
    var nameText by remember { mutableStateOf(moment.momentName) }
    var selectedCategory by remember { mutableStateOf(moment.category) }

    val quickSuggestions = remember {
        listOf(
            "Best Fight Scene",
            "Favourite Moment",
            "Funny Scene",
            "Epic Entry",
            "Emotional Scene",
            "Plot Twist",
            "Signature Dialogue"
        )
    }

    val categories = remember { MomentCategory.values().toList() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusDeepSurface,
        titleContentColor = NexusPrimaryText,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NexusElevatedSurface)
                        .border(1.dp, NexusBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NexusSoftLavender,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "Edit Moment",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "${moment.videoTitle} • ${moment.formattedPosition}",
                    style = MaterialTheme.typography.bodySmall.copy(color = NexusSecondaryText),
                    maxLines = 1
                )

                // Moment Name input
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Moment Name") },
                    placeholder = { Text("e.g. Best Fight Scene") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NexusRoyalPurple,
                        unfocusedBorderColor = NexusBorder,
                        focusedLabelColor = NexusSoftLavender,
                        unfocusedLabelColor = NexusSecondaryText,
                        focusedTextColor = NexusPrimaryText,
                        unfocusedTextColor = NexusPrimaryText,
                        focusedContainerColor = NexusElevatedSurface,
                        unfocusedContainerColor = NexusElevatedSurface,
                        cursorColor = NexusRoyalPurple
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick Suggestions Row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick Suggestions",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = NexusSecondaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickSuggestions.forEach { suggestion ->
                            val isSelected = nameText == suggestion
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NexusRoyalPurple else NexusElevatedSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) NexusRoyalPurple else NexusBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { nameText = suggestion }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) Color.White else NexusPrimaryText,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            }
                        }
                    }
                }

                // Category Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = NexusSecondaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = selectedCategory.equals(cat.name, ignoreCase = true) ||
                                selectedCategory.equals(cat.displayName, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NexusRoyalPurple else NexusElevatedSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) NexusRoyalPurple else NexusBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        selectedCategory = if (isSelected) null else cat.displayName
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = cat.displayName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSelected) Color.White else NexusPrimaryText,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(nameText.trim(), selectedCategory)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NexusRoyalPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Changes", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = NexusSecondaryText)
            ) {
                Text("Cancel")
            }
        }
    )
}
