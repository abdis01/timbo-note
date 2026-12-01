package com.timbo.note.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.ui.components.NoteExportHelper
import com.timbo.note.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTimbo: (String) -> Unit,
    onNavigateToFolder: ((String) -> Unit)? = null
) {
    val query by viewModel.query.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val results by viewModel.results.collectAsState()
    val recentPinned by viewModel.recentPinned.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(PaperBackground).statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                    }

                    TextField(
                        value = query,
                        onValueChange = viewModel::onQueryChange,
                        placeholder = { Text("Search pages, checklists, days...", style = TimboBody.copy(color = InkMuted)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = InkAccent
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        textStyle = TimboBody.copy(fontSize = 16.sp, color = InkPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                    )

                    if (query.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearQuery, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InkMuted)
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SearchFilter.entries) { item ->
                        val selected = filter == item
                        val shape = RoundedCornerShape(10.dp)
                        Box(
                            modifier = Modifier
                                .clip(shape)
                                .background(if (selected) InkAccent else PaperSurface)
                                .border(1.dp, if (selected) InkAccent else PaperBorder, shape)
                                .clickable { viewModel.onFilterChange(item) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = item.label,
                                style = TimboCaption.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) PaperSurface else InkPrimary
                                )
                            )
                        }
                    }
                }
                HorizontalDivider(color = PaperBorder, thickness = 1.dp)
            }
        },
        containerColor = PaperBackground
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (query.isBlank() && filter == SearchFilter.ALL) {
                if (recentPinned.isEmpty()) {
                    EmptySearchState()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "Quick jump",
                                style = TimboCaption.copy(fontWeight = FontWeight.SemiBold, color = InkMuted)
                            )
                        }
                        items(recentPinned, key = { it.id }) { timbo ->
                            TimboSearchResultItem(timbo, "", onNavigateToTimbo)
                        }
                    }
                }
            } else if (!isSearching && results.timbos.isEmpty() && results.folders.isEmpty()) {
                NoResultsState(query.ifBlank { filter.label })
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (results.timbos.isNotEmpty()) {
                        item {
                            Text(
                                "Pages (${results.timbos.size})",
                                style = TimboCaption.copy(fontWeight = FontWeight.SemiBold, color = InkMuted)
                            )
                        }
                        items(results.timbos, key = { it.id }) { timbo ->
                            TimboSearchResultItem(timbo, query, onNavigateToTimbo)
                        }
                    }
                    if (results.folders.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Days (${results.folders.size})",
                                style = TimboCaption.copy(fontWeight = FontWeight.SemiBold, color = InkMuted)
                            )
                        }
                        items(results.folders, key = { it.id }) { folder ->
                            FolderSearchResultItem(
                                folder = folder,
                                query = query,
                                onClick = { onNavigateToFolder?.invoke(folder.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptySearchState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(PaperSurface)
                .border(1.dp, PaperBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = InkMuted
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text("Search your notebook", style = TimboTitle.copy(fontWeight = FontWeight.SemiBold, color = InkPrimary))
        Spacer(modifier = Modifier.height(6.dp))
        Text("Find pages, checklist items, callouts, and days", style = TimboBody.copy(color = InkMuted, fontSize = 14.sp))
    }
}

@Composable
fun NoResultsState(query: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No matches for \"$query\"", style = TimboTitle.copy(fontWeight = FontWeight.SemiBold, color = InkPrimary))
        Spacer(modifier = Modifier.height(6.dp))
        Text("Try another word or clear the active filter", style = TimboBody.copy(color = InkMuted, fontSize = 14.sp))
    }
}

@Composable
fun TimboSearchResultItem(timbo: Timbo, query: String, onClick: (String) -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    val rawTitle = timbo.title.ifBlank { "Untitled" }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PaperSurface)
            .border(1.dp, PaperBorder, shape)
            .clickable { onClick(timbo.id) }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val titleText = buildAnnotatedString {
                val startIndex = if (query.isNotBlank()) rawTitle.indexOf(query, ignoreCase = true) else -1
                if (startIndex != -1) {
                    append(rawTitle.substring(0, startIndex))
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = InkAccent)) {
                        append(rawTitle.substring(startIndex, startIndex + query.length))
                    }
                    append(rawTitle.substring(startIndex + query.length))
                } else {
                    append(rawTitle)
                }
            }
            Text(
                text = titleText,
                style = TimboBody.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f)
            )
            if (timbo.isPinned) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = "Pinned",
                    tint = PinYellow,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = NoteExportHelper.timboPreview(timbo),
            style = TimboCaption.copy(fontSize = 13.sp, color = InkMuted),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timbo.updatedAt)),
            style = TimboMono.copy(fontSize = 11.sp, color = InkMuted)
        )
    }
}

@Composable
fun FolderSearchResultItem(folder: Folder, query: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PaperSurface)
            .border(1.dp, PaperBorder, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(InkAccentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = InkAccent, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = folder.dayLabel, style = TimboBody.copy(fontWeight = FontWeight.SemiBold))
            val dateText = buildAnnotatedString {
                val startIndex = if (query.isNotBlank()) folder.date.indexOf(query, ignoreCase = true) else -1
                if (startIndex != -1) {
                    append(folder.date.substring(0, startIndex))
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = InkAccent)) {
                        append(folder.date.substring(startIndex, startIndex + query.length))
                    }
                    append(folder.date.substring(startIndex + query.length))
                } else {
                    append(folder.date)
                }
            }
            Text(text = dateText, style = TimboMono.copy(fontSize = 12.sp, color = InkMuted))
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Open day", tint = InkMuted)
    }
}
