package com.turnin.presentation.keywordDetail.view.pingPong

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turnin.core.designsystem.theme.TurninAppTheme
import com.turnin.core.designsystem.theme.TurninTheme
import com.turnin.core.presentation.ui.component.EmptyGuidance
import com.turnin.presentation.R

/**
 * 핑퐁이 없을 때 표시하는 안내 뷰
 *
 * @param isKeywordOwner 현재 사용자가 키워드 작성자인지 여부 (안내 문구가 달라진다.)
 * @param modifier [Modifier]
 */
@Composable
internal fun PingPongEmptyGuidance(
    isKeywordOwner: Boolean,
    modifier: Modifier = Modifier,
) {
    val title = if (isKeywordOwner) {
        stringResource(R.string.ping_pong_list_empty_title_owner)
    } else {
        stringResource(R.string.ping_pong_list_empty_title_viewer)
    }
    val description = if (isKeywordOwner) {
        stringResource(R.string.ping_pong_list_empty_description_owner)
    } else {
        stringResource(R.string.ping_pong_list_empty_description_viewer)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(IconTextGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // EmptyGuidance의 아이콘은 단색만 지원하므로 여러 색을 쓰는 아이콘은 따로 배치한다.
        EmptyIcon()
        EmptyGuidance(
            title = title,
            description = description,
        )
    }
}

/**
 * 질문(채워진 원)과 아직 없는 답변(점선 원)이 이어진 모양의 아이콘 (장식용)
 *
 * @param modifier [Modifier]
 */
@Composable
private fun EmptyIcon(
    modifier: Modifier = Modifier,
) {
    // drawable-night는 시스템 설정을 따르므로, 앱 테마와 어긋나지 않도록 직접 선택한다.
    val iconRes = if (TurninTheme.isDarkTheme) {
        R.drawable.ic_ping_pong_empty_dark
    } else {
        R.drawable.ic_ping_pong_empty
    }

    Box(
        modifier = modifier.size(IconSize),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            imageVector = ImageVector.vectorResource(iconRes),
            contentDescription = null,
        )
    }
}

private val IconTextGap = 16.dp
private val IconSize = 56.dp

// ------------------------------ Preview ------------------------------

@Preview(showBackground = true)
@Composable
private fun PingPongEmptyGuidancePreview() {
    PingPongEmptyGuidancePreviewContent(isDarkTheme = false)
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
private fun PingPongEmptyGuidanceDarkPreview() {
    PingPongEmptyGuidancePreviewContent(isDarkTheme = true)
}

@Preview(showBackground = true)
@Composable
private fun PingPongEmptyGuidanceComparePreview() {
    TurninAppTheme(darkTheme = false) {
        PingPongEmptyGuidance(
            modifier = Modifier.width(214.dp),
            isKeywordOwner = false,
        )
    }
}

@Composable
private fun PingPongEmptyGuidancePreviewContent(isDarkTheme: Boolean) {
    TurninAppTheme(darkTheme = isDarkTheme) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            PingPongEmptyGuidance(isKeywordOwner = false)
            PingPongEmptyGuidance(isKeywordOwner = true)
        }
    }
}
