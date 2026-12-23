package com.codex.glassgallery

import android.net.Uri
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import androidx.exifinterface.media.ExifInterface
import org.json.JSONArray
import org.json.JSONObject

private data class PhotoEntry(
    val uri: String,
    val favorite: Boolean = false,
    val album: String = "",
    val person: String = "",
    val place: String = ""
)

private fun loadPhotos(context: Context): List<PhotoEntry> {
    val raw = context.getSharedPreferences("gallery", 0)
        .getString("photos", "[]") ?: "[]"

    return try {
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            PhotoEntry(
                uri = o.getString("uri"),
                favorite = o.optBoolean("favorite"),
                album = o.optString("album"),
                person = o.optString("person"),
                place = o.optString("place")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun savePhotos(context: Context, photos: List<PhotoEntry>) {
    val array = JSONArray()
    photos.forEach { p ->
        array.put(JSONObject().apply {
            put("uri", p.uri)
            put("favorite", p.favorite)
            put("album", p.album)
            put("person", p.person)
            put("place", p.place)
        })
    }

    context.getSharedPreferences("gallery", 0)
        .edit()
        .putString("photos", array.toString())
        .apply()
}

private fun readExif(context: Context, uri: Uri): String {
    return try {
        val stream = context.contentResolver.openInputStream(uri)
            ?: return "Metadata unavailable"

        val exif = stream.use { ExifInterface(it) }
        val location = exif.latLong

        buildString {
            appendLine("Date: ${exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) ?: "Unknown"}")
            appendLine("Camera: ${exif.getAttribute(ExifInterface.TAG_MAKE) ?: "Unknown"}")
            appendLine("Model: ${exif.getAttribute(ExifInterface.TAG_MODEL) ?: "Unknown"}")
            appendLine("Width: ${exif.getAttribute(ExifInterface.TAG_IMAGE_WIDTH) ?: "Unknown"}")
            appendLine("Height: ${exif.getAttribute(ExifInterface.TAG_IMAGE_LENGTH) ?: "Unknown"}")

            if (location != null) {
                appendLine("Latitude: ${location[0]}")
                appendLine("Longitude: ${location[1]}")
            } else {
                appendLine("Location: No GPS metadata")
            }
        }
    } catch (e: Exception) {
        "Could not read metadata: ${e.message}"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            System.loadLibrary("glassgallery")
        } catch (_: UnsatisfiedLinkError) {
            // Gallery remains usable if the optional native library is unavailable.
        }
        setContent { GalleryApp() }
    }
}

@Composable
private fun GalleryApp() {
    val context = androidx.compose.ui.platform.LocalContext.current

    val photos = remember {
        mutableStateListOf<PhotoEntry>().apply {
            addAll(loadPhotos(context))
        }
    }

    var tab by remember { mutableStateOf("Gallery") }
    var search by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(100)
    ) { uris ->
        uris.forEach { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Some picker providers do not support persistable grants.
            }

            if (photos.none { it.uri == uri.toString() }) {
                photos.add(PhotoEntry(uri.toString()))
            }
        }
    }

    val photoState = photos.map {
        "${it.uri}|${it.favorite}|${it.album}|${it.person}|${it.place}"
    }

    LaunchedEffect(photoState) {
        savePhotos(context, photos.toList())
    }

    val selected = photos.firstOrNull { it.uri == selectedUri }

    val filtered = photos.filter { photo ->
        val groupMatch = when (tab) {
            "Favorites" -> photo.favorite
            "Albums" -> group.isBlank() || photo.album == group
            "People" -> group.isBlank() || photo.person == group
            "Places" -> group.isBlank() || photo.place == group
            else -> true
        }

        val searchMatch = search.isBlank() ||
            photo.uri.contains(search, ignoreCase = true) ||
            photo.album.contains(search, ignoreCase = true) ||
            photo.person.contains(search, ignoreCase = true) ||
            photo.place.contains(search, ignoreCase = true)

        groupMatch && searchMatch
    }

    val background = Color(0xFF090B16)
    val panel = Color(0xFF171B2B)
    val accent = Color(0xFFAA91FF)
    val foreground = Color(0xFFF3F1FF)
    val muted = Color(0xFF9B9BB0)

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = background,
            surface = panel,
            primary = accent,
            onPrimary = Color.Black,
            onBackground = foreground,
            onSurface = foreground
        )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF17152B), background, Color(0xFF080A12))
                    )
                )
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(Modifier.height(18.dp))

                Text(
                    "GLASS GALLERY",
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Your memories.",
                    color = foreground,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${photos.size} photos in your collection",
                    color = muted,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xAA20243A))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Stat("PHOTOS", photos.size.toString())
                    Stat("FAVORITES", photos.count { it.favorite }.toString())
                    Stat("ALBUMS", photos.map { it.album }.filter { it.isNotBlank() }.distinct().size.toString())
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Search photos, albums, people...") },
                    shape = RoundedCornerShape(18.dp)
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Gallery", "Favorites", "Albums", "People", "Places").forEach {
                        FilterChip(
                            selected = tab == it,
                            onClick = {
                                tab = it
                                group = ""
                            },
                            label = { Text(it) }
                        )
                    }
                }

                if (tab == "Albums" || tab == "People" || tab == "Places") {
                    val groups = when (tab) {
                        "Albums" -> photos.map { it.album }
                        "People" -> photos.map { it.person }
                        else -> photos.map { it.place }
                    }.filter { it.isNotBlank() }.distinct()

                    Spacer(Modifier.height(8.dp))

                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = group.isBlank(),
                            onClick = { group = "" },
                            label = { Text("All") }
                        )
                        groups.forEach { name ->
                            FilterChip(
                                selected = group == name,
                                onClick = { group = name },
                                label = { Text(name) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("+ Import photos")
                }

                Spacer(Modifier.height(12.dp))

                if (filtered.isEmpty()) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (photos.isEmpty()) "Your gallery is waiting." else "No matching photos.",
                                color = foreground,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Import photos or change your filters.",
                                color = muted
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.uri }) { photo ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedUri = photo.uri },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF20243A)
                                )
                            ) {
                                Box {
                                    AsyncImage(
                                        model = Uri.parse(photo.uri),
                                        contentDescription = "Gallery photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(155.dp)
                                    )

                                    Text(
                                        if (photo.favorite) "★" else "☆",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .clickable {
                                                val i = photos.indexOfFirst { it.uri == photo.uri }
                                                if (i >= 0) {
                                                    photos[i] = photos[i].copy(
                                                        favorite = !photos[i].favorite
                                                    )
                                                }
                                            }
                                            .padding(9.dp)
                                    )
                                }

                                Column(Modifier.padding(10.dp)) {
                                    Text(
                                        photo.uri.substringAfterLast('/').take(22),
                                        color = foreground,
                                        maxLines = 1,
                                        fontSize = 12.sp
                                    )

                                    val subtitle = listOf(
                                        photo.album,
                                        photo.place,
                                        photo.person
                                    ).filter { it.isNotBlank() }.joinToString(" · ")

                                    Text(
                                        subtitle.ifBlank { "Tap to view details" },
                                        color = muted,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selected != null) {
            PhotoDetailsDialog(
                photo = selected,
                context = context,
                onDismiss = { selectedUri = null },
                onSave = { updated ->
                    val index = photos.indexOfFirst { it.uri == updated.uri }
                    if (index >= 0) photos[index] = updated
                    selectedUri = null
                },
                onDelete = {
                    photos.removeAll { it.uri == selected.uri }
                    selectedUri = null
                }
            )
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, color = Color(0xFFAAA7C1), fontSize = 9.sp)
        Text(
            value,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PhotoDetailsDialog(
    photo: PhotoEntry,
    context: Context,
    onDismiss: () -> Unit,
    onSave: (PhotoEntry) -> Unit,
    onDelete: () -> Unit
) {
    var album by remember(photo.uri) { mutableStateOf(photo.album) }
    var person by remember(photo.uri) { mutableStateOf(photo.person) }
    var place by remember(photo.uri) { mutableStateOf(photo.place) }
    var favorite by remember(photo.uri) { mutableStateOf(photo.favorite) }

    val metadata = remember(photo.uri) {
        readExif(context, Uri.parse(photo.uri))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF171B2B),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                AsyncImage(
                    model = Uri.parse(photo.uri),
                    contentDescription = "Selected photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Photo details",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    metadata,
                    color = Color(0xFFB8B7C9),
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text("Album") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = person,
                    onValueChange = { person = it },
                    label = { Text("People label (manual)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    label = { Text("Place label") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = favorite,
                        onCheckedChange = { favorite = it }
                    )
                    Text("Favorite", color = Color.White)
                }

                Button(
                    onClick = {
                        onSave(
                            photo.copy(
                                album = album.trim(),
                                person = person.trim(),
                                place = place.trim(),
                                favorite = favorite
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save changes")
                }

                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Remove from this gallery", color = Color(0xFFFF8585))
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }
            }
        }
    }
}
