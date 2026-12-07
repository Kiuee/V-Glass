package com.moji.liquidglass.ui.screen.barstyle

import com.moji.liquidglass.R
import com.moji.liquidglass.config.ModuleConfig

/**
 * 玻璃栏样式预设：完整样式而非单字段增量。
 *
 * 应用预设 = 全部样式字段恢复默认值，再叠加该预设的四项差异；非样式字段（总开关、
 * 按应用开关、内容延伸、采样/降帧等）保持不变。
 */
internal enum class BarStylePreset(
    val labelRes: Int,
    private val blurDp: Float,
    private val surfaceAlpha: Float,
    private val refractionAmountScale: Float,
    private val refractionHeightScale: Float,
) {
    /** 当前默认样式：四项同样取默认值，等价于“还原默认”。 */
    Blur(
        labelRes = R.string.bar_preset_blur,
        blurDp = ModuleConfig.DEFAULT.barBlurDp,
        surfaceAlpha = ModuleConfig.DEFAULT.barSurfaceAlpha,
        refractionAmountScale = ModuleConfig.DEFAULT.barRefractionAmountScale,
        refractionHeightScale = ModuleConfig.DEFAULT.barRefractionHeightScale,
    ),

    /** 通透：其余样式参数仍为默认值，四项更浅的模糊/更高的表面色与折射。 */
    Clear(
        labelRes = R.string.bar_preset_clear,
        blurDp = 2f,
        surfaceAlpha = 0.35f,
        refractionAmountScale = 1.5f,
        refractionHeightScale = 1f,
    );

    /** 应用预设：全部样式字段回默认，再覆盖四项；非样式字段原样保留。 */
    fun appliedTo(config: ModuleConfig): ModuleConfig =
        config.withBarStyleDefaults().copy(
            barBlurDp = blurDp,
            barSurfaceAlpha = surfaceAlpha,
            barRefractionAmountScale = refractionAmountScale,
            barRefractionHeightScale = refractionHeightScale,
        )

    /** 当前完整样式是否与该预设一致（appliedTo 只改样式字段，可整体比较）。 */
    fun matches(config: ModuleConfig): Boolean = appliedTo(config) == config
}
