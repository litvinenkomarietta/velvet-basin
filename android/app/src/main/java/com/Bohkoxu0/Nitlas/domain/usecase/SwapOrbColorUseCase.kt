package com.Bohkoxu0.Nitlas.domain.usecase

import com.Bohkoxu0.Nitlas.domain.model.OrbColor

class SwapOrbColorUseCase {

    operator fun invoke(
        held: OrbColor?,
        required: OrbColor?,
        gateAvailable: Boolean,
        focusedTier: Int,
        gateTier: Int
    ): OrbColor? {
        if (!gateAvailable) return null
        if (focusedTier != gateTier) return null
        if (held == null || required == null) return null
        if (held == required) return null
        return required
    }
}
