package com.codex.glassgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import android.net.Uri
import coil.compose.rememberAsyncImagePainter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        System.loadLibrary("glassgallery")
        setContent { GalleryApp() }
    }
}

@Composable
fun GalleryApp() {
    val context = LocalContext.current
    var photos by remember { mutableStateOf(listOf<Uri>()) }
    var selectedTab by remember { mutableStateOf("Gallery") }
    var search by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { photos = (photos + it).distinct() }

    val bg = Color(0xFF080B18)
    val glass = Color(0x28FFFFFF)
    val white = Color(0xFFF4F5FF)
    val purple = Color(0xFF9D85FF)

    MaterialTheme {
        Box(
            Modifier.fillMaxSize().background(bg)
        ) {
            Column(
                Modifier.fillMaxSize().padding(20.dp)
            ) {
                Spacer(Modifier.height(22.dp))
                Text("GLASS GALLERY", color = purple, fontSize = 12.sp)
                Text(
                    "Your memories.",
                    color = white,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "A beautiful home for your photos.",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(24.dp))

                Surface(
                    color = glass,
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("YOUR COLLECTION", color = white)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${photos.size} photos",
                            color = purple,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Gallery", "People", "Places").forEach { tab ->
                        Surface(
                            color = if (selectedTab == tab) purple else glass,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.clickable {
                                selectedTab = tab
                            }
                        ) {
                            Text(
                                tab,
                                color = white,
                                modifier = Modifier.padding(
                                    horizontal = 17.dp,
                                    vertical = 11.dp
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search your memories...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                when (selectedTab) {
                    "Gallery" -> {
                        Button(
                            onClick = {
                                picker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("+ Import photos")
                        }

                        Spacer(Modifier.height(12.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(photos.filter {
                                search.isBlank() || it.toString().contains(search, true)
                            }) { uri ->
                                Surface(
                                    color = glass,
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Column(Modifier.padding(8.dp)) {
                                        androidx.compose.foundation.Image(
                                            painter = rememberAsyncImagePainter(uri),
                                            contentDescription = "Photo",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(125.dp)
                                        )
                                        Text(
                                            "Photo",
                                            color = white,
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "People" -> {
                        Text(
                            "People collections",
                            color = white,
                            fontSize = 20.sp
                        )
                        Text(
                            "Create collections and manually assign names to photos.",
                            color = Color.LightGray
                        )
                    }

                    "Places" -> {
                        Text(
                            "Your places",
                            color = white,
                            fontSize = 20.sp
                        )
                        Text(
                            "Organize memories by location metadata or custom place names.",
                            color = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}
