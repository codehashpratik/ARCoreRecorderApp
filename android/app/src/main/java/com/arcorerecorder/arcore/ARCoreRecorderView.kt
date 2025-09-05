package com.arcorerecorder.arcore

import android.content.Context
import android.net.Uri
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.arcorerecorder.R
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.RecordingConfig
import io.github.sceneview.ar.ARSceneView
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ARCoreRecorderView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    val arSceneView: ARSceneView

    init {
        LayoutInflater.from(context).inflate(R.layout.ar_recorder_view, this, true)
        arSceneView = findViewById(R.id.arSceneView)

        // Configure ARCore session
        arSceneView.session?.let { session ->
            session.configure(
                Config(session).apply {
                    lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
                    planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
                }
            )
        }
    }
    private var lastRecording: File? = null

    fun startRecording(): String {
    val session = arSceneView.session ?: throw Exception("No AR session")
    val outFile = File(context.getExternalFilesDir(null), genFileName())
    val cfg = RecordingConfig(session)
        .setMp4DatasetUri(Uri.fromFile(outFile))
        .setAutoStopOnPause(true)

    try {
        session.startRecording(cfg)
        lastRecording = outFile
        return outFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        throw e
    }
}

fun stopRecording(): String {
    val session = arSceneView.session ?: throw Exception("No AR session")
    session.stopRecording()
    return lastRecording?.absolutePath ?: ""
}

    fun getIntrinsics(): Map<String, Any?> {
        // Get the current ARCore frame
        val frame: Frame = arSceneView.session?.update() ?: return emptyMap()
        val camera = frame.camera
        val intrinsics = camera.imageIntrinsics
        return mapOf(
            "focalLength" to intrinsics.focalLength.toList(),
            "principalPoint" to intrinsics.principalPoint.toList(),
            "dimensions" to intrinsics.imageDimensions.toList()
        )
    }

    private fun genFileName(): String {
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return "ar_session_${ts}.mp4"
    }
}
