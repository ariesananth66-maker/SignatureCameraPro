package com.ananthrajan.cameraengine

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoProcessingPolicyTest {
    @Test fun standardSdrUsesStandardRoute() {
        assertEquals(PhotoProcessingRoute.STANDARD_SDR, PhotoProcessingPolicy.select(false, false, false))
    }

    @Test fun fullFrameSdrUsesFullFrameRoute() {
        assertEquals(PhotoProcessingRoute.FULL_FRAME_SDR, PhotoProcessingPolicy.select(true, false, false))
    }

    @Test fun ultraHdrTakesPrecedenceOverFullFrame() {
        assertEquals(PhotoProcessingRoute.ULTRA_HDR, PhotoProcessingPolicy.select(true, true, false))
    }

    @Test fun oemExtensionTakesPrecedenceOverOtherRoutes() {
        assertEquals(PhotoProcessingRoute.OEM_EXTENSION, PhotoProcessingPolicy.select(true, true, true))
    }
}