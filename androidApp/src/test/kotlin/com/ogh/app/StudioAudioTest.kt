package org.aossie.ogh

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertContentEquals

class StudioAudioTest {
    @Test fun gainClipsBothPolaritiesWithoutWrapping() {
        val pcm = byteArrayOf(0, 64, -1, -65)
        assertEquals(32768, applyGain(pcm, 2.0))
        assertContentEquals(byteArrayOf(-1, 127, 0, -128), pcm)
    }

    @Test fun unityPreservesStereoAndSilence() {
        val pcm = byteArrayOf(0, 0, -1, -1, 1, 0, 0, 0)
        val original = pcm.copyOf()
        assertEquals(1, applyGain(pcm, 1.0))
        assertContentEquals(original, pcm)
        assertEquals(0, applyGain(ByteArray(24), 1.0))
    }
}
