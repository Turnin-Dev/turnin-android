package com.turnin.core.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.turnin.core.designsystem.theme.TurninAppTheme
import com.turnin.core.designsystem.theme.TurninTheme
import com.turnin.core.designsystem.util.icon.Exclamation
import com.turnin.core.designsystem.util.icon.TurninIconType
import com.turnin.core.designsystem.util.icon.TurninIcons
import com.turnin.core.presentation.R
import com.turnin.core.presentation.ui.util.PreviewLightDarkWithBackground

/**
 * 빈 화면 안내 뷰
 *
 * 모든 파라미터는 선택 사항이다. 단, 단일 타이틀인 경우에만 형태가 약간 다르다.
 *
 * @param modifier [Modifier]
 * @param icon 아이콘
 * @param title 주 제목
 * @param description 부가 설명
 */
@Composable
fun EmptyGuidance(
    modifier: Modifier = Modifier,
    icon: TurninIconType? = null,
    title: String? = null,
    description: String? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (title != null && icon == null && description == null) {
            // 단일 타이틀
            Text(
                text = title,
                style = TurninTheme.typography.headline3,
                fontWeight = FontWeight.Medium,
                color = TurninTheme.colorScheme.textAssist2,
                textAlign = TextAlign.Center,
            )
        } else {
            // 상단 아이콘
            icon?.let {
                Icon(
                    modifier = Modifier
                        .size(56.dp)
                        .background(TurninTheme.colorScheme.primary.copy(0.1f), CircleShape)
                        .padding(4.dp),
                    imageVector = it.imageVector,
                    contentDescription = stringResource(R.string.empty_guidance_icon_content_desc),
                    tint = TurninTheme.colorScheme.primary,
                )
            }

            // 타이틀
            title?.let {
                Text(
                    text = it,
                    style = TurninTheme.typography.headline4,
                    fontWeight = FontWeight.SemiBold,
                    color = TurninTheme.colorScheme.textNormal,
                    textAlign = TextAlign.Center,
                )
            }

            // 설명
            description?.let {
                Text(
                    text = it,
                    style = TurninTheme.typography.body3.copy(lineHeight = 22.4.sp),
                    fontWeight = FontWeight.Normal,
                    color = TurninTheme.colorScheme.textAssist2,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ------------------------------ Previews ------------------------------

@PreviewLightDarkWithBackground
@Composable
private fun EmptyGuidance_Full_Preview() {
    TurninAppTheme {
        EmptyGuidance(
            icon = TurninIcons.Filled.Normal.Exclamation,
            title = "아직 키워드가 없어요",
            description = "나를 구성하고 있는 키워드를 추가하고,\n" +
                "유사한 키워드로 소통하는 다른 사람들을\n" +
                "탐색해봐요",
        )
    }
}

@PreviewLightDarkWithBackground
@Composable
private fun EmptyGuidance_Without_Icon_Preview() {
    TurninAppTheme {
        EmptyGuidance(
            title = "아직 키워드가 없어요",
            description = "나를 구성하고 있는 키워드를 추가하고,\n" +
                "유사한 키워드로 소통하는 다른 사람들을\n" +
                "탐색해봐요",
        )
    }
}

@PreviewLightDarkWithBackground
@Composable
private fun EmptyGuidance_Only_Title_Preview() {
    TurninAppTheme {
        EmptyGuidance(
            title = "아직 키워드가 없어요",
        )
    }
}
