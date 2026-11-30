package com.timbo.note.ui.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.timbo.note.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTimbo: (String) -> Unit
) {
    val query by viewModel.query.collectAsState()
    val results by viewModel.results.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = query,
                        onValueChange = viewModel::onQueryChange,
                        placeholder = { Text("Search everything...", style = TimboHeading.copy(color = InkMuted)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        textStyle = TimboHeading.copy(color = InkPrimary)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearQuery) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperBackground)
            )
        },
        containerColor = PaperBackground
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (query.isBlank()) {
                EmptySearchState()
            } else if (!isSearching && results.timbos.isEmpty() && results.folders.isEmpty()) {
                NoResultsState(query)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (results.timbos.isNotEmpty()) {
                        item {
                            Text("PAGES", style = TimboBody.copy(fontSize = 11.sp, color = InkMuted, letterSpacing = 1.sp))
                        }
                        items(results.timbos) { timbo ->
                            TimboSearchResultItem(timbo, query, onNavigateToTimbo)
                        }
                    }
                    if (results.folders.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text("DAYS", style = TimboBody.copy(fontSize = 11.sp, color = InkMuted, letterSpacing = 1.sp))
                        }
                        items(results.folders) { folder ->
                            FolderSearchResultItem(folder, query)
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
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(PaperSurface)
                .sketchBorder(InkMuted.copy(alpha=0.3f), 1f),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = InkMuted
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Search your notes", style = TimboTitle.copy(fontWeight = FontWeight.SemiBold, color = InkPrimary))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Timbos, folders, text, and checklists", style = TimboBody.copy(color = InkMuted))
    }
}

@Composable
fun NoResultsState(query: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(PaperSurface)
                .sketchBorder(InkMuted.copy(alpha=0.3f), 1f),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = InkMuted
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Nothing found for \"$query\"", style = TimboTitle.copy(fontWeight = FontWeight.SemiBold, color = InkPrimary))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Try a different search term", style = TimboBody.copy(color = InkMuted))
    }
}

@Composable
fun TimboSearchResultItem(timbo: Timbo, query: String, onClick: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick(timbo.id) },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        color = PaperSurface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            val titleText = buildAnnotatedString {
                val startIndex = timbo.title.indexOf(query, ignoreCase = true)
                if (startIndex != -1) {
                    append(timbo.title.substring(0, startIndex))
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(timbo.title.substring(startIndex, startIndex + query.length))
                    }
                    append(timbo.title.substring(startIndex + query.length))
                } else {
                    append(timbo.title)
                }
            }
            Text(text = titleText, style = TimboHeading.copy(fontSize = 16.sp))
            Spacer(modifier = Modifier.height(4.dp))
            
            // Show a real snippet from the page instead of a placeholder.
            val snippetStr = timbo.blocks
                .firstOrNull { it.content.isNotBlank() }
                ?.content
                ?: when {
                    timbo.blocks.any { it.type == com.timbo.note.domain.model.BlockType.CHECKLIST } ->
                        "${timbo.blocks.sumOf { it.checklistItems?.size ?: 0 }} checklist items"
                    else -> "Empty page"
                }
            Text(text = snippetStr, style = TimboBody.copy(fontSize = 12.sp, color = InkMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timbo.updatedAt)),
                style = TimboBody.copy(fontSize = 10.sp, color = InkMuted),
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun FolderSearchResultItem(folder: Folder, query: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
        color = PaperSurface
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, contentDescription = "Folder", tint = InkAccent, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            val dateText = buildAnnotatedString {
                val startIndex = folder.date.indexOf(query, ignoreCase = true)
                if (startIndex != -1) {
                    append(folder.date.substring(0, startIndex))
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(folder.date.substring(startIndex, startIndex + query.length))
                    }
                    append(folder.date.substring(startIndex + query.length))
                } else {
                    append(folder.date)
                }
            }
            Text(text = dateText, style = TimboHeading.copy(fontSize = 16.sp))
        }
    }
}
