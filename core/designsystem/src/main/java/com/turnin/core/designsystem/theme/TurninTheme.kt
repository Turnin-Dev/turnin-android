package com.turnin.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalIsDarkTheme = staticCompositionLocalOf { false }
private val LocalColorScheme = staticCompositionLocalOf { turninLightColor }
private val LocalTypography = staticCompositionLocalOf { TurninTypography() }
private val LocalShape = staticCompositionLocalOf { TurninShape() }
private val LocalTransition = staticCompositionLocalOf { TurninTransition() }

@Stable
object TurninTheme {
    /**
     * 현재 적용된 테마의 다크모드 여부
     *
     * OS 설정이 아닌 [TurninAppTheme]에 전달된 값을 따른다.
     * 앱 내 테마 설정과 어긋나지 않도록 컴포넌트에서는 `isSystemInDarkTheme()` 대신 이 값을 사용한다.
     */
    val isDarkTheme: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalIsDarkTheme.current

    val colorScheme: TurninColor
        @Composable
        @ReadOnlyComposable
        get() = LocalColorScheme.current

    val typography: TurninTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalTypography.current

    val shape: TurninShape
        @Composable
        @ReadOnlyComposable
        get() = LocalShape.current

    val transition: TurninTransition
        @Composable
        @ReadOnlyComposable
        get() = LocalTransition.current
}

@Composable
fun TurninAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) turninDarkColor else turninLightColor
    val typography = TurninTypography(
        display1 = display1(),
        title1 = title1(),
        title2 = title2(),
        headline1 = headline1(),
        headline2 = headline2(),
        headline3 = headline3(),
        headline4 = headline4(),
        headline5 = headline5(),
        body1 = body1(),
        body2 = body2(),
        body3 = body3(),
        bodyContent = bodyContent(),
        body4 = body4(),
        body5 = body5(),
        label1 = label1(),
        label2 = label2(),
        label3 = label3(),
        caption1 = caption1(),
        caption2 = caption2(),
        caption3 = caption3(),
    )

    @OptIn(ExperimentalMaterial3Api::class)
    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalColorScheme provides colorScheme,
        LocalTypography provides typography,
        LocalShape provides TurninShape(),
        LocalRippleConfiguration provides TurninRipple,
        LocalTransition provides TurninTransition(),
    ) {
        content()
    }
}
