package com.ananthrajan.cameraengine

import org.junit.Assert.assertEquals
import org.junit.Test

class SignatureNaturalColorCalibrationTest {
    @Test fun missingProfileMustBypass() {
        assertEquals(
            SignatureNaturalColorCalibration.Readiness.BYPASS_PROFILE_MISSING,
            SignatureNaturalColorCalibration.evaluate(null).readiness
        )
    }

    @Test fun incompleteProfileMustBypass() {
        val profile = SignatureNaturalColorCalibration.MeasuredProfile(
            profileId = "test-profile",
            cameraFacing = SignatureNaturalColorCalibration.CameraFacing.REAR,
            referenceTargetId = "",
            referenceIlluminantId = "D65",
            sourceSampleIds = listOf("sample-1"),
            channelGains = listOf(1f, 1f, 1f),
            colorCorrectionMatrix3x3 = List(9) { if (it % 4 == 0) 1f else 0f },
            workingColorSpace = "sRGB",
            measurementNotes = "unit test"
        )
        assertEquals(
            SignatureNaturalColorCalibration.Readiness.BYPASS_INVALID_PROFILE,
            SignatureNaturalColorCalibration.evaluate(profile).readiness
        )
    }

    @Test fun completeMeasuredProfilePassesStructuralGateOnly() {
        val profile = SignatureNaturalColorCalibration.MeasuredProfile(
            profileId = "test-profile",
            cameraFacing = SignatureNaturalColorCalibration.CameraFacing.REAR,
            referenceTargetId = "neutral-card-01",
            referenceIlluminantId = "D65",
            sourceSampleIds = listOf("sample-1", "sample-2"),
            channelGains = listOf(1f, 1f, 1f),
            colorCorrectionMatrix3x3 = List(9) { if (it % 4 == 0) 1f else 0f },
            workingColorSpace = "sRGB",
            measurementNotes = "synthetic unit-test fixture; not a camera calibration"
        )
        assertEquals(
            SignatureNaturalColorCalibration.Readiness.READY,
            SignatureNaturalColorCalibration.evaluate(profile).readiness
        )
    }
}