package org.aossie.ogh

import android.content.Context
import android.graphics.SurfaceTexture
import com.pedro.encoder.input.sources.video.Camera2Source
import com.pedro.encoder.input.sources.video.VideoSource

/** Camera2 takes sensor dimensions, independently of the encoder's output canvas. */
internal class CameraCaptureSource(context: Context, frontFacing: Boolean) : VideoSource() {
    private val camera = Camera2Source(context).apply { if (frontFacing) switchCamera() }

    override fun create(width: Int, height: Int, fps: Int, rotation: Int): Boolean =
        camera.init(maxOf(width, height), minOf(width, height), fps, 0)

    override fun start(surfaceTexture: SurfaceTexture) {
        this.surfaceTexture = surfaceTexture
        camera.start(surfaceTexture)
    }

    override fun stop() = camera.stop()
    override fun release() = camera.release()
    override fun isRunning(): Boolean = camera.isRunning()
    override fun getOrientationConfig() = camera.getOrientationConfig()
}
