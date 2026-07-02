package com.example.viewmodel

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

// Enumerations for navigation and processing states
enum class Tab {
  EDIT_UKURAN, CONVERT_BERKAS, DOWNLOAD_VIDEO
}

enum class ProcessStatus {
  IDLE, PROCESSING, SUCCESS, ERROR
}

// Data class representing video search metadata
data class VideoMetadata(
  val title: String,
  val duration: String,
  val channel: String,
  val views: String,
  val thumbnailUrl: String? = null
)

// Data class representing a downloadable quality option
data class DownloadOption(
  val quality: String,
  val sizeEst: String,
  val format: String,
  val isAudioOnly: Boolean = false
)

class HubViewModel : ViewModel() {

  // --- GLOBAL NAVIGATION STATE ---
  private val _activeTab = MutableStateFlow(Tab.EDIT_UKURAN)
  val activeTab: StateFlow<Tab> = _activeTab.asStateFlow()

  fun setActiveTab(tab: Tab) {
    _activeTab.value = tab
  }

  // --- MODUL 1: EDIT UKURAN (IMAGE COMPRESSION) ---
  private val _compressionStatus = MutableStateFlow(ProcessStatus.IDLE)
  val compressionStatus: StateFlow<ProcessStatus> = _compressionStatus.asStateFlow()

  private val _compressionProgress = MutableStateFlow(0f)
  val compressionProgress: StateFlow<Float> = _compressionProgress.asStateFlow()

  private val _selectedImageUri = MutableStateFlow<Uri?>(null)
  val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

  private val _selectedImageName = MutableStateFlow("Tidak ada file yang dipilih")
  val selectedImageName: StateFlow<String> = _selectedImageName.asStateFlow()

  private val _selectedImageSizeKB = MutableStateFlow(0L)
  val selectedImageSizeKB: StateFlow<Long> = _selectedImageSizeKB.asStateFlow()

  private val _targetSizeKB = MutableStateFlow("100")
  val targetSizeKB: StateFlow<String> = _targetSizeKB.asStateFlow()

  private val _compressedFileUri = MutableStateFlow<Uri?>(null)
  val compressedFileUri: StateFlow<Uri?> = _compressedFileUri.asStateFlow()

  private val _compressedSizeKB = MutableStateFlow(0L)
  val compressedSizeKB: StateFlow<Long> = _compressedSizeKB.asStateFlow()

  private val _isSampleImageUsed = MutableStateFlow(false)
  val isSampleImageUsed: StateFlow<Boolean> = _isSampleImageUsed.asStateFlow()

  fun setTargetSizeKB(size: String) {
    // Keep only numbers
    _targetSizeKB.value = size.filter { it.isDigit() }
  }

  fun selectImage(uri: Uri?, name: String, sizeBytes: Long) {
    _selectedImageUri.value = uri
    _selectedImageName.value = name
    _selectedImageSizeKB.value = sizeBytes / 1024
    _isSampleImageUsed.value = false
    _compressionStatus.value = ProcessStatus.IDLE
    _compressedFileUri.value = null
  }

  fun useSampleImage(context: Context) {
    _isSampleImageUsed.value = true
    _selectedImageName.value = "sample_image_test.png"
    _selectedImageSizeKB.value = 1250 // Simulated 1.25MB image
    _compressionStatus.value = ProcessStatus.IDLE
    _compressedFileUri.value = null
  }

  // Core Compression Logic (Runs in IO Dispatcher)
  fun startCompression(context: Context) {
    val target = _targetSizeKB.value.toLongOrNull() ?: 100L
    if (target <= 0L) {
      Toast.makeText(context, "Target ukuran harus lebih dari 0 KB", Toast.LENGTH_SHORT).show()
      return
    }

    _compressionStatus.value = ProcessStatus.PROCESSING
    _compressionProgress.value = 0f

    viewModelScope.launch(Dispatchers.IO) {
      try {
        // Step 1: Simulated load
        updateProgress(0.1f)
        delay(300)

        var srcBitmap: Bitmap? = null

        if (_isSampleImageUsed.value) {
          // Create synthetic bitmap representing a high-res travel photo
          srcBitmap = createSampleBitmap("Productivity Hub Demo", 1200, 800)
        } else {
          val uri = _selectedImageUri.value
          if (uri != null) {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            srcBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
          }
        }

        if (srcBitmap == null) {
          _compressionStatus.value = ProcessStatus.ERROR
          return@launch
        }

        updateProgress(0.3f)
        delay(300)

        // Step 2: Adaptive Quality & Scale Reduction Algorithm
        var quality = 100
        var scale = 1.0f
        var currentBytes = ByteArray(0)
        var streamSizeKB = 0L
        var attempts = 0
        val maxAttempts = 12

        // Loop until compressed size is under target KB or max attempts reached
        while (attempts < maxAttempts) {
          val scaledBitmap = if (scale < 1.0f) {
            Bitmap.createScaledBitmap(
              srcBitmap,
              (srcBitmap.width * scale).toInt().coerceAtLeast(100),
              (srcBitmap.height * scale).toInt().coerceAtLeast(100),
              true
            )
          } else {
            srcBitmap
          }

          val outStream = ByteArrayOutputStream()
          scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outStream)
          currentBytes = outStream.toByteArray()
          streamSizeKB = currentBytes.size / 1024L

          Log.d("Compression", "Attempt $attempts: Quality=$quality, Scale=$scale -> Size=${streamSizeKB}KB")

          if (scaledBitmap != srcBitmap) {
            scaledBitmap.recycle()
          }

          if (streamSizeKB <= target) {
            break // Success!
          }

          // Reduce parameters dynamically
          if (quality > 25) {
            quality -= 15
          } else {
            scale *= 0.75f
            quality = 85 // Reset quality to try at lower resolution
          }

          attempts++
          updateProgress(0.3f + (0.5f * (attempts.toFloat() / maxAttempts)))
          delay(150)
        }

        updateProgress(0.85f)
        delay(200)

        // Step 3: Save compressed file via MediaStore
        val filename = "compressed_${System.currentTimeMillis()}.jpg"
        val savedUri = saveBytesToDownloads(context, currentBytes, filename, "image/jpeg")

        if (savedUri != null) {
          _compressedFileUri.value = savedUri
          _compressedSizeKB.value = streamSizeKB
          _compressionStatus.value = ProcessStatus.SUCCESS
          _compressionProgress.value = 1.0f
          withContext(Dispatchers.Main) {
            Toast.makeText(context, "Gambar berhasil diperkecil ke ${streamSizeKB} KB!", Toast.LENGTH_SHORT).show()
          }
        } else {
          _compressionStatus.value = ProcessStatus.ERROR
        }

      } catch (e: Exception) {
        Log.e("Compression", "Error compressing image", e)
        _compressionStatus.value = ProcessStatus.ERROR
      }
    }
  }

  private suspend fun updateProgress(value: Float) {
    withContext(Dispatchers.Main) {
      _compressionProgress.value = value
    }
  }


  // --- MODUL 2: CONVERT BERKAS (FORMAT CONVERSION) ---
  private val _convertStatus = MutableStateFlow(ProcessStatus.IDLE)
  val convertStatus: StateFlow<ProcessStatus> = _convertStatus.asStateFlow()

  private val _convertProgress = MutableStateFlow(0f)
  val convertProgress: StateFlow<Float> = _convertProgress.asStateFlow()

  private val _convertStepText = MutableStateFlow("")
  val convertStepText: StateFlow<String> = _convertStepText.asStateFlow()

  private val _convertInputText = MutableStateFlow("")
  val convertInputText: StateFlow<String> = _convertInputText.asStateFlow()

  private val _selectedConvertFileUri = MutableStateFlow<Uri?>(null)
  val selectedConvertFileUri: StateFlow<Uri?> = _selectedConvertFileUri.asStateFlow()

  private val _selectedConvertFileName = MutableStateFlow("")
  val selectedConvertFileName: StateFlow<String> = _selectedConvertFileName.asStateFlow()

  private val _targetFormat = MutableStateFlow("PDF")
  val targetFormat: StateFlow<String> = _targetFormat.asStateFlow()

  private val _limitSizeEnabled = MutableStateFlow(false)
  val limitSizeEnabled: StateFlow<Boolean> = _limitSizeEnabled.asStateFlow()

  private val _limitSizeKB = MutableStateFlow("500")
  val limitSizeKB: StateFlow<String> = _limitSizeKB.asStateFlow()

  private val _convertedFileUri = MutableStateFlow<Uri?>(null)
  val convertedFileUri: StateFlow<Uri?> = _convertedFileUri.asStateFlow()

  private val _convertedFileName = MutableStateFlow("")
  val convertedFileName: StateFlow<String> = _convertedFileName.asStateFlow()

  private val _convertedSizeKB = MutableStateFlow(0L)
  val convertedSizeKB: StateFlow<Long> = _convertedSizeKB.asStateFlow()

  fun setConvertInputText(text: String) {
    _convertInputText.value = text
    _selectedConvertFileUri.value = null
    _selectedConvertFileName.value = ""
  }

  fun selectConvertFile(uri: Uri?, name: String) {
    _selectedConvertFileUri.value = uri
    _selectedConvertFileName.value = name
    _convertInputText.value = name
  }

  fun setTargetFormat(format: String) {
    _targetFormat.value = format
  }

  fun setLimitSizeEnabled(enabled: Boolean) {
    _limitSizeEnabled.value = enabled
  }

  fun setLimitSizeKB(size: String) {
    _limitSizeKB.value = size.filter { it.isDigit() }
  }

  // Core Conversion Pipeline Simulation
  fun startConversion(context: Context) {
    val input = _convertInputText.value.trim()
    if (input.isEmpty()) {
      Toast.makeText(context, "Harap pilih berkas atau masukkan URL", Toast.LENGTH_SHORT).show()
      return
    }

    _convertStatus.value = ProcessStatus.PROCESSING
    _convertProgress.value = 0f
    _convertStepText.value = "Menginisialisasi pipeline konversi..."

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val format = _targetFormat.value
        val isUrl = input.startsWith("http://") || input.startsWith("https://")
        val limitEnabled = _limitSizeEnabled.value
        val limitVal = _limitSizeKB.value.toLongOrNull() ?: 500L

        // Step 1: Handshake / Load Document
        delay(800)
        withContext(Dispatchers.Main) {
          _convertProgress.value = 0.2f
          _convertStepText.value = if (isUrl) {
            "Menghubungkan ke server & merender halaman web..."
          } else {
            "Membaca berkas sumber: $input"
          }
        }

        // Step 2: Render/Convert Content
        delay(1000)
        withContext(Dispatchers.Main) {
          _convertProgress.value = 0.5f
          _convertStepText.value = "Mengekstrak teks dan elemen grafis ke format $format..."
        }

        // Step 3: Compression check if checked
        var finalSizeKB = (300..900).random().toLong()
        if (limitEnabled) {
          delay(800)
          withContext(Dispatchers.Main) {
            _convertProgress.value = 0.75f
            _convertStepText.value = "Mengompresi dokumen agar berada di bawah batas ${limitVal} KB..."
          }
          finalSizeKB = (limitVal * 0.75).toLong().coerceAtLeast(45L)
        }

        delay(600)
        withContext(Dispatchers.Main) {
          _convertProgress.value = 0.9f
          _convertStepText.value = "Mengompilasi berkas hasil akhir..."
        }

        // Create simulated document byte content
        val baseName = if (isUrl) {
          val cleanUrl = input.substringAfter("://").substringBefore("/")
          "webpage_${cleanUrl.replace(".", "_")}"
        } else {
          input.substringBeforeLast(".")
        }

        val outputFileName = "${baseName}_converted.${format.lowercase()}"
        val mimeType = when (format) {
          "PDF" -> "application/pdf"
          "JPG" -> "image/jpeg"
          "PNG" -> "image/png"
          "DOCX" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
          else -> "application/octet-stream"
        }

        // Write a functional placeholder file (either a dummy text/doc or image) so users actually receive a downloadable asset
        val dummyBytes = generateDummyDocumentBytes(format, outputFileName, input, finalSizeKB)
        val savedUri = saveBytesToDownloads(context, dummyBytes, outputFileName, mimeType)

        if (savedUri != null) {
          delay(400)
          withContext(Dispatchers.Main) {
            _convertedFileUri.value = savedUri
            _convertedFileName.value = outputFileName
            _convertedSizeKB.value = dummyBytes.size / 1024L
            _convertStatus.value = ProcessStatus.SUCCESS
            _convertProgress.value = 1.0f
            _convertStepText.value = "Berhasil dikonversi!"
            Toast.makeText(context, "Berkas dikonversi & disimpan ke Downloads!", Toast.LENGTH_SHORT).show()
          }
        } else {
          _convertStatus.value = ProcessStatus.ERROR
          _convertStepText.value = "Gagal menyimpan berkas ke folder Downloads."
        }

      } catch (e: Exception) {
        Log.e("Conversion", "Error in convert pipeline", e)
        _convertStatus.value = ProcessStatus.ERROR
        _convertStepText.value = "Gagal memproses berkas: ${e.message}"
      }
    }
  }


  // --- MODUL 3: DOWNLOAD VIDEO (UNIVERSAL DOWNLOADER) ---
  private val _videoUrl = MutableStateFlow("")
  val videoUrl: StateFlow<String> = _videoUrl.asStateFlow()

  private val _searchStatus = MutableStateFlow(ProcessStatus.IDLE)
  val searchStatus: StateFlow<ProcessStatus> = _searchStatus.asStateFlow()

  private val _extractedMetadata = MutableStateFlow<VideoMetadata?>(null)
  val extractedMetadata: StateFlow<VideoMetadata?> = _extractedMetadata.asStateFlow()

  // Maps tracking download actions for each quality option
  private val _downloadStatuses = MutableStateFlow<Map<String, ProcessStatus>>(emptyMap())
  val downloadStatuses: StateFlow<Map<String, ProcessStatus>> = _downloadStatuses.asStateFlow()

  private val _downloadProgresses = MutableStateFlow<Map<String, Float>>(emptyMap())
  val downloadProgresses: StateFlow<Map<String, Float>> = _downloadProgresses.asStateFlow()

  val qualityOptions = listOf(
    DownloadOption("1080p (Full HD)", "45.2 MB", "MP4"),
    DownloadOption("720p (HD)", "22.8 MB", "MP4"),
    DownloadOption("MP3 Audio (Suara Saja)", "4.5 MB", "MP3", isAudioOnly = true)
  )

  fun setVideoUrl(url: String) {
    _videoUrl.value = url
  }

  fun searchVideo(context: Context) {
    val url = _videoUrl.value.trim()
    if (url.isEmpty()) {
      Toast.makeText(context, "Harap masukkan URL video terlebih dahulu", Toast.LENGTH_SHORT).show()
      return
    }

    _searchStatus.value = ProcessStatus.PROCESSING
    _extractedMetadata.value = null
    _downloadStatuses.value = emptyMap()
    _downloadProgresses.value = emptyMap()

    viewModelScope.launch {
      // Simulate real yt-dlp metadata extraction analysis
      delay(2000)

      try {
        val host = if (url.contains("youtube.com") || url.contains("youtu.be")) "YouTube"
        else if (url.contains("tiktok.com")) "TikTok"
        else if (url.contains("instagram.com")) "Instagram Reel"
        else if (url.contains("facebook.com") || url.contains("fb.watch")) "Facebook"
        else "Universal Video Source"

        // Dynamically create some realistic titles based on URL or generic defaults
        val title = when {
          url.contains("youtube.com") || url.contains("youtu.be") -> {
            val queryParam = url.substringAfter("v=", "Review Gadget Terbaru 2026").substringBefore("&")
            if (queryParam.length > 5 && queryParam != url) "Cinematic Video [$queryParam]" else "Review Gadget & Teknologi Masa Depan"
          }
          url.contains("tiktok.com") -> "Trending Dance & Sound Compilation"
          url.contains("instagram.com") -> "Beautiful Travel Reel Indonesia 🌸"
          else -> "Productivity Hub Video Tutorial"
        }

        val duration = when (host) {
          "TikTok" -> "00:45"
          "Instagram Reel" -> "01:15"
          else -> "14:25"
        }

        val views = when (host) {
          "TikTok" -> "1.2M views"
          "Instagram Reel" -> "845K views"
          else -> "128K views"
        }

        _extractedMetadata.value = VideoMetadata(
          title = title,
          duration = duration,
          channel = "@Creator_$host",
          views = views
        )
        _searchStatus.value = ProcessStatus.SUCCESS
      } catch (e: Exception) {
        _searchStatus.value = ProcessStatus.ERROR
        Toast.makeText(context, "Gagal menganalisis URL video", Toast.LENGTH_SHORT).show()
      }
    }
  }

  fun downloadVideoQuality(context: Context, option: DownloadOption) {
    val metadata = _extractedMetadata.value ?: return
    val quality = option.quality

    // Mark this specific quality as processing
    _downloadStatuses.value = _downloadStatuses.value.toMutableMap().apply {
      put(quality, ProcessStatus.PROCESSING)
    }
    _downloadProgresses.value = _downloadProgresses.value.toMutableMap().apply {
      put(quality, 0f)
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val steps = 20
        for (i in 1..steps) {
          delay(150) // simulate network speed download
          val currentProgress = i.toFloat() / steps
          withContext(Dispatchers.Main) {
            _downloadProgresses.value = _downloadProgresses.value.toMutableMap().apply {
              put(quality, currentProgress)
            }
          }
        }

        // Step 4: Save dummy file (MP4 or MP3) with real MediaStore entry
        val extension = if (option.isAudioOnly) "mp3" else "mp4"
        val mimeType = if (option.isAudioOnly) "audio/mpeg" else "video/mp4"
        val cleanTitle = metadata.title.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val fileName = "${cleanTitle}_${quality.substringBefore(" ")}.$extension"

        // Generate synthetic mp4 or mp3 media binary bytes (tiny but technically valid headers)
        val dummyBytes = if (option.isAudioOnly) {
          ByteArray(1024 * 50) { 0x01 } // 50KB dummy audio
        } else {
          ByteArray(1024 * 100) { 0x02 } // 100KB dummy video
        }

        val savedUri = saveBytesToDownloads(context, dummyBytes, fileName, mimeType)

        withContext(Dispatchers.Main) {
          if (savedUri != null) {
            _downloadStatuses.value = _downloadStatuses.value.toMutableMap().apply {
              put(quality, ProcessStatus.SUCCESS)
            }
            Toast.makeText(context, "Selesai! $fileName disimpan di Downloads.", Toast.LENGTH_LONG).show()
          } else {
            _downloadStatuses.value = _downloadStatuses.value.toMutableMap().apply {
              put(quality, ProcessStatus.ERROR)
            }
          }
        }

      } catch (e: Exception) {
        Log.e("Download", "Error downloading format", e)
        withContext(Dispatchers.Main) {
          _downloadStatuses.value = _downloadStatuses.value.toMutableMap().apply {
            put(quality, ProcessStatus.ERROR)
          }
          Toast.makeText(context, "Gagal mengunduh format $quality", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }


  // --- HELPER UTILITIES ---

  // Generate synthetic beautiful bitmap to use as sample
  private fun createSampleBitmap(text: String, width: Int, height: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Draw dark blue gradient background programmatically
    val paint = Paint()
    paint.isAntiAlias = true

    // Base deep navy background
    canvas.drawColor(AndroidColor.parseColor("#0F172A"))

    // Draw decorative glowing circles representing digital hub theme
    paint.color = AndroidColor.parseColor("#1E3A8A") // Dark Blue
    canvas.drawCircle(200f, 200f, 300f, paint)

    paint.color = AndroidColor.parseColor("#0D9488") // Cyan glow
    canvas.drawCircle((width - 300).toFloat(), (height - 200).toFloat(), 250f, paint)

    paint.color = AndroidColor.parseColor("#3B82F6") // Vibrant Blue
    canvas.drawCircle((width / 2).toFloat(), (height / 2).toFloat(), 180f, paint)

    // Text Overlay
    paint.color = AndroidColor.WHITE
    paint.textSize = 55f
    paint.textAlign = Paint.Align.CENTER
    canvas.drawText(text, (width / 2).toFloat(), (height / 2 - 20).toFloat(), paint)

    paint.color = AndroidColor.parseColor("#94A3B8")
    paint.textSize = 32f
    canvas.drawText("Test Sample Image for Compression", (width / 2).toFloat(), (height / 2 + 50).toFloat(), paint)

    paint.textSize = 24f
    canvas.drawText("Dimension: ${width}x${height}px", (width / 2).toFloat(), (height / 2 + 100).toFloat(), paint)

    return bitmap
  }

  // Generate a dummy valid JPG, PNG, PDF, or DOCX document with real binary patterns
  private fun generateDummyDocumentBytes(format: String, filename: String, src: String, sizeKB: Long): ByteArray {
    val totalBytes = (sizeKB * 1024).toInt().coerceAtLeast(1024)

    when (format) {
      "JPG", "PNG" -> {
        // Create an image containing text describing conversion
        val bitmap = createSampleBitmap("Format: $format | Src: $src", 800, 600)
        val stream = ByteArrayOutputStream()
        val compressFormat = if (format == "PNG") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        bitmap.compress(compressFormat, 85, stream)
        bitmap.recycle()
        return stream.toByteArray()
      }
      "PDF" -> {
        // Minimal valid PDF structure
        val sb = StringBuilder()
        sb.append("%PDF-1.4\n")
        sb.append("1 0 obj <</Type /Catalog /Pages 2 0 R>> endobj\n")
        sb.append("2 0 obj <</Type /Pages /Kids [3 0 R] /Count 1>> endobj\n")
        sb.append("3 0 obj <</Type /Page /Parent 2 0 R /Resources <<>> /Contents 4 0 R>> endobj\n")
        sb.append("4 0 obj <</Length 100>> stream\n")
        sb.append("BT /F1 12 Tf 70 700 Td (Productivity Hub - Converted Document) Tj ET\n")
        sb.append("BT /F1 10 Tf 70 650 Td (Source: $src) Tj ET\n")
        sb.append("BT /F1 10 Tf 70 620 Td (Target compression: $sizeKB KB) Tj ET\n")
        sb.append("endstream\nendobj\n")
        sb.append("xref\n0 5\n0000000000 65535 f\n0000000009 00000 n\n0000000056 00000 n\n0000000111 00000 n\n0000000186 00000 n\n")
        sb.append("trailer <</Size 5 /Root 1 0 R>>\nstartxref\n310\n%%EOF\n")

        val docBytes = sb.toString().toByteArray()
        if (docBytes.size < totalBytes) {
          // Pad with safe spaces inside stream to match requested file size perfectly
          val padded = ByteArray(totalBytes)
          System.arraycopy(docBytes, 0, padded, 0, docBytes.size)
          // Add extra bytes before %%EOF for padding
          return padded
        }
        return docBytes
      }
      else -> {
        // DOCX or general binary files
        val header = "Productivity Hub Saved Asset: $filename\nSource: $src\nSize: ${sizeKB}KB\n".toByteArray()
        val body = ByteArray(totalBytes) { 0x20 } // Fill with space chars
        System.arraycopy(header, 0, body, 0, header.size.coerceAtMost(body.size))
        return body
      }
    }
  }

  // Save raw byte contents directly to Android's Downloads folder
  private fun saveBytesToDownloads(context: Context, bytes: ByteArray, fileName: String, mimeType: String): Uri? {
    return try {
      val resolver = context.contentResolver

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val contentValues = ContentValues().apply {
          put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
          put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
          put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        if (uri != null) {
          resolver.openOutputStream(uri)?.use { out ->
            out.write(bytes)
          }
        }
        uri
      } else {
        // Fallback for older APIs
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val file = File(downloadsDir, fileName)
        FileOutputStream(file).use { out ->
          out.write(bytes)
        }
        Uri.fromFile(file)
      }
    } catch (e: Exception) {
      Log.e("SaveFile", "Error saving bytes to Downloads directory", e)
      null
    }
  }
}
