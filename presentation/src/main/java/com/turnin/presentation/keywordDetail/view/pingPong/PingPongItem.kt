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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.turnin.core.designsystem.component.avatar.TurninAvatar
import com.turnin.core.designsystem.component.button.TurninIconButton
import com.turnin.core.designsystem.component.icon.TurninIconSize
import com.turnin.core.designsystem.component.skeleton.SkeletonBox
import com.turnin.core.designsystem.theme.TurninAppTheme
import com.turnin.core.designsystem.theme.TurninTheme
import com.turnin.core.designsystem.util.click.clickableSingle
import com.turnin.core.designsystem.util.icon.More
import com.turnin.core.designsystem.util.icon.TurninIcons
import com.turnin.presentation.R
import com.turnin.presentation.keywordDetail.model.pingPong.AnswerState
import com.turnin.presentation.keywordDetail.model.pingPong.UiPingPong
import com.turnin.presentation.keywordDetail.model.pingPong.UiPingPongDetail
import com.turnin.presentation.keywordDetail.model.pingPong.UiPingPongQuestioner
import kotlin.math.PI

/**
 * 핑퐁 아이템, 핑퐁 질문과 답변을 한 쌍으로 한다.
 *
 * @param pingPongDetail 핑퐁 상세 정보
 * @param isAnswering 이 핑퐁에 답변을 작성 중인지 여부 (화면 상태, true이면 [AnswerState.Pending]을 [AnswerState.Writing]으로 표시)
 * @param onAnswerClick 답변 남기기 클릭 시 콜백 ([AnswerState.Pending]에서만 사용)
 * @param onQuestionMoreClick 질문의 더보기 버튼 클릭 시 콜백
 * @param onAnswerMoreClick 답변의 더보기 버튼 클릭 시 콜백 ([AnswerState.Answered]에서만 사용)
 * @param modifier [Modifier]
 */
@Composable
internal fun PingPongItem(
    pingPongDetail: UiPingPongDetail,
    isAnswering: Boolean,
    onAnswerClick: () -> Unit,
    onQuestionMoreClick: () -> Unit,
    onAnswerMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ItemGap),
    ) {
        Question(
            modifier = Modifier.fillMaxWidth(),
            profileImageUrl = pingPongDetail.questioner.profileImageUrl,
            userName = pingPongDetail.questioner.userName,
            elapsedTime = pingPongDetail.pingPong.createdAt,
            content = pingPongDetail.pingPong.question,
            onMoreClick = onQuestionMoreClick,
        )
        // 답변 영역을 표시하지 않는 경우(타인 시점에서 답변 없음)는 null
        pingPongDetail.answerState?.let { answerState ->
            Answer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = QuestionAvatarSize + QuestionAvatarGap),
                state = answerState.withAnswering(isAnswering),
                onAnswerClick = onAnswerClick,
                onMoreClick = onAnswerMoreClick,
            )
        }
    }
}

/**
 * 서버 데이터 기준 답변 상태에 화면 상태(답변 작성 중 여부)를 반영한 표시용 상태를 반환한다.
 *
 * 작성 중 상태는 서버 데이터가 아닌 화면 상태이므로 모델에 두지 않고, 모델 복사 없이 여기서만 결정한다.
 */
private fun AnswerState.withAnswering(isAnswering: Boolean): AnswerState =
    if (isAnswering && this is AnswerState.Pending) AnswerState.Writing else this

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
        horizontalArrangement = Arrangement.spacedBy(MoreButtonGap),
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
                verticalArrangement = Arrangement.spacedBy(ContentGap),
            ) {
                // 헤더
                PingPongHeader(
                    modifier = Modifier.fillMaxWidth(),
                    badge = {
                        Badge(
                            label = stringResource(R.string.ping_pong_item_question_badge),
                            containerColor = TurninTheme.colorScheme.textNormal,
                            contentColor = TurninTheme.colorScheme.backgroundNormal,
                        )
                    },
                    title = userName,
                    titleColor = TurninTheme.colorScheme.textNormal,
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
        MoreButton(onClick = onMoreClick)
    }
}

/**
 * 핑퐁 답변
 *
 * @param state 답변 표시 상태
 * @param onAnswerClick 답변 남기기 클릭 시 콜백 ([AnswerState.Pending]에서만 사용)
 * @param onMoreClick 더보기 버튼 클릭 시 콜백 ([AnswerState.Answered]에서만 사용)
 * @param modifier [Modifier]
 */
@Composable
private fun Answer(
    state: AnswerState,
    onAnswerClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        AnswerState.Pending -> PingPongHeader(
            modifier = modifier.clickableSingle(role = Role.Button, onClick = onAnswerClick),
            badge = { PendingAnswerBadge() },
            title = stringResource(R.string.ping_pong_item_answer_pending),
            titleColor = TurninTheme.colorScheme.primary,
        )

        AnswerState.Writing -> PingPongHeader(
            modifier = modifier,
            badge = { AnswerBadge() },
            title = stringResource(R.string.ping_pong_item_answer_writing),
            titleColor = TurninTheme.colorScheme.textAssist,
        )

        AnswerState.Hidden -> Text(
            modifier = modifier,
            text = stringResource(R.string.ping_pong_item_answer_hidden),
            style = TurninTheme.typography.body3,
            color = TurninTheme.colorScheme.textAssist2,
        )

        is AnswerState.Answered -> AnsweredContent(
            modifier = modifier,
            state = state,
            onMoreClick = onMoreClick,
        )
    }
}

/**
 * 답변이 달린 상태의 답변 (헤더, 답변 내용, 더보기 버튼)
 *
 * @param state 답변 상태
 * @param onMoreClick 더보기 버튼 클릭 시 콜백
 * @param modifier [Modifier]
 */
@Composable
private fun AnsweredContent(
    state: AnswerState.Answered,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = if (state.isMyAnswer) {
        stringResource(R.string.ping_pong_item_answer_my_answer)
    } else {
        stringResource(R.string.ping_pong_item_answer_keyword_author)
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MoreButtonGap),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ContentGap),
        ) {
            // 헤더
            PingPongHeader(
                modifier = Modifier.fillMaxWidth(),
                badge = { AnswerBadge() },
                title = title,
                titleColor = TurninTheme.colorScheme.primary,
                elapsedTime = state.elapsedTime,
            )
            // 답변 내용
            Text(
                text = state.content,
                style = TurninTheme.typography.body3,
                color = TurninTheme.colorScheme.textNormal,
            )
        }
        // 더보기 버튼 (질문과 같은 이유로 별도 배치)
        MoreButton(onClick = onMoreClick)
    }
}

/**
 * 핑퐁 질문·답변의 상단 영역 (뱃지, 제목, 경과 시간)
 *
 * @param title 제목 (질문자 이름, 답변 상태 문구 등)
 * @param titleColor 제목 색상
 * @param badge 제목 앞의 뱃지
 * @param modifier [Modifier]
 * @param elapsedTime 작성 후 경과 시간, `null`이면 표시하지 않는다.
 */
@Composable
private fun PingPongHeader(
    title: String,
    titleColor: Color,
    badge: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    elapsedTime: String? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        badge()
        Text(
            modifier = Modifier
                .padding(start = BadgeTitleGap)
                .weight(weight = 1f, fill = false),
            text = title,
            style = TurninTheme.typography.body3,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (elapsedTime != null) {
            Text(
                modifier = Modifier.padding(start = TitleElapsedTimeGap),
                text = elapsedTime,
                style = TurninTheme.typography.label2,
                color = TurninTheme.colorScheme.textAssist2,
                maxLines = 1,
            )
        }
    }
}

/**
 * 질문(Q)·답변(A)을 나타내는 원형 뱃지
 *
 * @param label 뱃지 글자
 * @param containerColor 배경 색상
 * @param contentColor 글자 색상
 * @param modifier [Modifier]
 */
@Composable
private fun Badge(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(BadgeSize)
            .background(color = containerColor, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        BadgeLabel(label = label, color = contentColor)
    }
}

/**
 * 답변 A 뱃지
 *
 * @param modifier [Modifier]
 */
@Composable
private fun AnswerBadge(
    modifier: Modifier = Modifier,
) {
    Badge(
        modifier = modifier,
        label = stringResource(R.string.ping_pong_item_answer_badge),
        containerColor = TurninTheme.colorScheme.primary,
        contentColor = TurninTheme.colorScheme.staticWhite,
    )
}

/**
 * 답변 대기 중인 A 뱃지 (점선 테두리)
 *
 * 답변 작성 중으로 바뀔 때 레이아웃이 흔들리지 않도록 기본 뱃지와 같은 크기로 그린다.
 *
 * @param modifier [Modifier]
 */
@Composable
private fun PendingAnswerBadge(
    modifier: Modifier = Modifier,
) {
    val strokeColor = TurninTheme.colorScheme.primary

    Box(
        modifier = modifier
            .size(BadgeSize)
            .drawBehind {
                val strokeWidth = PendingBadgeStrokeWidth.toPx()
                // 점선이 테두리 선 안쪽에 위치할 수 있도록 계산, (반지름 - 선 두께) / 2
                val radius = (size.minDimension - strokeWidth) / 2
                // 1개의 점선 길이는 원의 길이를 dash(12)와 빈칸(12) 개수의 합으로 나눈 것으로 계산
                // 2πr / 24 -> (원의 길이 / dash 개수 + 빈칸 개수)
                val dashLength = (2 * PI.toFloat() * radius) / (PENDING_BADGE_DASH_COUNT * 2)
                drawCircle(
                    color = strokeColor,
                    radius = radius,
                    style = Stroke(
                        width = strokeWidth,
                        // intervals는 점선과 빈칸을 같은 길이로 번갈아 반복
                        // phase는 3·6·9·12시 방향에 점선의 중앙이 오도록 맞춘다. (시안과 동일)
                        // 원은 3시 방향에서부터 그려지므로, phase를 점선 길이의 절반만큼 준다.
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(dashLength, dashLength),
                            phase = dashLength / 2,
                        ),
                    ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        BadgeLabel(
            label = stringResource(R.string.ping_pong_item_answer_badge),
            color = strokeColor,
        )
    }
}

/**
 * 뱃지 안의 글자
 *
 * @param label 뱃지 글자
 * @param color 글자 색상
 */
@Composable
private fun BadgeLabel(
    label: String,
    color: Color,
) {
    Text(
        text = label,
        style = TurninTheme.typography.caption3,
        fontWeight = FontWeight.SemiBold,
        color = color,
    )
}

/**
 * 핑퐁 질문·답변의 더보기 버튼
 *
 * @param onClick 클릭 시 콜백
 * @param modifier [Modifier]
 */
@Composable
private fun MoreButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TurninIconButton(
        // padding, rotate 순서 유의 (rotate가 먼저 적용되면 여백도 회전될 수 있다)
        modifier = modifier
            .padding(top = MoreIconTopPadding)
            .rotate(MORE_ICON_ROTATION_DEGREES),
        icon = TurninIcons.Default.Normal.More,
        iconSize = MoreIconSize,
        contentDescription = stringResource(R.string.ping_pong_item_btn_more),
        tint = TurninTheme.colorScheme.textAssist2,
        expandedTouchTarget = false,
        onClick = onClick,
    )
}

// ------------------------------ Skeleton ------------------------------

/**
 * 핑퐁 아이템 스켈레톤
 *
 * @param modifier [Modifier]
 */
@Composable
internal fun PingPongItemSkeleton(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(QuestionAvatarGap),
    ) {
        SkeletonBox(
            modifier = Modifier.size(QuestionAvatarSize),
            shape = CircleShape,
        )
        Column(verticalArrangement = Arrangement.spacedBy(SkeletonLineGap)) {
            SkeletonLineSizes.forEach { lineSize ->
                SkeletonBox(modifier = Modifier.size(lineSize))
            }
        }
    }
}

private val SkeletonLineGap = 10.dp
private val SkeletonLineSizes = listOf(
    DpSize(width = 123.dp, height = 19.dp),
    DpSize(width = 137.dp, height = 19.dp),
    DpSize(width = 160.dp, height = 19.dp),
)

private val QuestionAvatarSize = 32.dp
private val QuestionAvatarGap = 10.dp

// 질문과 답변 사이 간격
private val ItemGap = 16.dp

// 헤더와 본문 사이 간격 (질문·답변 공통)
private val ContentGap = 6.dp
private val BadgeSize = 20.dp
private val PendingBadgeStrokeWidth = 1.5.dp
private const val PENDING_BADGE_DASH_COUNT = 12
private val BadgeTitleGap = 5.dp
private val TitleElapsedTimeGap = 6.dp
private val HeaderHeight = BadgeSize
private val MoreButtonGap = 6.dp
private val MoreIconSize = TurninIconSize.Tiny

// 헤더 줄 중앙에 더보기 아이콘을 맞추기 위한 위쪽 여백 (Figma More 프레임의 상단 패딩)
private val MoreIconTopPadding = (HeaderHeight - MoreIconSize.size) / 2
private const val MORE_ICON_ROTATION_DEGREES = 90f

// ------------------------------ Preview ------------------------------

@Preview(showBackground = true)
@Composable
private fun PingPongItemPreview() {
    PingPongItemPreviewContent(isDarkTheme = false)
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
private fun PingPongItemDarkPreview() {
    PingPongItemPreviewContent(isDarkTheme = true)
}

// 디자인 시안과 직접 비교하는 용
@Preview(showBackground = true)
@Composable
private fun PingPongItemComparePreview() {
    TurninAppTheme {
        PingPongItem(
            modifier = Modifier.width(292.5.dp),
            pingPongDetail = previewPingPongDetail(answerState = AnswerState.Pending),
            isAnswering = false,
            onAnswerClick = {},
            onQuestionMoreClick = {},
            onAnswerMoreClick = {},
        )
    }
}

@Composable
private fun PingPongItemPreviewContent(isDarkTheme: Boolean) {
    // 핑퐁 상세 정보 to 답변 작성 중 여부
    val pingPongDetails = listOf(
        // 키워드 작성자 시점
        previewPingPongDetail(answerState = AnswerState.Pending) to false,
        previewPingPongDetail(answerState = AnswerState.Pending) to true,
        previewPingPongDetail(
            answerState = AnswerState.Answered(
                isMyAnswer = true,
                elapsedTime = "2분 전",
                content = "SNS에서 우연히 보고\n계속 눈에 밟혀서 파봤어요.",
            ),
        ) to false,
        // 타인 시점
        previewPingPongDetail(
            answerState = AnswerState.Answered(
                isMyAnswer = false,
                elapsedTime = "2분 전",
                content = "SNS에서 우연히 보고\n계속 눈에 밟혀서 파봤어요.",
            ),
        ) to false,
        previewPingPongDetail(answerState = AnswerState.Hidden) to false,
        previewPingPongDetail(answerState = null) to false,
    )

    TurninAppTheme(darkTheme = isDarkTheme) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            pingPongDetails.forEach { (pingPongDetail, isAnswering) ->
                PingPongItem(
                    modifier = Modifier.fillMaxWidth(),
                    pingPongDetail = pingPongDetail,
                    isAnswering = isAnswering,
                    onAnswerClick = {},
                    onQuestionMoreClick = {},
                    onAnswerMoreClick = {},
                )
            }
        }
    }
}

private fun previewPingPongDetail(answerState: AnswerState?) = UiPingPongDetail(
    pingPong = UiPingPong(
        id = 1L,
        userKeywordId = 1L,
        questionerId = 2L,
        question = "입문자가 보기 좋은 자료가 있을까요?",
        createdAt = "12분 전",
        updatedAt = "12분 전",
    ),
    questioner = UiPingPongQuestioner(
        userId = 2L,
        userName = "mint_cho",
        profileImageUrl = null,
    ),
    answerState = answerState,
)

@Preview(showBackground = true)
@Composable
private fun PingPongItemSkeletonPreview() {
    TurninAppTheme {
        PingPongItemSkeleton(modifier = Modifier.width(292.5.dp))
    }
}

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

@Preview(showBackground = true)
@Composable
private fun AnswerPreview() {
    AnswerPreviewContent(isDarkTheme = false)
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
private fun AnswerDarkPreview() {
    AnswerPreviewContent(isDarkTheme = true)
}

// 디자인 시안과 직접 비교하는 용
@Preview(showBackground = true)
@Composable
private fun AnswerComparePreview() {
    TurninAppTheme {
        Answer(
            modifier = Modifier.width(301.dp),
            state = AnswerState.Answered(
                isMyAnswer = false,
                elapsedTime = "2분 전",
                content = "SNS에서 우연히 보고\n계속 눈에 밟혀서 파봤어요.",
            ),
            onAnswerClick = {},
            onMoreClick = {},
        )
    }
}

@Composable
private fun AnswerPreviewContent(isDarkTheme: Boolean) {
    val states = listOf(
        AnswerState.Pending,
        AnswerState.Writing,
        AnswerState.Hidden,
        AnswerState.Answered(
            isMyAnswer = false,
            elapsedTime = "2분 전",
            content = "SNS에서 우연히 보고\n계속 눈에 밟혀서 파봤어요.",
        ),
        AnswerState.Answered(
            isMyAnswer = true,
            elapsedTime = "2분 전",
            content = "답변 내용이 길어지면 여러 줄로 표시돼요. 더보기 버튼은 별도 열에 있어서 답변 내용과 겹치지 않아요.",
        ),
    )

    TurninAppTheme(darkTheme = isDarkTheme) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            states.forEach { state ->
                Answer(
                    modifier = Modifier.fillMaxWidth(),
                    state = state,
                    onAnswerClick = {},
                    onMoreClick = {},
                )
            }
        }
    }
}
