package com.example

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.DownloadOption
import com.example.viewmodel.HubViewModel
import com.example.viewmodel.ProcessStatus
import com.example.viewmodel.Tab

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold")
        ) { innerPadding ->
          ProductivityHubApp(
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }
}

@Composable
fun ProductivityHubApp(
  modifier: Modifier = Modifier,
  viewModel: HubViewModel = viewModel()
) {
  val context = LocalContext.current
  val activeTab by viewModel.activeTab.collectAsState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0F172A))
  ) {
    // 1. TOP HEADER SECTION (Matching HTML)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color(0xFF1E293B))
        .border(width = 1.dp, color = Color(0xFF334155))
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "UNIVERSAL CONVERTER & DOWNLOADER",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = Color(0xFF60A5FA)
      )
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFF2563EB).copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .size(16.dp)
            .background(Color(0xFF3B82F6), RoundedCornerShape(2.dp))
        )
      }
    }

    Row(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
    ) {
      // 2. LEFT AD PLACEHOLDER (Sleek minimalist sidebar)
      AdSpacePanel(
        label = "SPONSORED AD",
        rotation = -90f,
        modifier = Modifier
          .width(24.dp)
          .fillMaxHeight()
      )

      // 3. MAIN DASHBOARD CONTENT (Center Scrollable Column)
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .verticalScroll(rememberScrollState())
      ) {
        // Hero Header Banner
        HeroHeaderSection()

        // Content Area
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // Large Navigation Tab Selector Buttons, styled dynamically
          LargeTabSelector(
            activeTab = activeTab,
            onTabSelected = { viewModel.setActiveTab(it) }
          )

          Spacer(modifier = Modifier.height(24.dp))

          // Single Page Content Transition Container
          AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
              fadeIn() togetherWith fadeOut()
            },
            label = "TabTransition"
          ) { tab ->
            when (tab) {
              Tab.EDIT_UKURAN -> EditUkuranScreen(viewModel = viewModel, context = context)
              Tab.CONVERT_BERKAS -> ConvertBerkasScreen(viewModel = viewModel, context = context)
              Tab.DOWNLOAD_VIDEO -> DownloadVideoScreen(viewModel = viewModel, context = context)
            }
          }

          Spacer(modifier = Modifier.height(24.dp))

          // 4. FOOTER STATUS BAR (Matching HTML)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .background(Color(0xFF10B981), RoundedCornerShape(4.dp))
              )
              Text(
                text = "Server: Online",
                fontSize = 10.sp,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Medium
              )
            }
            Text(
              text = "v2.4.0-stable",
              fontSize = 10.sp,
              color = Color(0xFF64748B)
            )
          }
        }
      }

      // 5. RIGHT AD PLACEHOLDER (Symmetrical sidebar)
      AdSpacePanel(
        label = "SPONSORED AD",
        rotation = 90f,
        modifier = Modifier
          .width(24.dp)
          .fillMaxHeight()
      )
    }
  }
}

// Custom Premium Sidebar representing minimal rotated Ad label placeholder
@Composable
fun AdSpacePanel(
  label: String,
  rotation: Float,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .background(Color(0xFF0F172A).copy(alpha = 0.5f))
      .border(width = 1.dp, color = Color(0xFF1E293B)),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      fontSize = 8.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 1.sp,
      color = Color(0xFF475569),
      modifier = Modifier.rotate(rotation),
      maxLines = 1
    )
  }
}

// Hero banner image drawing at the top of main container
@Composable
fun HeroHeaderSection() {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(140.dp)
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_hub_banner_1782986922201),
      contentDescription = "Header Banner Pattern",
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop
    )
    // Dark overlay with dynamic light highlight
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color.Transparent,
              MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
            )
          )
        )
    )
  }
}

// Large Nav Tabs (3 Buttons), as requested in professional slate styling
@Composable
fun LargeTabSelector(
  activeTab: Tab,
  onTabSelected: (Tab) -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF1E293B))
      .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
      .padding(4.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      // Tab 1: Edit Ukuran
      TabButton(
        title = "🛠️ EDIT",
        subtitle = "Kompres Gambar",
        isActive = activeTab == Tab.EDIT_UKURAN,
        onClick = { onTabSelected(Tab.EDIT_UKURAN) },
        modifier = Modifier
          .weight(1f)
          .testTag("tab_edit_ukuran")
      )

      // Tab 2: Convert Berkas
      TabButton(
        title = "📄 CONVERT",
        subtitle = "Ubah Format",
        isActive = activeTab == Tab.CONVERT_BERKAS,
        onClick = { onTabSelected(Tab.CONVERT_BERKAS) },
        modifier = Modifier
          .weight(1f)
          .testTag("tab_convert_berkas")
      )

      // Tab 3: Download Video
      TabButton(
        title = "🎬 DOWNLOAD",
        subtitle = "Ambil Media",
        isActive = activeTab == Tab.DOWNLOAD_VIDEO,
        onClick = { onTabSelected(Tab.DOWNLOAD_VIDEO) },
        modifier = Modifier
          .weight(1f)
          .testTag("tab_download_video")
      )
    }
  }
}

@Composable
fun TabButton(
  title: String,
  subtitle: String,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val backgroundColor = if (isActive) Color(0xFF2563EB) else Color.Transparent
  val contentColor = if (isActive) Color.White else Color(0xFF94A3B8)
  val subtitleColor = if (isActive) Color.White.copy(alpha = 0.8f) else Color(0xFF64748B)

  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = backgroundColor),
    modifier = modifier
      .height(56.dp)
      .clickable { onClick() }
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 4.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(1.dp))
      Text(
        text = subtitle,
        fontSize = 8.sp,
        color = subtitleColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}


// ==========================================
// 🛠️ MODUL 1 SCREEN: EDIT UKURAN
// ==========================================
@Composable
fun EditUkuranScreen(
  viewModel: HubViewModel,
  context: Context
) {
  val status by viewModel.compressionStatus.collectAsState()
  val progress by viewModel.compressionProgress.collectAsState()
  val selectedName by viewModel.selectedImageName.collectAsState()
  val selectedSize by viewModel.selectedImageSizeKB.collectAsState()
  val targetSize by viewModel.targetSizeKB.collectAsState()
  val compressedUri by viewModel.compressedFileUri.collectAsState()
  val compressedSize by viewModel.compressedSizeKB.collectAsState()
  val isSampleUsed by viewModel.isSampleImageUsed.collectAsState()

  // Set up local file picker
  val filePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    if (uri != null) {
      var fileName = "unknown_file.jpg"
      var fileSize = 0L
      context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (cursor.moveToFirst()) {
          if (nameIndex != -1) fileName = cursor.getString(nameIndex)
          if (sizeIndex != -1) fileSize = cursor.getLong(sizeIndex)
        }
      }
      viewModel.selectImage(uri, fileName, fileSize)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF1E293B))
      .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Text(
      text = "🛠️ Edit Ukuran Maksimal File",
      fontSize = 18.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF60A5FA),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    // DROPZONE AREA
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(140.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xFF0F172A))
        .clickable { filePickerLauncher.launch("image/*") }
        .drawWithContent {
          drawContent()
          // Beautiful dotted border representing dropzone
          drawRect(
            color = Color(0xFF3B82F6),
            style = Stroke(
              width = 2.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
          )
        },
      contentAlignment = Alignment.Center
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(16.dp)
      ) {
        Icon(
          imageVector = Icons.Default.CloudUpload,
          contentDescription = "Upload Icon",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = if (selectedName != "Tidak ada file yang dipilih") selectedName else "Pilih File Gambar dari Galeri",
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        if (selectedSize > 0) {
          Text(
            text = "Ukuran: ${selectedSize} KB",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        } else {
          Text(
            text = "Seret & lepas atau klik untuk mengunggah",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Helper: Use Sample image button
    OutlinedButton(
      onClick = { viewModel.useSampleImage(context) },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(8.dp),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
      Icon(imageVector = Icons.Default.InsertPhoto, contentDescription = "Sample Image", modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(text = "Gunakan Contoh Gambar Test", fontSize = 12.sp)
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Target KB Input
    OutlinedTextField(
      value = targetSize,
      onValueChange = { viewModel.setTargetSizeKB(it) },
      label = { Text("Target Ukuran Maksimal (KB)") },
      placeholder = { Text("Contoh: 100") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("compress_target_input"),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
      )
    )

    Spacer(modifier = Modifier.height(20.dp))

    // Compress Button
    Button(
      onClick = { viewModel.startCompression(context) },
      enabled = status != ProcessStatus.PROCESSING && (isSampleUsed || selectedSize > 0),
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .testTag("compress_button"),
      shape = RoundedCornerShape(10.dp),
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
      if (status == ProcessStatus.PROCESSING) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
      } else {
        Text(text = "Kecilkan File Sekarang", fontWeight = FontWeight.Bold)
      }
    }

    // PROCESSING / RESULT DISPLAY
    if (status == ProcessStatus.PROCESSING) {
      Spacer(modifier = Modifier.height(16.dp))
      Column(modifier = Modifier.fillMaxWidth()) {
        LinearProgressIndicator(
          progress = progress,
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Proses mengecilkan gambar... ${(progress * 100).toInt()}%",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.align(Alignment.End)
        )
      }
    }

    if (status == ProcessStatus.SUCCESS && compressedUri != null) {
      Spacer(modifier = Modifier.height(16.dp))
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E2E)),
        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = "Success",
              tint = Color(0xFF10B981),
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Kompresi Adaptif Berhasil!",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF10B981)
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "• Ukuran Awal: $selectedSize KB",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "• Hasil Akhir: $compressedSize KB",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "• Rasio Kompresi: ${String.format("%.1f", (1f - (compressedSize.toFloat() / selectedSize.toFloat())) * 100f)}%",
            fontSize = 12.sp,
            color = Color(0xFF10B981)
          )
          Spacer(modifier = Modifier.height(12.dp))

          Button(
            onClick = {
              Toast.makeText(context, "Membuka folder Downloads...", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          ) {
            Icon(imageVector = Icons.Default.Download, contentDescription = "Download")
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Unduh Hasil Akhir", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}


// ==========================================
// 📄 MODUL 2 SCREEN: CONVERT BERKAS
// ==========================================
@Composable
fun ConvertBerkasScreen(
  viewModel: HubViewModel,
  context: Context
) {
  val status by viewModel.convertStatus.collectAsState()
  val progress by viewModel.convertProgress.collectAsState()
  val stepText by viewModel.convertStepText.collectAsState()
  val inputText by viewModel.convertInputText.collectAsState()
  val selectedFileName by viewModel.selectedConvertFileName.collectAsState()
  val targetFormat by viewModel.targetFormat.collectAsState()
  val limitEnabled by viewModel.limitSizeEnabled.collectAsState()
  val limitSize by viewModel.limitSizeKB.collectAsState()
  val convertedUri by viewModel.convertedFileUri.collectAsState()
  val convertedName by viewModel.convertedFileName.collectAsState()
  val convertedSize by viewModel.convertedSizeKB.collectAsState()

  val filePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    if (uri != null) {
      var name = "unknown_document"
      context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameIndex != -1) {
          name = cursor.getString(nameIndex)
        }
      }
      viewModel.selectConvertFile(uri, name)
    }
  }

  val clipboardManager = LocalClipboardManager.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF1E293B))
      .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Text(
      text = "📄 Konversi Format Berkas & URL",
      fontSize = 18.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF60A5FA),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    // Colom input: File lokal atau URL Link, as requested
    OutlinedTextField(
      value = inputText,
      onValueChange = { viewModel.setConvertInputText(it) },
      label = { Text("Pilih Berkas Lokal atau Masukkan Link URL") },
      placeholder = { Text("Contoh: https://example.com atau klik pilih berkas") },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("convert_input_field"),
      trailingIcon = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 4.dp)
        ) {
          if (inputText.isNotEmpty()) {
            IconButton(onClick = {
              clipboardManager.setText(AnnotatedString(inputText))
              Toast.makeText(context, "Disalin ke Clipboard", Toast.LENGTH_SHORT).show()
            }) {
              Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Salin", tint = Color(0xFF60A5FA))
            }
            IconButton(onClick = { viewModel.setConvertInputText("") }) {
              Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus", tint = Color(0xFFEF4444))
            }
          } else {
            IconButton(onClick = {
              val text = clipboardManager.getText()?.text
              if (!text.isNullOrEmpty()) {
                viewModel.setConvertInputText(text)
                Toast.makeText(context, "Ditempel dari Clipboard", Toast.LENGTH_SHORT).show()
              } else {
                Toast.makeText(context, "Clipboard kosong", Toast.LENGTH_SHORT).show()
              }
            }) {
              Icon(imageVector = Icons.Default.ContentPaste, contentDescription = "Tempel", tint = Color(0xFF10B981))
            }
          }
          IconButton(onClick = { filePicker.launch("*/*") }) {
            Icon(imageVector = Icons.Default.InsertDriveFile, contentDescription = "Select File", tint = Color(0xFF3B82F6))
          }
        }
      },
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
      )
    )

    // Sample URL helper chip
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AssistChip(
        onClick = { viewModel.setConvertInputText("https://id.wikipedia.org/wiki/Indonesia") },
        label = { Text("Contoh URL Artikel") }
      )
      AssistChip(
        onClick = { viewModel.setConvertInputText("https://news.ycombinator.com") },
        label = { Text("Contoh URL Forum") }
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Format target chips "Jadikan Ke:", as requested
    Text(
      text = "Jadikan Ke:",
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(bottom = 6.dp)
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      val formats = listOf("PDF", "JPG", "PNG", "DOCX")
      formats.forEach { fmt ->
        val isSelected = targetFormat == fmt
        Card(
          shape = RoundedCornerShape(8.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
          ),
          modifier = Modifier
            .weight(1f)
            .clickable { viewModel.setTargetFormat(fmt) }
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = fmt,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Optional limitation
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Checkbox(
        checked = limitEnabled,
        onCheckedChange = { viewModel.setLimitSizeEnabled(it) },
        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
      )
      Text(
        text = "Batasi Ukuran Hasil Akhir (KB)",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
    }

    if (limitEnabled) {
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(
        value = limitSize,
        onValueChange = { viewModel.setLimitSizeKB(it) },
        label = { Text("Batas Ukuran Maksimal (KB)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("convert_limit_input")
      )
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Action button
    Button(
      onClick = { viewModel.startConversion(context) },
      enabled = status != ProcessStatus.PROCESSING,
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .testTag("convert_button"),
      shape = RoundedCornerShape(10.dp),
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
      if (status == ProcessStatus.PROCESSING) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
      } else {
        Text(text = "Konversi Sekarang", fontWeight = FontWeight.Bold)
      }
    }

    // Progress updates
    if (status == ProcessStatus.PROCESSING) {
      Spacer(modifier = Modifier.height(16.dp))
      Column(modifier = Modifier.fillMaxWidth()) {
        LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stepText,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Medium
        )
      }
    }

    // Success download output
    if (status == ProcessStatus.SUCCESS && convertedUri != null) {
      Spacer(modifier = Modifier.height(16.dp))
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E2E)),
        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = "Success",
              tint = Color(0xFF10B981),
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Konversi & Kompresi Berhasil!",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF10B981)
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "• Nama Berkas: $convertedName",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "• Format Baru: $targetFormat",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "• Ukuran Berkas: $convertedSize KB",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(12.dp))

          Button(
            onClick = {
              Toast.makeText(context, "Membuka hasil berkas...", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          ) {
            Icon(imageVector = Icons.Default.Download, contentDescription = "Download")
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Unduh Berkas Konversi", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}


// ==========================================
// 🎬 MODUL 3 SCREEN: DOWNLOAD VIDEO
// ==========================================
@Composable
fun DownloadVideoScreen(
  viewModel: HubViewModel,
  context: Context
) {
  val url by viewModel.videoUrl.collectAsState()
  val searchStatus by viewModel.searchStatus.collectAsState()
  val metadata = viewModel.extractedMetadata.collectAsState().value
  val downloadStatuses by viewModel.downloadStatuses.collectAsState()
  val downloadProgresses by viewModel.downloadProgresses.collectAsState()

  val clipboardManager = LocalClipboardManager.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF1E293B))
      .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Text(
      text = "🎬 Universal Video Downloader",
      fontSize = 18.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF60A5FA),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    // Single input column, as requested
    OutlinedTextField(
      value = url,
      onValueChange = { viewModel.setVideoUrl(it) },
      label = { Text("Masukkan Link / URL Video") },
      placeholder = { Text("YouTube, TikTok, Instagram, FB, dll...") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("video_url_input"),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline
      ),
      leadingIcon = {
        Icon(imageVector = Icons.Default.Link, contentDescription = "Link", tint = MaterialTheme.colorScheme.primary)
      },
      trailingIcon = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(end = 4.dp)
        ) {
          if (url.isNotEmpty()) {
            IconButton(onClick = {
              clipboardManager.setText(AnnotatedString(url))
              Toast.makeText(context, "Disalin ke Clipboard", Toast.LENGTH_SHORT).show()
            }) {
              Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Salin", tint = Color(0xFF60A5FA))
            }
            IconButton(onClick = { viewModel.setVideoUrl("") }) {
              Icon(imageVector = Icons.Default.Clear, contentDescription = "Hapus", tint = Color(0xFFEF4444))
            }
          } else {
            IconButton(onClick = {
              val text = clipboardManager.getText()?.text
              if (!text.isNullOrEmpty()) {
                viewModel.setVideoUrl(text)
                Toast.makeText(context, "Ditempel dari Clipboard", Toast.LENGTH_SHORT).show()
              } else {
                Toast.makeText(context, "Clipboard kosong", Toast.LENGTH_SHORT).show()
              }
            }) {
              Icon(imageVector = Icons.Default.ContentPaste, contentDescription = "Tempel", tint = Color(0xFF10B981))
            }
          }
        }
      }
    )

    // Sample helpers for URL
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      AssistChip(
        onClick = { viewModel.setVideoUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ") },
        label = { Text("Contoh YouTube Link") }
      )
      AssistChip(
        onClick = { viewModel.setVideoUrl("https://www.tiktok.com/@creator/video/1234567") },
        label = { Text("Contoh TikTok Link") }
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Cari Video Button
    Button(
      onClick = { viewModel.searchVideo(context) },
      enabled = searchStatus != ProcessStatus.PROCESSING,
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .testTag("search_video_button"),
      shape = RoundedCornerShape(10.dp),
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
      if (searchStatus == ProcessStatus.PROCESSING) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Mengekstrak Metadata...")
      } else {
        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "Cari Video", fontWeight = FontWeight.Bold)
      }
    }

    // Interactive extraction analysis loading spinner (exactly 2s)
    if (searchStatus == ProcessStatus.PROCESSING) {
      Spacer(modifier = Modifier.height(20.dp))
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Menganalisis link dengan yt-dlp parameter -F -J...",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center
        )
      }
    }

    // METADATA OUTPUT & DOWNLOAD TABLE
    if (searchStatus == ProcessStatus.SUCCESS && metadata != null) {
      Spacer(modifier = Modifier.height(20.dp))

      // 1. Metadata card
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Play overlay video placeholder
          Box(
            modifier = Modifier
              .size(70.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xFF1E293B)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.PlayCircle,
              contentDescription = "Play Icon",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(32.dp)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = metadata.title,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${metadata.channel} • Durasi: ${metadata.duration}",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = metadata.views,
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 2. Quality options table
      Text(
        text = "Pilihan Kualitas Unduhan:",
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 8.dp)
      )

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        viewModel.qualityOptions.forEach { opt ->
          val qStatus = downloadStatuses[opt.quality] ?: ProcessStatus.IDLE
          val qProgress = downloadProgresses[opt.quality] ?: 0f

          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(
                    text = opt.quality,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = "Format: ${opt.format} • Est. ${opt.sizeEst}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                // Download Button per row
                Button(
                  onClick = { viewModel.downloadVideoQuality(context, opt) },
                  enabled = qStatus != ProcessStatus.PROCESSING,
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = if (qStatus == ProcessStatus.SUCCESS) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                  ),
                  modifier = Modifier
                    .height(36.dp)
                    .width(120.dp)
                ) {
                  when (qStatus) {
                    ProcessStatus.PROCESSING -> {
                      CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                    }
                    ProcessStatus.SUCCESS -> {
                      Icon(imageVector = Icons.Default.Check, contentDescription = "Done", modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(text = "Selesai", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    else -> {
                      Icon(imageVector = Icons.Default.Download, contentDescription = "Unduh", modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(text = "Unduh", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }

              // Individual inline download progress indicator
              if (qStatus == ProcessStatus.PROCESSING) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  LinearProgressIndicator(
                    progress = qProgress,
                    modifier = Modifier
                      .weight(1f)
                      .height(4.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "${(qProgress * 100).toInt()}%",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
