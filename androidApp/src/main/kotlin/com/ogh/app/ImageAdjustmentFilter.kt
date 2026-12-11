package org.aossie.ogh

import android.content.Context
import android.opengl.GLES20.*
import com.ogh.shared.domain.ImageAdjustments
import com.pedro.encoder.input.gl.render.filters.BaseFilterRender
import com.pedro.encoder.utils.gl.GlUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.pow

/** One GL pass shared by preview and every encoder output. */
internal class ImageAdjustmentFilter : BaseFilterRender() {
    @Volatile var adjustments = ImageAdjustments()
    private val quad = ByteBuffer.allocateDirect(16 * Float.SIZE_BYTES)
        .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(floatArrayOf(-1f, -1f, 0f, 0f, 1f, -1f, 1f, 0f,
                             -1f, 1f, 0f, 1f, 1f, 1f, 1f, 1f))
        }
    private var program = 0
    private var position = 0
    private var texture = 0
    private var frame = 0
    private var tone = 0
    private var detail = 0
    private var zoom = 0
    private var texel = 0

    override fun initGlFilter(context: Context) {
        val vertex = """
            attribute vec2 position;
            attribute vec2 textureCoord;
            varying vec2 uv;
            void main() {
                gl_Position = vec4(position, 0.0, 1.0);
                uv = textureCoord;
            }
        """.trimIndent()
        val fragment = GlUtil.getStringFromRaw(context, R.raw.image_adjustment_fragment)
        program = GlUtil.createProgram(vertex, fragment)
        position = glGetAttribLocation(program, "position")
        texture = glGetAttribLocation(program, "textureCoord")
        frame = glGetUniformLocation(program, "frame")
        tone = glGetUniformLocation(program, "tone")
        detail = glGetUniformLocation(program, "detail")
        zoom = glGetUniformLocation(program, "zoom")
        texel = glGetUniformLocation(program, "texel")
    }

    override fun drawFilter() {
        glUseProgram(program)
        quad.position(0)
        glVertexAttribPointer(position, 2, GL_FLOAT, false, 16, quad)
        glEnableVertexAttribArray(position)
        quad.position(2)
        glVertexAttribPointer(texture, 2, GL_FLOAT, false, 16, quad)
        glEnableVertexAttribArray(texture)
        val image = adjustments
        glUniform1f(zoom, image.zoomPercent.coerceIn(100, 400) / 100f)
        glUniform4f(tone, image.brightness / 200f, 1f + image.contrast / 100f,
            1f + image.saturation / 100f, image.temperature / 500f)
        glUniform2f(detail, 2f.pow(image.exposure / 50f), image.sharpness / 50f)
        glUniform2f(texel, 1f / getWidth(), 1f / getHeight())
        glActiveTexture(GL_TEXTURE0)
        glBindTexture(GL_TEXTURE_2D, previousTexId)
        glUniform1i(frame, 0)
    }

    override fun disableResources() {
        GlUtil.disableResources(texture, position)
    }

    override fun release() {
        glDeleteProgram(program)
    }
}
