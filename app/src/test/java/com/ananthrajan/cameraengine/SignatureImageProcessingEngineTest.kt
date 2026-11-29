package com.ananthrajan.cameraengine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignatureImageProcessingEngineTest {
    @Test fun rawIsAlwaysPassedThrough() {
        val plan = SignatureImageProcessingEngine.createPlan(
            SignatureImageProcessingEngine.CaptureProfile(
                SignatureImageProcessingEngine.CameraFacing.REAR,
                PhotoProcessingRoute.STANDARD_SDR,
                iso = 800,
                isRawOrDng = true
            )
        )
        assertEquals(SignatureImageProcessingEngine.OutputPath.RAW_DNG_PASSTHROUGH, plan.outputPath)
        assertTrue(plan.stages.isEmpty())
        assertFalse(plan.mayReencodeSdrJpeg)
    }

    @Test fun ultraHdrAndOemOutputsAreNeverReencoded() {
        val ultra = SignatureImageProcessingEngine.createPlan(
            SignatureImageProcessingEngine.CaptureProfile(
                SignatureImageProcessingEngine.CameraFacing.REAR,
                PhotoProcessingRoute.ULTRA_HDR,
                iso = 100
            )
        )
        val oem = SignatureImageProcessingEngine.createPlan(
            SignatureImageProcessingEngine.CaptureProfile(
                SignatureImageProcessingEngine.CameraFacing.REAR,
                PhotoProcessingRoute.OEM_EXTENSION,
                iso = 100
            )
        )
        assertFalse(ultra.mayReencodeSdrJpeg)
        assertFalse(oem.mayReencodeSdrJpeg)
        assertTrue(ultra.stages.isEmpty())
        assertTrue(oem.stages.isEmpty())
    }

    @Test fun nightAndPortraitStagesRequireRealInputs() {
        val profile = SignatureImageProcessingEngine.CaptureProfile(
            SignatureImageProcessingEngine.CameraFacing.REAR,
            PhotoProcessingRoute.STANDARD_SDR,
            iso = 1600,
            hasMultipleFrames = false,
            hasDepthData = false
        )
        val plan = SignatureImageProcessingEngine.createPlan(profile)
        assertFalse(plan.stages.contains(SignatureImageProcessingEngine.Stage.NIGHT_MULTI_FRAME))
        assertFalse(plan.stages.contains(SignatureImageProcessingEngine.Stage.PORTRAIT_SEGMENTATION))
    }

    @Test fun nightAndPortraitStagesAppearOnlyWhenInputsExist() {
        val profile = SignatureImageProcessingEngine.CaptureProfile(
            SignatureImageProcessingEngine.CameraFacing.REAR,
            PhotoProcessingRoute.STANDARD_SDR,
            iso = 1600,
            hasMultipleFrames = true,
            hasDepthData = true
        )
        val plan = SignatureImageProcessingEngine.createPlan(
            profile,
            SignatureImageProcessingEngine.UserOptions(portraitEnabled = true)
        )
        assertTrue(plan.stages.contains(SignatureImageProcessingEngine.Stage.NIGHT_MULTI_FRAME))
        assertTrue(plan.stages.contains(SignatureImageProcessingEngine.Stage.PORTRAIT_SEGMENTATION))
    }
}