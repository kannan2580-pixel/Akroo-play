package com.akroo.play.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.data.model.AkrooMoment
import com.akroo.play.data.model.MomentCategory
import com.akroo.play.data.model.VideoItem
import com.akroo.play.data.model.ViewMode
import com.akroo.play.ui.components.EditMomentDialog
import com.akroo.play.ui.components.MomentCard
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender
import com.akroo.play.ui.theme.StatusError
import kotlinx.coroutines.launch

/**
 * AKROO MOMENTS: Complete Screen Redesign
 * Tagline: "Save the Scene. Relive the Moment."
 * Features branded header, dynamic moment count, keyword search,
 * category & video filters, sorting, responsive grid/list toggle,
 * and direct timestamp playback.
 */
@Composable
fun MomentsScreen(
    videos: List<VideoItem>,
    onMomentClick: (AkrooMoment) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = AkrooPlayApplication.instance.momentsRepository
    val moments by repository.momentsFlow.collectAsState()
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedVideoTitle by remember { mutableStateOf<String?>(null) }
    var sortNewestFirst by remember { mutableStateOf(true) }
    var viewMode by remember { mutableStateOf(ViewMode.GRID) }

    var momentToEdit by remember { mutableStateOf<AkrooMoment?>(null) }
    var momentToDelete by remember { mutableStateOf<AkrooMoment?>(null) }
    var showVideoFilterMenu by remember { mutableStateOf(false) }

    // Distinct video titles present in saved moments
    val availableVideos = remember(moments) {
        moments.map { it.videoTitle }.distinct().filter { it.isNotBlank() }
    }

    // Filter and Sort moments
    val filteredMoments = remember(
        moments,
        searchQuery,
        selectedCategory,
        selectedVideoTitle,
        sortNewestFirst
    ) {
        moments.filter { moment ->
            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                moment.momentName.contains(searchQuery, ignoreCase = true) ||
                    moment.videoTitle.contains(searchQuery, ignoreCase = true)
            }

            val matchesCategory = when {
                selectedCategory == null -> true
                selectedCategory.equals("Favourite", ignoreCase = true) ||
                    selectedCategory.equals("Favorite", ignoreCase = true) -> moment.isFavorite
                else -> moment.category.equals(selectedCategory, ignoreCase = true)
            }

            val matchesVideo = if (selectedVideoTitle == null) {
                true
            } else {
                moment.videoTitle.equals(selectedVideoTitle, ignoreCase = true)
            }

            matchesSearch && matchesCategory && matchesVideo
        }.let { list ->
            if (sortNewestFirst) {
                list.sortedByDescending { it.createdAt }
            } else {
                list.sortedBy { it.createdAt }
            }
        }
    }

    val onToggleFavorite: (AkrooMoment) -> Unit = { moment ->
        scope.launch {
            val newCategory = if (moment.isFavorite) null else MomentCategory.FAVOURITE.displayName
            repository.updateMoment(moment.id, moment.momentName, newCategory)
        }
    }

    val onShareMoment: (AkrooMoment) -> Unit = { moment ->
        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out this scene '${moment.momentName}' from '${moment.videoTitle}' at ${moment.formattedPosition} on AKROO PLAY!"
                )
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share Scene"))
        } catch (_: Exception) {}
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NexusAmoledBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header: Brand Title, Tagline & Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusAmoledBlack)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Brand Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AKROO",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = NexusPrimaryText,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 20.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "MOMENTS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = NexusSoftLavender,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.5.sp,
                                    fontSize = 14.sp
                                )
                            )
                        }
                        Text(
                            text = "Save the Scene. Relive the Moment.",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NexusSecondaryText,
                                fontSize = 11.sp
                            )
                        )
                    }

                    // Count Badge & View Toggle
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (moments.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NexusElevatedSurface)
                                    .border(1.dp, NexusBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${moments.size} ${if (moments.size == 1) "Moment" else "Moments"}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = NexusSoftLavender,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        // Grid / List View Toggle
                        IconButton(
                            onClick = {
                                viewMode = if (viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (viewMode == ViewMode.GRID) Icons.AutoMirrored.Filled.List else Icons.Rounded.GridView,
                                contentDescription = "Toggle Grid/List View",
                                tint = NexusSoftLavender,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search moments or video titles…",
                            color = NexusSecondaryText.copy(alpha = 0.7f),
                            fontSize = 13.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear search",
                                    tint = NexusSecondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NexusRoyalPurple,
                        unfocusedBorderColor = NexusBorder,
                        focusedTextColor = NexusPrimaryText,
                        unfocusedTextColor = NexusPrimaryText,
                        focusedContainerColor = NexusDeepSurface,
                        unfocusedContainerColor = NexusDeepSurface,
                        cursorColor = NexusRoyalPurple
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Filter Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // "All Moments" Chip
                    val isAllSelected = selectedCategory == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isAllSelected) NexusRoyalPurple else NexusDeepSurface)
                            .border(
                                1.dp,
                                if (isAllSelected) NexusRoyalPurple else NexusBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedCategory = null }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "All Moments",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (isAllSelected) Color.White else NexusSecondaryText,
                                fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp
                            )
                        )
                    }

                    // "★ Favourites" Chip
                    val isFavSelected = selectedCategory.equals("Favourite", ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isFavSelected) NexusRoyalPurple else NexusDeepSurface)
                            .border(
                                1.dp,
                                if (isFavSelected) NexusRoyalPurple else NexusBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                selectedCategory = if (isFavSelected) null else "Favourite"
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (isFavSelected) Color.White else NexusSoftLavender,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Favourites",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isFavSelected) Color.White else NexusSecondaryText,
                                    fontWeight = if (isFavSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp
                                )
                            )
                        }
                    }

                    // Existing Categories: Action, Comedy, Emotional, Other
                    MomentCategory.values().filterNot { it == MomentCategory.FAVOURITE }.forEach { cat ->
                        val isSelected = selectedCategory.equals(cat.name, ignoreCase = true) ||
                            selectedCategory.equals(cat.displayName, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) NexusRoyalPurple else NexusDeepSurface)
                                .border(
                                    1.dp,
                                    if (isSelected) NexusRoyalPurple else NexusBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedCategory = if (isSelected) null else cat.displayName
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = cat.displayName,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) Color.White else NexusSecondaryText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp
                                )
                            )
                        }
                    }
                }

                // Secondary Controls: Video Filter & Sort Order
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Filter by Video Dropdown
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedVideoTitle != null) NexusRoyalPurple else NexusElevatedSurface)
                                .border(
                                    1.dp,
                                    if (selectedVideoTitle != null) NexusRoyalPurple else NexusBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { showVideoFilterMenu = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = null,
                                tint = if (selectedVideoTitle != null) Color.White else NexusSoftLavender,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = selectedVideoTitle ?: "All Videos",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selectedVideoTitle != null) Color.White else NexusSecondaryText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1
                            )
                        }

                        DropdownMenu(
                            expanded = showVideoFilterMenu,
                            onDismissRequest = { showVideoFilterMenu = false },
                            modifier = Modifier
                                .background(NexusDeepSurface)
                                .border(1.dp, NexusBorder, RoundedCornerShape(10.dp))
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Videos", color = NexusPrimaryText) },
                                onClick = {
                                    selectedVideoTitle = null
                                    showVideoFilterMenu = false
                                }
                            )
                            availableVideos.forEach { title ->
                                DropdownMenuItem(
                                    text = { Text(title, color = NexusPrimaryText, maxLines = 1) },
                                    onClick = {
                                        selectedVideoTitle = title
                                        showVideoFilterMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Sort By Toggle (Newest / Oldest)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NexusElevatedSurface)
                            .border(1.dp, NexusBorder, RoundedCornerShape(8.dp))
                            .clickable { sortNewestFirst = !sortNewestFirst }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (sortNewestFirst) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = NexusRoyalPurple,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (sortNewestFirst) "Newest First" else "Oldest First",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }
            }

            // Moments Gallery Content
            if (moments.isEmpty()) {
                // Global Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(NexusElevatedSurface)
                            .border(1.dp, NexusBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "No Moments Saved Yet",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "While watching any video in AKROO PLAY, tap the ✦ Moment button on the player controls to capture your favorite scenes and revisit them anytime with one tap.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = NexusSecondaryText,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                            fontSize = 13.5.sp
                        )
                    )
                }
            } else if (filteredMoments.isEmpty()) {
                // Filter / Search No-Results State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No matching moments found",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Try adjusting your search query or selecting a different category.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            textAlign = TextAlign.Center
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            searchQuery = ""
                            selectedCategory = null
                            selectedVideoTitle = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NexusRoyalPurple),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Reset Filters", fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                // Render Gallery
                if (viewMode == ViewMode.GRID) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredMoments, key = { it.id }) { moment ->
                            MomentCard(
                                moment = moment,
                                onPlayClick = { onMomentClick(moment) },
                                onEditClick = { momentToEdit = moment },
                                onToggleFavorite = { onToggleFavorite(moment) },
                                onShareClick = { onShareMoment(moment) },
                                onDeleteClick = { momentToDelete = moment }
                            )
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredMoments, key = { it.id }) { moment ->
                            MomentCard(
                                moment = moment,
                                onPlayClick = { onMomentClick(moment) },
                                onEditClick = { momentToEdit = moment },
                                onToggleFavorite = { onToggleFavorite(moment) },
                                onShareClick = { onShareMoment(moment) },
                                onDeleteClick = { momentToDelete = moment }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }
                }
            }
        }
    }

    // Edit Moment Dialog
    momentToEdit?.let { moment ->
        EditMomentDialog(
            moment = moment,
            onDismiss = { momentToEdit = null },
            onSave = { newName, newCategory ->
                scope.launch {
                    repository.updateMoment(moment.id, newName, newCategory)
                    momentToEdit = null
                }
            }
        )
    }

    // Delete Confirmation Dialog
    momentToDelete?.let { moment ->
        AlertDialog(
            onDismissRequest = { momentToDelete = null },
            containerColor = NexusDeepSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Delete Moment?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${moment.momentName}'? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = NexusSecondaryText)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            repository.deleteMoment(moment.id)
                            momentToDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusError,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { momentToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = NexusSecondaryText)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
