package com.turnin.presentation.keywordDetail.view.pingPong

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turnin.core.designsystem.component.avatar.TurninAvatar
import com.turnin.core.designsystem.component.button.TurninIconButton
import com.turnin.core.designsystem.component.icon.TurninIconSize
import com.turnin.core.designsystem.theme.TurninAppTheme
import com.turnin.core.designsystem.theme.TurninTheme
import com.turnin.core.designsystem.util.icon.More
import com.turnin.core.designsystem.util.icon.TurninIcons
import com.turnin.presentation.R

/**
 * 핑퐁 아이템, 핑퐁 질문과 답변을 한 쌍으로 한다.
 *
 * @param modifier [Modifier]
 */
@Composable
internal fun PingPongItem(
    modifier: Modifier = Modifier,
) {
}

/**
 * 핑퐁 질문
 *
 * @param profileImageUrl 질문자 프로필 이미지 URL
 * @param userName 질문자 이름
 * @param elapsedTime 질문 작성 후 경과 시간 (예: 12분 전)
 * @param content 질문 내용
 * @param onMoreClick 더보기 버튼 클릭 시 콜백
 * @param modifier [Modifier]
 */
@Composable
private fun Question(
    profileImageUrl: String?,
    userName: String,
    elapsedTime: String,
    content: String,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(QuestionMoreGap),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(QuestionAvatarGap),
        ) {
            // 프로필 사진
            TurninAvatar(
                modifier = Modifier.size(QuestionAvatarSize),
                model = profileImageUrl,
                contentDescription = stringResource(R.string.ping_pong_item_avatar_content_desc),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(QuestionContentGap),
            ) {
                // 헤더
                QuestionHeader(
                    modifier = Modifier.fillMaxWidth(),
                    userName = userName,
                    elapsedTime = elapsedTime,
                )
                // 질문 내용
                Text(
                    text = content,
                    style = TurninTheme.typography.body3,
                    color = TurninTheme.colorScheme.textNormal,
                )
            }
        }
        // 더보기 버튼 (질문이 길어져도 버튼 영역을 침범하지 않도록 별도 배치)
        TurninIconButton(
            modifier = Modifier
                .padding(top = MoreIconTopPadding)
                .rotate(MORE_ICON_ROTATION_DEGREES),
            icon = TurninIcons.Default.Normal.More,
            iconSize = MoreIconSize,
            contentDescription = stringResource(R.string.ping_pong_item_btn_more),
            tint = TurninTheme.colorScheme.textAssist2,
            expandedTouchTarget = false,
            onClick = onMoreClick,
        )
    }
}

/**
 * 핑퐁 질문의 상단 영역 (Q 뱃지, 이름, 경과 시간)
 *
 * @param userName 질문자 이름
 * @param elapsedTime 질문 작성 후 경과 시간
 * @param modifier [Modifier]
 */
@Composable
private fun QuestionHeader(
    userName: String,
    elapsedTime: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuestionBadge()
        Text(
            modifier = Modifier
                .padding(start = QuestionBadgeGap)
                .weight(weight = 1f, fill = false),
            text = userName,
            style = TurninTheme.typography.body4,
            fontWeight = FontWeight.SemiBold,
            color = TurninTheme.colorScheme.textNormal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            modifier = Modifier.padding(start = QuestionHeaderGap),
            text = elapsedTime,
            style = TurninTheme.typography.label2,
            color = TurninTheme.colorScheme.textAssist2,
            maxLines = 1,
        )
    }
}

/**
 * 질문 표시용 Q 뱃지
 *
 * @param modifier [Modifier]
 */
@Composable
private fun QuestionBadge(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(QuestionBadgeSize)
            .background(color = TurninTheme.colorScheme.textNormal, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.ping_pong_item_question_badge),
            style = TurninTheme.typography.caption3,
            fontWeight = FontWeight.SemiBold,
            color = TurninTheme.colorScheme.backgroundNormal,
        )
    }
}

/**
 * 핑퐁 답변
 *
 * @param modifier [Modifier]
 */
@Composable
private fun Answer(
    modifier: Modifier = Modifier,
) {
}

private val QuestionAvatarSize = 32.dp
private val QuestionAvatarGap = 10.dp
private val QuestionContentGap = 6.dp
private val QuestionBadgeSize = 20.dp
private val QuestionBadgeGap = 5.dp
private val QuestionHeaderGap = 6.dp
private val QuestionHeaderHeight = 20.dp
private val QuestionMoreGap = 6.dp
private val MoreIconSize = TurninIconSize.Tiny

// 헤더 줄 중앙에 더보기 아이콘을 맞추기 위한 위쪽 여백 (Figma More 프레임의 상단 패딩)
private val MoreIconTopPadding = (QuestionHeaderHeight - MoreIconSize.size) / 2
private const val MORE_ICON_ROTATION_DEGREES = 90f

// ------------------------------ Preview ------------------------------

@Preview(showBackground = true)
@Composable
private fun QuestionPreview() {
    QuestionPreviewContent(isDarkTheme = false)
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
private fun QuestionDarkPreview() {
    QuestionPreviewContent(isDarkTheme = true)
}

// 디자인 시안과 직접 비교하는 용
@Preview(showBackground = true)
@Composable
private fun QuestionComparePreview() {
    TurninAppTheme {
        Question(
            modifier = Modifier.width(320.dp),
            profileImageUrl = null,
            userName = "mint_cho",
            elapsedTime = "12분 전",
            content = "입문자가 보기 좋은 자료가 있을까요?",
            onMoreClick = {},
        )
    }
}

@Composable
private fun QuestionPreviewContent(isDarkTheme: Boolean) {
    TurninAppTheme(darkTheme = isDarkTheme) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Question(
                modifier = Modifier.fillMaxWidth(),
                profileImageUrl = null,
                userName = "mint_cho",
                elapsedTime = "12분 전",
                content = "입문자가 보기 좋은 자료가 있을까요?",
                onMoreClick = {},
            )
            Question(
                modifier = Modifier.fillMaxWidth(),
                profileImageUrl = null,
                userName = "very_long_username_for_overflow_check",
                elapsedTime = "3일 전",
                content = "질문 내용이 길어지면 여러 줄로 표시돼요. 이름이 길면 말줄임 처리되고 경과 시간과 더보기 버튼은 항상 보여요.",
                onMoreClick = {},
            )
        }
    }
}
