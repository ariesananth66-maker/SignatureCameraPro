package com.ananthrajan.cameraengine

/**
 * Selects the safe output path before any pixel processing is attempted.
 *
 * Vendor-managed formats must bypass Bitmap re-encoding: Ultra HDR carries a
 * gain map and OEM extensions may carry vendor-specific processing/metadata.
 * RAW/DNG is captured by the separate Camera2 pipeline and never enters here.
 */
internal enum class PhotoProcessingRoute {
    STANDARD_SDR,
    FULL_FRAME_SDR,
    ULTRA_HDR,
    OEM_EXTENSION
}

internal object PhotoProcessingPolicy {
    fun select(
        fullFrame: Boolean,
        ultraHdr: Boolean,
        oemExtension: Boolean
    ): PhotoProcessingRoute = when {
        oemExtension -> PhotoProcessingRoute.OEM_EXTENSION
        ultraHdr -> PhotoProcessingRoute.ULTRA_HDR
        fullFrame -> PhotoProcessingRoute.FULL_FRAME_SDR
        else -> PhotoProcessingRoute.STANDARD_SDR
    }
}


/**
 * A conservative recommendation for a future rear-camera software cleanup pass.
 * The camera HAL remains the primary denoiser; software chroma cleanup is only
 * considered for genuinely high ISO frames when HIGH_QUALITY was not applied.
 */
internal enum class RearSoftwareNoiseCleanup {
    NONE,
    CHROMA_ONLY
}

internal object RearNoiseReductionPolicy {
    const val DEFAULT_MINIMUM_ISO = 1600

    fun select(
        iso: Int?,
        appliedNoiseReductionMode: Int?,
        highQualityMode: Int,
        minimumIso: Int = DEFAULT_MINIMUM_ISO
    ): RearSoftwareNoiseCleanup {
        require(minimumIso > 0) { "minimumIso must be positive" }
        if (iso == null || iso < minimumIso) return RearSoftwareNoiseCleanup.NONE
        if (appliedNoiseReductionMode == highQualityMode) return RearSoftwareNoiseCleanup.NONE
        return RearSoftwareNoiseCleanup.CHROMA_ONLY
    }
}
