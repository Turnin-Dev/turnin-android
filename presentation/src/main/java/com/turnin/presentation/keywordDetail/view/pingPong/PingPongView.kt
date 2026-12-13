package com.turnin.presentation.keywordDetail.view.pingPong

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.turnin.core.designsystem.theme.TurninAppTheme
import com.turnin.core.designsystem.theme.TurninTheme
import com.turnin.core.domain.pingPong.model.PingPongCounts
import com.turnin.core.presentation.ui.component.error.FooterError
import com.turnin.core.presentation.ui.component.lazycolumn.pagingItem
import com.turnin.presentation.R
import com.turnin.presentation.keywordDetail.model.pingPong.AnswerState
import com.turnin.presentation.keywordDetail.model.pingPong.UiPingPong
import com.turnin.presentation.keywordDetail.model.pingPong.UiPingPongDetail
import com.turnin.presentation.keywordDetail.model.pingPong.UiPingPongQuestioner
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * [LazyListScope] 범위 내에 있는 핑퐁 영역 (타이틀, 핑퐁 목록)
 *
 * 키워드 내용과 함께 스크롤되도록 화면의 `LazyColumn` 안에 이어 붙여 사용한다. 좌우 여백은 `LazyColumn`에서 지정한다.
 *
 * @param pingPongItems 핑퐁 페이징 목록
 * @param counts 핑퐁 전체 개수, 아직 조회되지 않았으면 `null`
 * @param isKeywordOwner 현재 사용자가 키워드 작성자인지 여부
 * @param answeringPingPongId 답변을 작성 중인 핑퐁 ID, 없으면 `null`
 * @param onAnswerClick 답변 남기기 클릭 시 콜백
 * @param onQuestionMoreClick 질문의 더보기 버튼 클릭 시 콜백
 * @param onAnswerMoreClick 답변의 더보기 버튼 클릭 시 콜백
 */
internal fun LazyListScope.pingPongView(
    pingPongItems: LazyPagingItems<UiPingPongDetail>,
    counts: PingPongCounts?,
    isKeywordOwner: Boolean,
    answeringPingPongId: Long?,
    onAnswerClick: (UiPingPongDetail) -> Unit,
    onQuestionMoreClick: (UiPingPongDetail) -> Unit,
    onAnswerMoreClick: (UiPingPongDetail) -> Unit,
) {
    item {
        PingPongTitle(
            modifier = Modifier.fillMaxWidth(),
            isKeywordOwner = isKeywordOwner,
            counts = counts,
        )
    }

    pagingItem(
        pagingItems = pingPongItems,
        key = pingPongItems.itemKey { it.pingPong.id },
        skeletonCount = SKELETON_COUNT,
        skeleton = { PingPongItemSkeleton(modifier = PingPongItemModifier) },
        initialError = {
            FooterError(
                modifier = PingPongItemModifier,
                errorMessage = stringResource(R.string.ping_pong_list_error_message_default),
                onRetry = { pingPongItems.retry() },
            )
        },
        footerError = {
            FooterError(
                modifier = PingPongItemModifier,
                errorMessage = stringResource(R.string.ping_pong_list_error_message_footer),
                onRetry = { pingPongItems.retry() },
            )
        },
        emptyGuidance = {
            PingPongEmptyGuidance(
                modifier = PingPongItemModifier,
                isKeywordOwner = isKeywordOwner,
            )
        },
        isEmptyGuidanceFullScreen = false,
    ) { index ->
        pingPongItems[index]?.let { pingPongDetail ->
            PingPongItem(
                modifier = PingPongItemModifier,
                pingPongDetail = pingPongDetail,
                isAnswering = pingPongDetail.pingPong.id == answeringPingPongId,
                onAnswerClick = { onAnswerClick(pingPongDetail) },
                onQuestionMoreClick = { onQuestionMoreClick(pingPongDetail) },
                onAnswerMoreClick = { onAnswerMoreClick(pingPongDetail) },
            )
        }
    }
}

/**
 * 핑퐁 뷰 상단에 표시할 타이틀 (질문/답변 개수, 핑퐁 설명)
 *
 * @param isKeywordOwner 현재 사용자가 키워드 작성자인지 여부 (설명 문구가 달라진다.)
 * @param counts 핑퐁 전체 개수, `null`이거나 질문이 없으면 표시하지 않는다.
 * @param modifier [Modifier]
 */
@Composable
private fun PingPongTitle(
    isKeywordOwner: Boolean,
    counts: PingPongCounts?,
    modifier: Modifier = Modifier,
) {
    val description = if (isKeywordOwner) {
        stringResource(R.string.ping_pong_title_description_owner)
    } else {
        stringResource(R.string.ping_pong_title_description_viewer)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(TitleDescriptionGap),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(TitleCountsGap)) {
            Text(
                modifier = Modifier.alignByBaseline(),
                text = stringResource(R.string.ping_pong_title),
                style = TurninTheme.typography.headline3,
                fontWeight = FontWeight.SemiBold,
                color = TurninTheme.colorScheme.textNormal,
            )
            if (counts != null && counts.questionCount > 0) {
                Counts(
                    modifier = Modifier.alignByBaseline(),
                    counts = counts,
                )
            }
        }
        SubText(text = description)
    }
}

/**
 * 질문/답변 개수 (예: 질문 3 · 답변 2)
 *
 * @param counts 핑퐁 전체 개수
 * @param modifier [Modifier]
 */
@Composable
private fun Counts(
    counts: PingPongCounts,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(CountsGap),
    ) {
        SubText(text = stringResource(R.string.ping_pong_title_question_count, counts.questionCount))
        SubText(text = stringResource(R.string.ping_pong_title_count_separator))
        SubText(text = stringResource(R.string.ping_pong_title_answer_count, counts.answerCount))
    }
}

/**
 * 타이틀의 보조 글자 (개수, 설명 공통)
 *
 * @param text 표시할 글자
 */
@Composable
private fun SubText(text: String) {
    Text(
        text = text,
        style = TurninTheme.typography.caption1,
        fontWeight = FontWeight.Medium,
        color = TurninTheme.colorScheme.textAssist,
    )
}

// 타이틀과 목록 사이, 아이템과 아이템 사이 간격
private val ItemTopGap = 32.dp
private val PingPongItemModifier = Modifier
    .fillMaxWidth()
    .padding(top = ItemTopGap)
private const val SKELETON_COUNT = 3

// 타이틀 줄과 설명 사이 간격
private val TitleDescriptionGap = 4.dp
private val TitleCountsGap = 8.dp
private val CountsGap = 6.dp

// ------------------------------ Preview ------------------------------

@Preview(showBackground = true)
@Composable
private fun PingPongTitlePreview() {
    PingPongTitlePreviewContent(isDarkTheme = false)
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
private fun PingPongTitleDarkPreview() {
    PingPongTitlePreviewContent(isDarkTheme = true)
}

// 디자인 시안과 직접 비교하는 용
@Preview(showBackground = true)
@Composable
private fun PingPongTitleComparePreview() {
    TurninAppTheme {
        PingPongTitle(
            modifier = Modifier.width(320.dp),
            isKeywordOwner = false,
            counts = PingPongCounts(questionCount = 3, answerCount = 2),
        )
    }
}

@Composable
private fun PingPongTitlePreviewContent(isDarkTheme: Boolean) {
    val previewCounts = PingPongCounts(questionCount = 3, answerCount = 2)

    TurninAppTheme(darkTheme = isDarkTheme) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            listOf(previewCounts, null).forEach { counts ->
                listOf(false, true).forEach { isKeywordOwner ->
                    PingPongTitle(
                        modifier = Modifier.fillMaxWidth(),
                        isKeywordOwner = isKeywordOwner,
                        counts = counts,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PingPongViewPreview() {
    PingPongViewPreviewContent(
        pagingData = PagingData.from(previewPingPongDetails),
        counts = PingPongCounts(questionCount = 3, answerCount = 1),
    )
}

@Preview(showBackground = true)
@Composable
private fun PingPongViewEmptyPreview() {
    PingPongViewPreviewContent(
        pagingData = PagingData.from(emptyList()),
        counts = PingPongCounts(questionCount = 0, answerCount = 0),
    )
}

@Preview(showBackground = true)
@Composable
private fun PingPongViewLoadingPreview() {
    PingPongViewPreviewContent(
        pagingData = previewPagingData(refresh = LoadState.Loading),
        counts = null,
    )
}

@Preview(showBackground = true)
@Composable
private fun PingPongViewErrorPreview() {
    PingPongViewPreviewContent(
        pagingData = previewPagingData(refresh = LoadState.Error(IllegalStateException())),
        counts = null,
    )
}

@Composable
private fun PingPongViewPreviewContent(
    pagingData: PagingData<UiPingPongDetail>,
    counts: PingPongCounts?,
) {
    val pingPongItems = remember { MutableStateFlow(pagingData) }.collectAsLazyPagingItems()

    TurninAppTheme {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            pingPongView(
                pingPongItems = pingPongItems,
                counts = counts,
                isKeywordOwner = true,
                answeringPingPongId = 2L,
                onAnswerClick = {},
                onQuestionMoreClick = {},
                onAnswerMoreClick = {},
            )
        }
    }
}

private fun previewPagingData(refresh: LoadState): PagingData<UiPingPongDetail> = PagingData.from(
    data = emptyList(),
    sourceLoadStates = LoadStates(
        refresh = refresh,
        prepend = LoadState.NotLoading(endOfPaginationReached = true),
        append = LoadState.NotLoading(endOfPaginationReached = true),
    ),
)

private val previewPingPongDetails = listOf(
    AnswerState.Pending,
    // answeringPingPongId와 ID가 같아 작성 중으로 표시된다.
    AnswerState.Pending,
    AnswerState.Answered(
        isMyAnswer = true,
        elapsedTime = "2분 전",
        content = "SNS에서 우연히 보고\n계속 눈에 밟혀서 파봤어요.",
    ),
).mapIndexed { index, answerState ->
    UiPingPongDetail(
        pingPong = UiPingPong(
            id = index + 1L,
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
}
