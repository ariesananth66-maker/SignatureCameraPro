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

    @Test fun rearNoiseCleanupSkipsMissingOrModerateIso() {
        assertEquals(RearSoftwareNoiseCleanup.NONE, RearNoiseReductionPolicy.select(null, null, 2))
        assertEquals(RearSoftwareNoiseCleanup.NONE, RearNoiseReductionPolicy.select(1034, 1, 2))
        assertEquals(RearSoftwareNoiseCleanup.NONE, RearNoiseReductionPolicy.select(1599, 1, 2))
    }

    @Test fun rearNoiseCleanupTrustsAppliedHighQualityHalProcessing() {
        assertEquals(RearSoftwareNoiseCleanup.NONE, RearNoiseReductionPolicy.select(2609, 2, 2))
    }

    @Test fun rearNoiseCleanupRecommendsChromaOnlyForHighIsoWithoutHighQualityHal() {
        assertEquals(RearSoftwareNoiseCleanup.CHROMA_ONLY, RearNoiseReductionPolicy.select(1905, 1, 2))
        assertEquals(RearSoftwareNoiseCleanup.CHROMA_ONLY, RearNoiseReductionPolicy.select(2609, null, 2))
    }

    @Test fun rearNoiseCleanupIncludesExactIsoThreshold() {
        assertEquals(RearSoftwareNoiseCleanup.CHROMA_ONLY, RearNoiseReductionPolicy.select(1600, 1, 2))
    }

    @Test fun rearNoiseCleanupRejectsInvalidThreshold() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            RearNoiseReductionPolicy.select(2609, null, 2, 0)
        }
    }
}