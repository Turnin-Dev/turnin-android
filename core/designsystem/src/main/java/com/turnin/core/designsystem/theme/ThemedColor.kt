package com.turnin.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

/**
 * 라이트/다크 테마별 색상 쌍
 *
 * 특정 컴포넌트에서만 쓰는 색상처럼 시맨틱 팔레트([TurninColor])에 둘 필요가 없는 색상을
 * 컴포넌트에서 관리할 때 사용한다. 여러 곳에서 같은 의미로 쓰이게 되면 [TurninColor]로 옮긴다.
 *
 * @property light 라이트 테마 색상
 * @property dark 다크 테마 색상
 */
@Immutable
data class ThemedColor(
    val light: Color,
    val dark: Color,
) {
    /**
     * [TurninTheme.isDarkTheme]에 맞는 색상
     */
    val current: Color
        @Composable
        @ReadOnlyComposable
        get() = if (TurninTheme.isDarkTheme) dark else light
}
