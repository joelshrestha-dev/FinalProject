package com.example.finalproject.ui.linklist

import android.content.ActivityNotFoundException
import android.content.res.Configuration
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.finalproject.R
import com.example.finalproject.data.model.Link
import com.example.finalproject.ui.LinkBox
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

@ExperimentalFoundationApi
@Composable
fun LinkListView(
    modifier: Modifier = Modifier,
    links: List<Link>,
    selectedLink: Link? = null,
    onDelete: (Link) -> Unit,
    onSelectLink: (Link) -> Unit,
    loadIcon: suspend (String) -> Bitmap?,
    waiting: Boolean = false,
) {
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var portraitDetailsOpen by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val activeLink = links.firstOrNull { it.id == selectedLink?.id }
    val pendingDelete = links.firstOrNull { it.id == pendingDeleteId }

    val selectLink: (Link) -> Unit = { link ->
        onSelectLink(link)
        if (!landscape) portraitDetailsOpen = true
    }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val content = Modifier.fillMaxSize().alpha(if (waiting) 0.2f else 1f)
        if (landscape) {
            Row(
                modifier = content.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LinkListUI(links, selectLink, loadIcon, Modifier.weight(1f))
                if (activeLink != null) {
                    LinkDetailsCard(
                        link = activeLink,
                        loadIcon = loadIcon,
                        onDeleteRequested = { pendingDeleteId = activeLink.id },
                        modifier = Modifier.weight(1f),
                        deleteEnabled = !waiting,
                    )
                } else {
                    Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Select a link to preview it")
                    }
                }
            }
        } else {
            LinkListUI(links, selectLink, loadIcon, content)
            if (portraitDetailsOpen && activeLink != null && pendingDelete == null) {
                Dialog(onDismissRequest = { portraitDetailsOpen = false }) {
                    LinkDetailsCard(
                        link = activeLink,
                        loadIcon = loadIcon,
                        onDeleteRequested = { pendingDeleteId = activeLink.id },
                        onClose = { portraitDetailsOpen = false },
                        deleteEnabled = !waiting,
                    )
                }
            }
        }

        if (pendingDelete != null) {
            ConfirmDeletion(
                selectedLink = pendingDelete,
                onConfirm = {
                    pendingDeleteId = null
                    portraitDetailsOpen = false
                    onDelete(pendingDelete)
                },
                onDismiss = { pendingDeleteId = null },
            )
        }

        if (waiting) CircularProgressIndicator()
    }
}

@Composable
private fun ConfirmDeletion(
    selectedLink: Link,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete this link?") },
        text = { Text(selectedLink.url, maxLines = 3, overflow = TextOverflow.Ellipsis) },
        confirmButton = { Button(onClick = onConfirm) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

// TODO: Add toggleable groups for link history by app.
// TODO: Add history autofill and recently deleted controls, and consider sorting by site.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LinkListUI(
    links: List<Link>,
    onSelectLink: (Link) -> Unit,
    loadIcon: suspend (String) -> Bitmap?,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier) {
        items(links, key = { it.id }) { link ->
            LinkBox(link, onSelectLink, loadIcon)
        }
    }
}

@Composable
private fun LinkDetailsCard(
    link: Link,
    loadIcon: suspend (String) -> Bitmap?,
    onDeleteRequested: () -> Unit,
    deleteEnabled: Boolean,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val url = link.url.toHttpUrlOrNull()
    val icon by produceState<Bitmap?>(null, link.url) {
        value = null
        value = loadIcon(link.url)
    }

    Card(modifier = modifier) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Delete this link?", modifier = Modifier.weight(1f))
                Button(onClick = onDeleteRequested, enabled = deleteEnabled) {
                    Text("Delete")
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val bitmap = icon
                if (bitmap != null) {
                    Image(bitmap.asImageBitmap(), null, Modifier.size(32.dp))
                } else {
                    Icon(painterResource(R.drawable.ic_internet), null, Modifier.size(32.dp))
                }

                Column(Modifier.weight(1f)) {
                    Text(url?.host ?: "Saved link", style = MaterialTheme.typography.titleMedium)
                    if (url != null && url.host in setOf("x.com", "twitter.com")) {
                        val account = url.pathSegments.firstOrNull()
                        if (!account.isNullOrBlank() && url.pathSegments.getOrNull(1) == "status") {
                            Text("@$account")
                        }
                    }
                    Text(link.url, maxLines = 5, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (onClose != null) {
                    TextButton(onClick = onClose) { Text("Close") }
                }
                if (url != null) {
                    TextButton(onClick = {
                        try {
                            uriHandler.openUri(url.toString())
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(context, "No app can open this link", Toast.LENGTH_SHORT).show()
                        } catch (_: IllegalArgumentException) {
                            Toast.makeText(context, "Unable to open this link", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text("Open link")
                    }
                }
            }
        }
    }
}
