package com.stevencorne.gymhelper.utilities

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class MLHelper(context: Context) {
    private var interpreter: Interpreter? = null

    init {
        try {
            val model = loadModelFile(context, "modelbaru_gymhelper.tflite")
            interpreter = Interpreter(model)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadModelFile(context: Context, modelName: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
    }

    fun getRecommendation(umur: Int, tinggi: Int, berat: Int): String {
        if (interpreter == null) return "Model Gagal Dimuat"

        val input = arrayOf(floatArrayOf(umur.toFloat(), tinggi.toFloat(), berat.toFloat()))
        val output = arrayOf(floatArrayOf(0f, 0f, 0f))

        interpreter?.run(input, output)

        val hasilTebakan = output[0]

        var maxIndex = 0
        var maxProb = hasilTebakan[0]
        for (i in 1..2) {
            if (hasilTebakan[i] > maxProb) {
                maxProb = hasilTebakan[i]
                maxIndex = i
            }
        }

        return when (maxIndex) {
            0 -> "Beginner"
            1 -> "Intermediate"
            2 -> "Pro"
            else -> "Tidak Diketahui"
        }
    }

    fun close() {
        interpreter?.close()
    }
}