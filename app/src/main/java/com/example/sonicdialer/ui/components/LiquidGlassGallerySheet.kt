package com.example.sonicdialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.sonicdialer.assets.BundledGlassTexture
import com.example.sonicdialer.assets.BundledGlassWallpaper
import com.example.sonicdialer.assets.LiquidGlassAssetPack
import kotlinx.coroutines.launch
import java.io.File

/**
 * Interactive Liquid Glass Asset Gallery modal exposing every bundled FHD+ wallpaper,
 * optical refraction/grain overlay texture, and 48kHz stereo WAV chime.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidGlassGallerySheet(
  onApplyWallpaper: (wallpaperFile: File, wallpaper: BundledGlassWallpaper) -> Unit,
  onSelectTexture: ((BundledGlassTexture) -> Unit)? = null,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var tabIdx by remember { mutableIntStateOf(0) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color(0xFF0A0F16),
    contentColor = Color.White
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 640.dp)
        .padding(horizontal = 16.dp)
        .padding(bottom = 18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            "Liquid Glass Asset Pack",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            "${LiquidGlassAssetPack.WALLPAPERS.size} FHD+ wallpapers • ${LiquidGlassAssetPack.TEXTURES.size} optical maps • ${LiquidGlassAssetPack.AUDIO_CHIMES.size} stereo chimes",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF9FB0C4)
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "Close gallery", tint = Color.White)
        }
      }

      TabRow(selectedTabIndex = tabIdx, containerColor = Color.Transparent) {
        Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("Wallpapers") })
        Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("Textures") })
        Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("Chimes") })
      }

      when (tabIdx) {
        0 -> {
          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 6.dp),
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f, fill = false)
              .testTag("liquid_glass_wallpaper_grid")
          ) {
            items(LiquidGlassAssetPack.WALLPAPERS, key = { it.id }) { wp ->
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .aspectRatio(0.62f)
                  .clip(RoundedCornerShape(20.dp))
                  .border(1.2.dp, Color(wp.accentHintArgb).copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                  .clickable {
                    scope.launch {
                      val file = LiquidGlassAssetPack.materializeWallpaper(context, wp)
                      onApplyWallpaper(file, wp)
                    }
                  }
                  .testTag("glass_wallpaper_${wp.id}")
              ) {
                AsyncImage(
                  model = wp.assetUri,
                  contentDescription = wp.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                      Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                      )
                    )
                    .padding(10.dp)
                ) {
                  Column {
                    Text(
                      wp.title,
                      style = MaterialTheme.typography.labelLarge,
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      wp.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFD0DCEB),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }
              }
            }
          }
        }

        1 -> {
          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 6.dp),
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f, fill = false)
              .testTag("liquid_glass_texture_grid")
          ) {
            items(LiquidGlassAssetPack.TEXTURES, key = { it.id }) { tex ->
              Column(
                modifier = Modifier
                  .clip(RoundedCornerShape(18.dp))
                  .background(Color(0xFF131B26))
                  .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                  .clickable { onSelectTexture?.invoke(tex) }
                  .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A111B))
                ) {
                  AsyncImage(
                    model = tex.assetUri,
                    contentDescription = tex.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                  )
                }
                Text(tex.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(tex.description, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FB0C4), maxLines = 1)
              }
            }
          }
        }

        else -> {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            LiquidGlassAssetPack.AUDIO_CHIMES.forEach { chime ->
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF131B26),
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                  .clickable {
                    LiquidGlassAssetPack.playChime(context, chime, isExplicitPreview = true)
                  }
                  .testTag("glass_chime_${chime.id}")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(Color(0xFF18C9CC).copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFF18C9CC), modifier = Modifier.size(18.dp))
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(chime.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("${chime.role} • 48kHz Stereo WAV", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FB0C4))
                  }
                  Icon(Icons.Default.PlayArrow, contentDescription = "Preview ${chime.title}", tint = Color.White)
                }
              }
            }
            Spacer(Modifier.height(4.dp))
            Text(
              "Audio cues automatically respect your device's native ringer, silent mode, and Do Not Disturb settings.",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF8C9EB2)
            )
          }
        }
      }
    }
  }
}
