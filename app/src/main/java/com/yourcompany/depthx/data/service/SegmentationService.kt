package com.yourcompany.depthx.data.service

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File

object SegmentationService {

    /**
     * Processes the image at [imagePath] using Google ML Kit Subject Segmentation.
     * Returns the path to the transparent PNG foreground mask, or null if no subject was detected.
     */
    suspend fun segmentSubject(context: Context, imagePath: String): String? =
        withContext(Dispatchers.IO) {
            val options = SubjectSegmenterOptions.Builder()
                .enableForegroundBitmap()
                .build()

            val segmenter = SubjectSegmentation.getClient(options)
            try {
                val inputImage = InputImage.fromFilePath(context, Uri.fromFile(File(imagePath)))
                val result = segmenter.process(inputImage).await()
                val bitmap = result.foregroundBitmap ?: return@withContext null
                FileManager.saveForegroundBitmap(context, bitmap)
            } catch (_: Exception) {
                null
            } finally {
                try {
                    segmenter.close()
                } catch (_: Exception) {
                }
            }
        }
}
