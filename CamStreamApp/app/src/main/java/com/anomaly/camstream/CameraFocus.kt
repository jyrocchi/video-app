package com.anomaly.camstream

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.core.content.ContextCompat
import java.util.concurrent.ExecutionException

@OptIn(ExperimentalCamera2Interop::class)
internal fun focusAtCenter(context: Context, camera: Camera?) {
    if (camera == null) {
        Toast.makeText(context, R.string.focus_camera_not_ready, Toast.LENGTH_SHORT).show()
        return
    }

    val modes = Camera2CameraInfo.from(camera.cameraInfo)
        .getCameraCharacteristic(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES)
    val center = SurfaceOrientedMeteringPointFactory(1f, 1f).createPoint(0.5f, 0.5f)
    val action = FocusMeteringAction.Builder(center, FocusMeteringAction.FLAG_AF).build()
    if (modes?.contains(CameraCharacteristics.CONTROL_AF_MODE_AUTO) != true ||
        !camera.cameraInfo.isFocusMeteringSupported(action)
    ) {
        Toast.makeText(context, R.string.focus_unavailable, Toast.LENGTH_SHORT).show()
        return
    }

    val result = camera.cameraControl.startFocusAndMetering(action)
    result.addListener({
        val message = try {
            if (result.get().isFocusSuccessful) R.string.focus_success else R.string.focus_failed
        } catch (e: ExecutionException) {
            // A new request or closing the camera supersedes the previous request.
            if (e.cause is CameraControl.OperationCanceledException) return@addListener
            R.string.focus_failed
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }, ContextCompat.getMainExecutor(context))
}
